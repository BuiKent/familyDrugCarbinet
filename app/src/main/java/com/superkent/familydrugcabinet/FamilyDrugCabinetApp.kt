package com.superkent.familydrugcabinet

import android.app.Application
import com.superkent.familydrugcabinet.billing.BillingManager
import com.superkent.familydrugcabinet.data.PremiumManager

/**
 * Application class for FamilyDrugCabinet
 * Initializes app-wide services like BillingManager
 */
class FamilyDrugCabinetApp : Application() {
    
    lateinit var billingManager: BillingManager
        private set
    
    lateinit var premiumManager: PremiumManager
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize PremiumManager first
        premiumManager = PremiumManager.getInstance(this)
        
        // Initialize BillingManager
        billingManager = BillingManager.getInstance(this, premiumManager)
        billingManager.initialize()
    }
    
    override fun onTerminate() {
        super.onTerminate()
        billingManager.endConnection()
    }
}
