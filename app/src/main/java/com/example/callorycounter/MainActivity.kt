package com.example.callorycounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ButtonDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainScreen()
        }
    }
}

@Composable
fun MainScreen(viewModel: FoodViewModel = viewModel()){
    val context = LocalContext.current
    var scannedText by remember { mutableStateOf("No barcode scanned yet") }
    var isScannerOpen by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    if (isScannerOpen) {
        if (hasCameraPermission) {
            BarcodeScannerView { result ->
                scannedText = result
                viewModel.fetchProduct(result)
                isScannerOpen = false
            }
        } else {
            LaunchedEffect(Unit) {
                launcher.launch(android.Manifest.permission.CAMERA)
            }
        }
    }else{
        Column (
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(text = "Result: $scannedText")  //string data
            Spacer(modifier = Modifier.height(20.dp)) // between string and product data
            viewModel.productData?.let {result->              //safety check
                Text(text = "Product Name: ${result.product_name}")
                Text(text = "Calories: ${result.nutriments?.calories ?: "N/A"}")
                Text(text = "Protein: ${result.nutriments?.protein ?: "N/A"}")
                Text(text = "Fat: ${result.nutriments?.fat ?: "N/A"}")

            }
            Spacer(Modifier.height(30.dp))

            if(viewModel.isLoading){
                CircularProgressIndicator()
            }
            Button(
                onClick = { isScannerOpen = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E8B57), // Button ka background color
                    contentColor = Color.White    // Text ka color (Green pe White acha lagta h)
                )
            ) {
                Text(text = "OpenScanner")
            }
        }
    }
}

@Composable
fun BarcodeScannerView(onBarcodeDetected: (String) -> Unit){
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {context->
            val previewView = PreviewView(context)
            val executor = ContextCompat.getMainExecutor(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = androidx.camera.core.Preview
                    .Builder()
                    .build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(executor, BarcodeAnalyser { code ->
                            onBarcodeDetected(code)
                        })
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                }catch (e: Exception){
                    e.printStackTrace()
                }

            }, executor
            )

            previewView
        }
    )
}


