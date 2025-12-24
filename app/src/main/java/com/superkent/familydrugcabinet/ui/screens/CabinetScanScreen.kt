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
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.concurrent.futures.await
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.superkent.familydrugcabinet.ui.components.BlurredGlassCard
import com.superkent.familydrugcabinet.ui.components.GlassScaffold
import androidx.compose.ui.res.stringResource
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.ui.theme.LocalBottomBarPadding
import java.util.concurrent.Executors

/**
 * Detected medicine item from cabinet scan
 */
data class DetectedMedicine(
    val text: String,
    val confidence: Float = 0.8f,
    var isSelected: Boolean = true
)

/**
 * Cabinet Scan Screen - Scan entire medicine cabinet using OCR
 * Detects multiple medicine boxes and allows batch adding to inventory
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CabinetScanScreen(
    onBackClick: () -> Unit,
    onAddMedicines: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDarkTheme = isSystemInDarkTheme()
    
    // Detected medicines
    var detectedMedicines by remember { mutableStateOf<List<DetectedMedicine>>(emptyList()) }
    var isScanning by remember { mutableStateOf(true) }
    var scanComplete by remember { mutableStateOf(false) }
    val bottomPadding = LocalBottomBarPadding.current
    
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

    GlassScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.scan_cabinet_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.scan_cabinet_back),
                            tint = if (isDarkTheme) Color.White else Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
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
                            text = stringResource(R.string.scan_cabinet_permission),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text(stringResource(R.string.scan_cabinet_grant))
                        }
                    }
                }
            } else {
                // Camera preview
                Box(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxWidth()
                ) {
                    CabinetCameraPreview(
                        isScanning = isScanning,
                        onTextDetected = { texts ->
                            if (isScanning && texts.isNotEmpty()) {
                                // Parse detected text blocks as potential medicines
                                val medicines = texts
                                    .filter { it.length in 3..40 }
                                    .filter { !it.all { c -> c.isDigit() } }
                                    .distinctBy { it.lowercase() }
                                    .take(15)
                                    .map { DetectedMedicine(text = it) }
                                
                                if (medicines.isNotEmpty()) {
                                    detectedMedicines = medicines
                                    isScanning = false
                                    scanComplete = true
                                }
                            }
                        }
                    )
                    
                    // Scanning overlay
                    if (isScanning) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = stringResource(R.string.scan_cabinet_scanning),
                                    modifier = Modifier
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
                    }
                }
                
                // Detected medicines list
                Column(
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxWidth()
                        .background(if (isDarkTheme) Color.Black.copy(alpha = 0.8f) else Color.White)
                    .padding(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = bottomPadding.adHeight + 16.dp
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.scan_cabinet_detected, detectedMedicines.count { it.isSelected }),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color.White else Color.Black
                        )
                        
                        if (scanComplete) {
                            TextButton(onClick = {
                                isScanning = true
                                scanComplete = false
                                detectedMedicines = emptyList()
                            }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.scan_cabinet_rescan))
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (detectedMedicines.isEmpty() && !isScanning) {
                        Text(
                            text = stringResource(R.string.scan_cabinet_no_results),
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(detectedMedicines) { medicine ->
                                DetectedMedicineItem(
                                    medicine = medicine,
                                    onToggle = {
                                        detectedMedicines = detectedMedicines.map { m ->
                                            if (m.text == medicine.text) m.copy(isSelected = !m.isSelected)
                                            else m
                                        }
                                    },
                                    isDarkTheme = isDarkTheme
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.dialog_cancel))
                        }
                        
                        Button(
                            onClick = {
                                val selected = detectedMedicines
                                    .filter { it.isSelected }
                                    .map { it.text }
                                onAddMedicines(selected)
                            },
                            modifier = Modifier.weight(1f),
                            enabled = detectedMedicines.any { it.isSelected }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.scan_cabinet_add))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectedMedicineItem(
    medicine: DetectedMedicine,
    onToggle: () -> Unit,
    isDarkTheme: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .background(
                if (medicine.isSelected)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                else
                    Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = if (medicine.isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    Color.Gray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = medicine.isSelected,
            onCheckedChange = { onToggle() }
        )
        
        Text(
            text = medicine.text,
            modifier = Modifier.weight(1f),
            color = if (isDarkTheme) Color.White else Color.Black
        )
    }
}

@Composable
@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun CabinetCameraPreview(
    isScanning: Boolean,
    onTextDetected: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val textRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    
    val currentIsScanning by rememberUpdatedState(isScanning)
    val previewView = remember { PreviewView(context) }
    
    var lastScanTime by remember { mutableLongStateOf(0L) }
    
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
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
            val currentTime = System.currentTimeMillis()
            
            // Only scan every 2 seconds to collect more text
            if (!currentIsScanning || (currentTime - lastScanTime) < 2000) {
                imageProxy.close()
                return@setAnalyzer
            }
            
            lastScanTime = currentTime
            
            val mediaImage = imageProxy.image
            if (mediaImage != null) {
                val inputImage = InputImage.fromMediaImage(
                    mediaImage, 
                    imageProxy.imageInfo.rotationDegrees
                )
                
                textRecognizer.process(inputImage)
                    .addOnSuccessListener { visionText ->
                        val textBlocks = visionText.textBlocks
                            .flatMap { block -> 
                                block.lines.map { line -> 
                                    line.text.trim() 
                                }
                            }
                            .filter { it.isNotBlank() }
                        
                        if (textBlocks.isNotEmpty()) {
                            onTextDetected(textBlocks)
                        }
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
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
            Log.e("CabinetScanScreen", "Camera binding failed", e)
        }
    }
    
    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}
