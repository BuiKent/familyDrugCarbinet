package com.superkent.familydrugcabinet.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.concurrent.futures.await
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import java.util.concurrent.Executors

/**
 * Data class for scanned medicine info
 */
data class ScannedMedicineInfo(
    val name: String? = null,
    val strength: String? = null,
    val form: String? = null,
    val barcode: String? = null,
    val rawText: String? = null
)

/**
 * Flash mode for camera
 */
enum class FlashMode {
    OFF, ON, AUTO
}

/**
 * Prescription scan mode
 */
enum class PrescriptionScanMode {
    PRESCRIPTION, // For prescription papers (default)
    LABEL         // For medicine label/box (beta)
}

/**
 * Scanner Screen - CameraX with ML Kit barcode/OCR
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onBackClick: () -> Unit,
    onScanComplete: (ScannedMedicineInfo) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDarkTheme = isSystemInDarkTheme()
    
    // Scanner mode: Prescription or Label
    var prescriptionMode by remember { mutableStateOf(PrescriptionScanMode.PRESCRIPTION) }
    var scanMode by remember { mutableStateOf(ScanMode.OCR) }
    var flashMode by remember { mutableStateOf(FlashMode.OFF) }
    
    // Scanned data
    var scannedInfo by remember { mutableStateOf<ScannedMedicineInfo?>(null) }
    var isScanning by remember { mutableStateOf(true) }
    
    // Multi-page support (Phase 9.3)
    var scannedPages by remember { mutableStateOf<List<String>>(emptyList()) }
    var showMultiPageSheet by remember { mutableStateOf(false) }
    
    // Error handling state (Phase 9.4)
    var scanErrorMessage by remember { mutableStateOf<String?>(null) }
    var lowConfidenceWarning by remember { mutableStateOf(false) }
    
    // Camera permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }
    
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // TopBar with flash and gallery actions
        TopAppBar(
            title = {
                Text(
                    text = if (prescriptionMode == PrescriptionScanMode.PRESCRIPTION)
                        stringResource(R.string.scanner_title_prescription)
                    else stringResource(R.string.scanner_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color.White else Color.Black
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.scanner_back),
                        tint = if (isDarkTheme) Color.White else Color.Black
                    )
                }
            },
            actions = {
                // Flash toggle
                IconButton(onClick = {
                    flashMode = when (flashMode) {
                        FlashMode.OFF -> FlashMode.ON
                        FlashMode.ON -> FlashMode.AUTO
                        FlashMode.AUTO -> FlashMode.OFF
                    }
                }) {
                    Icon(
                        imageVector = when (flashMode) {
                            FlashMode.OFF -> Icons.Rounded.FlashOff
                            FlashMode.ON -> Icons.Rounded.FlashOn
                            FlashMode.AUTO -> Icons.Rounded.FlashAuto
                        },
                        contentDescription = when (flashMode) {
                            FlashMode.OFF -> stringResource(R.string.scanner_flash_off)
                            FlashMode.ON -> stringResource(R.string.scanner_flash_on)
                            FlashMode.AUTO -> stringResource(R.string.scanner_flash_auto)
                        },
                        tint = if (flashMode == FlashMode.ON) MaterialTheme.colorScheme.primary
                               else if (isDarkTheme) Color.White else Color.Black
                    )
                }
                // Gallery import
                IconButton(onClick = { /* TODO: Image picker */ }) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = stringResource(R.string.scanner_gallery),
                        tint = if (isDarkTheme) Color.White else Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )
        
        if (!hasCameraPermission) {
            // Permission denied state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.scanner_permission),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.scanner_permission_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text(stringResource(R.string.scanner_grant))
                    }
                }
            }
        } else {
            // Camera preview
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                CameraPreview(
                    scanMode = scanMode,
                    isScanning = isScanning,
                    onBarcodeScanned = { barcode ->
                        if (isScanning) {
                            isScanning = false
                            scannedInfo = ScannedMedicineInfo(barcode = barcode)
                        }
                    },
                    onTextScanned = { text ->
                        if (isScanning) {
                            isScanning = false
                            val parsed = parseOcrText(text)
                            scannedInfo = parsed.copy(rawText = text)
                        }
                    }
                )
                
                // Scan overlay with vertical A4/A5 frame for prescriptions
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Semi-transparent overlay outside frame
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f))
                    )
                    
                    // Scanning frame - vertical orientation for prescriptions (A5 ratio ~1:1.414)
                    val frameWidth = 300.dp
                    val frameHeight = if (prescriptionMode == PrescriptionScanMode.PRESCRIPTION) 420.dp else 200.dp
                    
                    Box(
                        modifier = Modifier
                            .size(frameWidth, frameHeight)
                            .background(Color.Transparent)
                            .border(
                                width = 3.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(16.dp)
                            )
                    )
                    
                    // Instructions
                    Text(
                        text = if (scanMode == ScanMode.BARCODE) 
                            stringResource(R.string.scanner_hint_barcode) else stringResource(R.string.scanner_hint_text),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 100.dp)
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Bottom controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDarkTheme) Color.Black.copy(alpha = 0.8f) else Color.White)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mode toggle - Prescription vs Label
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = prescriptionMode == PrescriptionScanMode.PRESCRIPTION,
                        onClick = { 
                            prescriptionMode = PrescriptionScanMode.PRESCRIPTION
                            scanMode = ScanMode.OCR
                            isScanning = true
                            scannedInfo = null
                        },
                        label = { Text(stringResource(R.string.scanner_mode_prescription)) }
                    )
                    FilterChip(
                        selected = prescriptionMode == PrescriptionScanMode.LABEL,
                        onClick = { 
                            prescriptionMode = PrescriptionScanMode.LABEL
                            scanMode = ScanMode.OCR
                            isScanning = true
                            scannedInfo = null
                        },
                        label = { Text(stringResource(R.string.scanner_mode_label)) }
                    )
                }
                
                // Scanned result
                scannedInfo?.let { info ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.scanner_result),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            
                            if (info.barcode != null) {
                                Text(stringResource(R.string.scanner_barcode_found, info.barcode))
                            }
                            info.name?.let { Text(stringResource(R.string.scanner_name, it)) }
                            info.strength?.let { Text(stringResource(R.string.scanner_strength, it)) }
                            info.form?.let { Text(stringResource(R.string.scanner_form, it)) }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { 
                                        isScanning = true
                                        scannedInfo = null
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(R.string.scanner_rescan))
                                }
                                Button(
                                    onClick = { onScanComplete(info) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(R.string.scanner_use))
                                }
                            }
                        }
                    }
                }
                
                // Scan again button when not scanning
                if (!isScanning && scannedInfo == null) {
                    Button(onClick = { isScanning = true }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.scanner_rescan))
                    }
                }
            }
        }
    }
    
    // Multi-page Bottom Sheet (Phase 9.3)
    if (showMultiPageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMultiPageSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.scanner_pages_count, scannedPages.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showMultiPageSheet = false
                            isScanning = true
                            scannedInfo = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.scanner_add_page))
                    }
                    Button(
                        onClick = {
                            showMultiPageSheet = false
                            // Merge all pages and navigate to review
                            val mergedText = scannedPages.joinToString("\n\n")
                            val parsed = parseOcrText(mergedText)
                            onScanComplete(parsed.copy(rawText = mergedText))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Done, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.scanner_continue_reading))
                    }
                }
            }
        }
    }
    
    // Error Snackbar (Phase 9.4)
    scanErrorMessage?.let { errorMsg ->
        Snackbar(
            modifier = Modifier.padding(16.dp),
            action = {
                TextButton(onClick = { 
                    scanErrorMessage = null
                    isScanning = true 
                }) {
                    Text(stringResource(R.string.scanner_rescan))
                }
            }
        ) {
            Text(errorMsg)
        }
    }
}

