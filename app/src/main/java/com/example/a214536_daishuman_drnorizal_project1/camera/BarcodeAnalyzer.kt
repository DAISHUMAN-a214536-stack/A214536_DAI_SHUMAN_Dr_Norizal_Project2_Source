
package com.example.a214536_daishuman_drnorizal_project1.camera

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

class BarcodeAnalyzer(
    private val onBarcodeDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()

    private var hasScanned = false

    override fun analyze(imageProxy: ImageProxy) {

        if (hasScanned) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(image)
            .addOnSuccessListener { barcodes ->

                val barcode = barcodes.firstOrNull {
                    !it.rawValue.isNullOrBlank()
                }

                val barcodeValue = barcode?.rawValue

                if (!barcodeValue.isNullOrBlank() && !hasScanned) {
                    hasScanned = true
                    onBarcodeDetected(barcodeValue)
                }
            }
            .addOnFailureListener { exception ->
                exception.printStackTrace()
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    fun close() {
        scanner.close()
    }
}
