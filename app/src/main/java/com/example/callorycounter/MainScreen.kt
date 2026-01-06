package com.example.callorycounter

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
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
            BarcodeScannerView(
                onBarcodeDetected = { result ->
                    scannedText = result
                    viewModel.fetchProduct(result)
                    isScannerOpen = false
                },
                onBackClick = {
                    isScannerOpen = false
                }
            )
        } else {
            LaunchedEffect(Unit) {
                launcher.launch(android.Manifest.permission.CAMERA)
            }
        }
    } else {
        Scaffold (
            topBar = {
                TopAppBar(
                    title = { Text("Calorie Counter") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF2E8B57),
                        titleContentColor = Color.White
                    )
                )
            }
        ){ innerPadding ->
            Column (
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE8F5E9),
                                Color(0xFFC8E6C9),
                                Color(0xFFA5D6A7)
                            )
                        )
                    ),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){

                if (viewModel.errorMessage != null) {
                    Text(
                        text = viewModel.errorMessage!!,
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                if(viewModel.isLoading){
                    CircularProgressIndicator(color = Color(0xFF2E7D32))
                }

                viewModel.productData?.let { result ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFDCEDC8)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = result.product_name ?: "Unknown Product",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            )

                            HorizontalDivider(color = Color.Gray, thickness = 1.dp)

                            NutrientRow(label = "Calories", value = result.nutriments?.calories?.toString())
                            HorizontalDivider(color = Color.White, thickness = 1.dp)

                            NutrientRow(label = "Protein", value = "${result.nutriments?.protein} g")
                            HorizontalDivider(color = Color.White, thickness = 1.dp)

                            NutrientRow(label = "Fat", value = "${result.nutriments?.fat} g")
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = {
                                viewModel.errorMessage = null
                                isScannerOpen = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E8B57)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(48.dp)
                        ) {
                            Text("Scan Another Item")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                viewModel.productData = null
                                viewModel.errorMessage = null
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF1B5E20)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(48.dp)
                        ) {
                            Text("Back to Home")
                        }
                    }
                }

                if (viewModel.productData == null && !viewModel.isLoading) {

                    Text(
                        text = "Hello! \uD83D\uDC4B",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Text(
                        text = "Scan food to check calories.",
                        color = Color(0xFF388E3C),
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scanner",
                        modifier = Modifier
                            .size(120.dp)
                            .background(Color.White.copy(alpha = 0.5f), shape = CircleShape)
                            .padding(25.dp),
                        tint = Color(0xFF2E7D32)
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = {
                            viewModel.errorMessage = null
                            isScannerOpen = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E8B57),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Scan Now", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Tip",
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = "Did you know?", fontWeight = FontWeight.Bold, color = Color.Black)
                                Text(
                                    text = "Tracking macros helps in better muscle recovery!",
                                    fontSize = 13.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NutrientRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Text(
            text = value ?: "N/A",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B5E20)
        )
    }
}