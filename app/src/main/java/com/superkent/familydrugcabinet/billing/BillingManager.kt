package com.superkent.familydrugcabinet.billing

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import com.superkent.familydrugcabinet.data.BillingConfig
import com.superkent.familydrugcabinet.data.PremiumManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * BillingManager - Handles Google Play Billing for Lifetime Premium
 * 
 * Features:
 * - Connect to Google Play Billing
 * - Query product details (price, etc.)
 * - Launch purchase flow
 * - Handle purchase results
 * - Restore purchases
 * - Acknowledge purchases
 */
class BillingManager private constructor(
    private val context: Context,
    private val premiumManager: PremiumManager
) : PurchasesUpdatedListener, BillingClientStateListener {

    companion object {
        private const val TAG = "BillingManager"
        
        @Volatile
        @SuppressLint("StaticFieldLeak")
        private var INSTANCE: BillingManager? = null
        
        fun getInstance(context: Context, premiumManager: PremiumManager): BillingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BillingManager(
                    context.applicationContext,
                    premiumManager
                ).also { INSTANCE = it }
            }
        }
    }

    // Coroutine scope for billing operations
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // Billing client
    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    // UI State
    sealed class BillingState {
        object Idle : BillingState()
        object Loading : BillingState()
        data class Ready(val productDetails: ProductDetails?) : BillingState()
        data class Error(val message: String) : BillingState()
        object PurchaseSuccess : BillingState()
    }

    private val _billingState = MutableStateFlow<BillingState>(BillingState.Idle)
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    private val _formattedPrice = MutableStateFlow<String?>(null)
    val formattedPrice: StateFlow<String?> = _formattedPrice.asStateFlow()

    private var productDetails: ProductDetails? = null

    /**
     * Initialize billing connection - call this when app starts
     */
    fun initialize() {
        Log.d(TAG, "Initializing BillingManager...")
        _billingState.value = BillingState.Loading
        if (!billingClient.isReady) {
            billingClient.startConnection(this)
        } else {
            queryProductDetails()
        }
    }

    // BillingClientStateListener callbacks
    override fun onBillingSetupFinished(billingResult: BillingResult) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            Log.d(TAG, "Billing setup finished successfully")
            queryProductDetails()
            // Also check for existing purchases
            scope.launch {
                queryExistingPurchases()
            }
        } else {
            Log.e(TAG, "Billing setup failed: ${billingResult.debugMessage}")
            _billingState.value = BillingState.Error("Billing setup failed: ${billingResult.debugMessage}")
        }
    }

    override fun onBillingServiceDisconnected() {
        Log.w(TAG, "Billing service disconnected, will retry...")
        // Try to reconnect
        billingClient.startConnection(this)
    }

    /**
     * Query product details from Google Play
     */
    private fun queryProductDetails() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConfig.PRODUCT_ID_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        scope.launch {
            val result = withContext(Dispatchers.IO) {
                billingClient.queryProductDetails(params)
            }
            
            val billingResult = result.billingResult
            val productDetailsList = result.productDetailsList
            
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                if (!productDetailsList.isNullOrEmpty()) {
                    productDetails = productDetailsList.firstOrNull()
                    val price = productDetails?.oneTimePurchaseOfferDetails?.formattedPrice
                    _formattedPrice.value = price ?: "$9.99"
                    _billingState.value = BillingState.Ready(productDetails)
                    Log.d(TAG, "Product details loaded: ${productDetails?.title}, Price: $price")
                } else {
                    Log.w(TAG, "No products found for ${BillingConfig.PRODUCT_ID_LIFETIME}")
                    _billingState.value = BillingState.Ready(null)
                    _formattedPrice.value = "$9.99" // Fallback price
                }
            } else {
                Log.e(TAG, "Failed to query products: ${billingResult.debugMessage}")
                _billingState.value = BillingState.Error("Failed to load product: ${billingResult.debugMessage}")
            }
        }
    }

    /**
     * Launch purchase flow
     */
    fun launchPurchaseFlow(activity: Activity) {
        val product = productDetails
        if (product == null) {
            Log.e(TAG, "Cannot purchase: product details not loaded")
            _billingState.value = BillingState.Error("Product not available. Please try again.")
            return
        }

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(product)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        _billingState.value = BillingState.Loading
        val result = billingClient.launchBillingFlow(activity, billingFlowParams)
        
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.e(TAG, "Failed to launch billing flow: ${result.debugMessage}")
            _billingState.value = BillingState.Error("Failed to start purchase")
        }
    }

    // PurchasesUpdatedListener callback
    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                Log.d(TAG, "Purchase updated: OK")
                purchases?.forEach { purchase ->
                    handlePurchase(purchase)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.d(TAG, "User canceled purchase")
                _billingState.value = BillingState.Ready(productDetails)
            }
            else -> {
                Log.e(TAG, "Purchase failed: ${billingResult.debugMessage}")
                _billingState.value = BillingState.Error("Purchase failed: ${billingResult.debugMessage}")
            }
        }
    }

    /**
     * Handle a completed purchase
     */
    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            Log.d(TAG, "Purchase completed: ${purchase.products}")
            
            // Grant premium status
            scope.launch {
                premiumManager.setPremiumStatus(true)
                _billingState.value = BillingState.PurchaseSuccess
            }

            // Acknowledge the purchase if not already
            if (!purchase.isAcknowledged) {
                acknowledgePurchase(purchase)
            }
        } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
            Log.d(TAG, "Purchase pending")
            _billingState.value = BillingState.Error("Purchase is pending. Please complete payment.")
        }
    }

    /**
     * Acknowledge the purchase (required within 3 days)
     */
    private fun acknowledgePurchase(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.acknowledgePurchase(params) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "Purchase acknowledged successfully")
            } else {
                Log.e(TAG, "Failed to acknowledge purchase: ${billingResult.debugMessage}")
            }
        }
    }

    /**
     * Query existing purchases (for restore functionality)
     */
    suspend fun queryExistingPurchases() {
        withContext(Dispatchers.IO) {
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()

            val purchasesResult = billingClient.queryPurchasesAsync(params)
            
            if (purchasesResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val hasLifetimePremium = purchasesResult.purchasesList.any { purchase ->
                    purchase.products.contains(BillingConfig.PRODUCT_ID_LIFETIME) &&
                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED
                }
                
                Log.d(TAG, "Existing purchases check: hasLifetimePremium = $hasLifetimePremium")
                
                withContext(Dispatchers.Main) {
                    premiumManager.setPremiumStatus(hasLifetimePremium)
                    if (hasLifetimePremium) {
                        _billingState.value = BillingState.PurchaseSuccess
                    }
                }
            } else {
                Log.e(TAG, "Failed to query purchases: ${purchasesResult.billingResult.debugMessage}")
            }
        }
    }

    /**
     * Restore purchases - call when user taps "Restore Purchases"
     */
    fun restorePurchases() {
        _billingState.value = BillingState.Loading
        scope.launch {
            queryExistingPurchases()
            // Reset state after restore attempt
            if (_billingState.value != BillingState.PurchaseSuccess) {
                _billingState.value = BillingState.Ready(productDetails)
            }
        }
    }

    /**
     * Reset billing state (e.g., after showing error)
     */
    fun resetState() {
        _billingState.value = BillingState.Ready(productDetails)
    }

    /**
     * End billing connection
     */
    fun endConnection() {
        billingClient.endConnection()
    }
}