enum class ScanMode {
    BARCODE,
    OCR
}

@Composable
@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun CameraPreview(
    scanMode: ScanMode,
    isScanning: Boolean,
    onBarcodeScanned: (String) -> Unit,
    onTextScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember { BarcodeScanning.getClient() }
    val textRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    
    // Capture current values for use in callback
    val currentScanMode by rememberUpdatedState(scanMode)
    val currentIsScanning by rememberUpdatedState(isScanning)
    
    val previewView = remember { PreviewView(context) }
    
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            barcodeScanner.close()
            textRecognizer.close()
        }
    }

    LaunchedEffect(lifecycleOwner) {
        val cameraProvider = ProcessCameraProvider.getInstance(context).await()
        
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        
        val imageAnalysis = ImageAnalysis.Builder()
            .setResolutionSelector(
                androidx.camera.core.resolutionselector.ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        androidx.camera.core.resolutionselector.ResolutionStrategy(
                            Size(1280, 720),
                            androidx.camera.core.resolutionselector.ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
            )
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        
        imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
            if (!currentIsScanning) {
                imageProxy.close()
                return@setAnalyzer
            }
            
            val mediaImage = imageProxy.image
            if (mediaImage != null) {
                val inputImage = InputImage.fromMediaImage(
                    mediaImage, 
                    imageProxy.imageInfo.rotationDegrees
                )
                
                when (currentScanMode) {
                    ScanMode.BARCODE -> {
                        barcodeScanner.process(inputImage)
                            .addOnSuccessListener { barcodes ->
                                barcodes.firstOrNull()?.rawValue?.let { value ->
                                    onBarcodeScanned(value)
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    }
                    ScanMode.OCR -> {
                        textRecognizer.process(inputImage)
                            .addOnSuccessListener { visionText ->
                                val text = visionText.text
                                if (text.length > 5) {
                                    onTextScanned(text)
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    }
                }
            } else {
                imageProxy.close()
            }
        }
        
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            Log.e("ScannerScreen", "Camera binding failed", e)
        }
    }
    
    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

/**
 * Parse OCR text to extract medicine info
 * Enhanced parsing with noise filtering and improved regex patterns
 */
private fun parseOcrText(text: String): ScannedMedicineInfo {
    val lines = text.lines().filter { it.isNotBlank() }
    
    // Common noise patterns to filter out (manufacturer names, instructions, etc.)
    val noisePatterns = listOf(
        Regex("(công ty|cty|sản xuất|sx|nhà sản xuất|manufacturer)", RegexOption.IGNORE_CASE),
        Regex("(bảo quản|hạn sử dụng|hsd|exp|lot|batch|số lô)", RegexOption.IGNORE_CASE),
        Regex("(liều dùng|cách dùng|chỉ định|chống chỉ định|hướng dẫn)", RegexOption.IGNORE_CASE),
        Regex("(made in|origin|xuất xứ)", RegexOption.IGNORE_CASE),
        Regex("(đọc kỹ hướng dẫn|thuốc kê đơn|rx only)", RegexOption.IGNORE_CASE),
        Regex("^\\d{10,}$"), // Barcode numbers
        Regex("^\\d+$"), // Pure numbers
        Regex("^(www\\.|http)"), // URLs
    )
    
    // Find medicine name - first prominent line that's not noise
    val name = lines.firstOrNull { line ->
        val trimmed = line.trim()
        trimmed.length in 3..60 &&
        !trimmed.contains(Regex("\\d+\\s*(mg|ml|g|mcg|%)", RegexOption.IGNORE_CASE)) &&
        noisePatterns.none { pattern -> pattern.containsMatchIn(trimmed) }
    }
    
    // Enhanced strength regex - handles many formats including compound strengths
    val strengthPatterns = listOf(
        // Compound: 500mg/5ml, 10mg/ml
        Regex("(\\d+(?:[.,]\\d+)?\\s*(mg|mcg|g)\\s*/\\s*\\d*\\s*(ml|l))", RegexOption.IGNORE_CASE),
        // Percentage: 0.9%, 5%
        Regex("(\\d+(?:[.,]\\d+)?\\s*%)", RegexOption.IGNORE_CASE),
        // IU: 1000IU, 500 IU
        Regex("(\\d+(?:[.,]\\d+)?\\s*(IU|UI))", RegexOption.IGNORE_CASE),
        // Standard: 500mg, 250 mg, 50ml, 0.5g
        Regex("(\\d+(?:[.,]\\d+)?\\s*(mg|ml|g|mcg|μg))", RegexOption.IGNORE_CASE)
    )
    
    val strength = strengthPatterns.firstNotNullOfOrNull { pattern ->
        pattern.find(text)?.value?.replace(",", ".")
    }
    
    // Form detection keywords -> form key (for i18n lookup)
    val formKeywords = listOf(
        listOf("viên", "tablet", "viên nén", "tab", "tabs") to "tablet",
        listOf("siro", "syrup", "si-rô", "syrp") to "syrup",
        listOf("drops", "nhỏ giọt", "nhỏ mắt", "nhỏ mũi", "eye drop", "ear drop") to "drops",
        listOf("cream", "kem", "kem bôi", "oint", "ointment") to "cream",
        listOf("gel") to "gel",
        listOf("ống", "injection", "tiêm", "inj", "ampul", "ampoule") to "injection",
        listOf("gói", "powder", "bột", "sachet", "granule") to "powder",
        listOf("viên nang", "capsule", "nang mềm", "caps", "softgel") to "capsule",
        listOf("viên sủi", "effervescent", "sủi", "eff") to "effervescent",
        listOf("hỗn dịch", "suspension", "susp") to "suspension",
        listOf("dung dịch", "solution", "dịch uống", "soln", "oral solution") to "solution",
        listOf("thuốc đặt", "suppository", "đặt hậu môn", "supp") to "suppository",
        listOf("patch", "miếng dán", "transdermal") to "patch",
        listOf("spray", "xịt", "inhaler", "hít") to "spray"
    )
    val formKey = formKeywords.firstOrNull { (keywords, _) ->
        keywords.any { keyword -> text.contains(keyword, ignoreCase = true) }
    }?.second
    
    // Try to extract expiry date (for future use)
    val expiryPattern = Regex("(\\d{1,2}[/.-]\\d{1,2}[/.-]\\d{2,4}|\\d{1,2}[/.-]\\d{2,4})")
    val expiryMatch = expiryPattern.find(text)?.value
    
    return ScannedMedicineInfo(
        name = name?.trim()?.take(100), // Limit name length
        strength = strength?.uppercase()?.replace(" ", ""),
        form = formKey
    )
}

