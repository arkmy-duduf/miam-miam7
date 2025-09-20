package com.example.miammiam7

import android.Manifest
import android.content.Context
import android.util.Size
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@Composable
fun ScanScreen(
  onClose: () -> Unit,
  onBarcode: (String) -> Unit,
  onAddToShopping: (String) -> Unit,
  onMapBarcode: (String) -> Unit
) {
  val context = LocalContext.current
  var hasPermission by remember { mutableStateOf(false) }
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
    hasPermission = it
  }
  var last by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) { launcher.launch(Manifest.permission.CAMERA) }

  Column(Modifier.fillMaxSize().padding(12.dp)) {
    Row { OutlinedButton(onClick = onClose) { Text("← Retour") } }
    Spacer(Modifier.height(8.dp))
    if (!hasPermission) {
      Text("Autorise l'accès à la caméra pour scanner un code-barres.")
    } else {
      CameraPreview(
        modifier = Modifier.fillMaxWidth().weight(1f),
        onBarcode = { value ->
          last = value
          onBarcode(value)
        }
      )
    }
    Spacer(Modifier.height(8.dp))
    if (last != null) {
      Row {
        Button(onClick = { onAddToShopping(last!!) }) { Text("Ajouter à la liste d’achats") }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(onClick = { onMapBarcode(last!!) }) { Text("Associer à un produit") }
      }
      Spacer(Modifier.height(6.dp))
      Text("Dernier code : " + last)
    }
  }
}

@Composable
private fun CameraPreview(modifier: Modifier = Modifier, onBarcode: (String) -> Unit) {
  val context = LocalContext.current
  val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
  val scanner = remember { BarcodeScanning.getClient() }
  val executor = remember { Executors.newSingleThreadExecutor() }

  AndroidView(factory = { ctx ->
    val previewView = PreviewView(ctx).apply {
      layoutParams = android.view.ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
      scaleType = PreviewView.ScaleType.FILL_CENTER
    }

    val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }

    val analysis = ImageAnalysis.Builder()
      .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
      .setTargetResolution(Size(1280, 720))
      .build()
      .also { imageAnalysis ->
        imageAnalysis.setAnalyzer(executor) { imageProxy ->
          val mediaImage = imageProxy.image
          if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image)
              .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.rawValue?.let(onBarcode)
              }
              .addOnCompleteListener { imageProxy.close() }
          } else imageProxy.close()
        }
      }

    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    cameraProviderFuture.addListener({
      val cameraProvider = cameraProviderFuture.get()
      try {
        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(context.findLifecycleOwner(), cameraSelector, preview, analysis)
      } catch (_: Exception) { }
    }, ContextCompat.getMainExecutor(ctx))

    previewView
  }, modifier = modifier)
}

// Récupère un LifecycleOwner depuis le contexte d’AndroidView
private fun Context.findLifecycleOwner(): androidx.lifecycle.LifecycleOwner =
  when (this) {
    is androidx.lifecycle.LifecycleOwner -> this
    is android.content.ContextWrapper -> baseContext.findLifecycleOwner()
    else -> error("LifecycleOwner not found")
  }
