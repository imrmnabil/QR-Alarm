package com.bil.qralarm.scanner

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/** Result of a successful decode. */
data class ScannedBarcode(val rawValue: String, val format: String)

/**
 * CameraX analyzer that feeds frames to ML Kit and reports the first decoded
 * barcode/QR via [onDetected]. The caller decides what to do with it.
 */
@OptIn(ExperimentalGetImage::class)
class BarcodeAnalyzer(
    private val onDetected: (ScannedBarcode) -> Unit,
) : ImageAnalysis.Analyzer {

    private val scanner: BarcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build(),
    )

    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull { !it.rawValue.isNullOrEmpty() }?.let { barcode ->
                    onDetected(ScannedBarcode(barcode.rawValue!!, formatLabel(barcode.format)))
                }
            }
            .addOnCompleteListener { imageProxy.close() }
    }

    private fun formatLabel(format: Int): String = when (format) {
        Barcode.FORMAT_QR_CODE -> "QR code"
        Barcode.FORMAT_AZTEC -> "Aztec"
        Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
        Barcode.FORMAT_PDF417 -> "PDF417"
        Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
        Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E,
        Barcode.FORMAT_CODE_128, Barcode.FORMAT_CODE_39,
        Barcode.FORMAT_CODE_93, Barcode.FORMAT_CODABAR,
        Barcode.FORMAT_ITF -> "barcode"
        else -> "code"
    }
}
