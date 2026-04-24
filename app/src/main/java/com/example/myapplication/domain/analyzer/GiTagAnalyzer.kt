package com.example.myapplication.domain.analyzer

import android.media.Image
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/**
 * CameraX ImageAnalyzer implementation for scanning GI Tags using Google ML Kit Barcode Scanner.
 */
class GiTagAnalyzer(
    private val onQrCodeScanned: (String) -> Unit
) : ImageAnalysis.Analyzer {

    // Configure scanner to look for QR Codes only (standard for modern product tags)
    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()

    private val scanner = BarcodeScanning.getClient(options)

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage: Image? = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            // Pass image to ML Kit
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        val rawValue = barcode.rawValue
                        if (rawValue != null) {
                            // Example: Assuming the QR Code on the GI Tag contains a unique URL/ID 
                            // matching our `Handicraft` backend model.
                            onQrCodeScanned(rawValue)
                            break // Handle first found for simplicity
                        }
                    }
                }
                .addOnFailureListener {
                    // Logic to handle failure (e.g., log error to Crashlytics)
                }
                .addOnCompleteListener {
                    // Critical: Close the proxy to allow the camera to send the next frame
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
