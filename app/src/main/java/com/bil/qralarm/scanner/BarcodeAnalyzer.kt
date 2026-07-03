package com.bil.qralarm.scanner

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.Result
import com.google.zxing.common.HybridBinarizer

/** Result of a successful decode. */
data class ScannedBarcode(val rawValue: String, val format: String)

/**
 * CameraX analyzer that decodes frames with ZXing (a fully FOSS decoder) and reports the first
 * decoded barcode/QR via [onDetected]. The caller decides what to do with it.
 *
 * Frames arrive as YUV_420_888; only the Y (luminance) plane is needed for decoding. The plane is
 * copied out honouring the row/pixel stride, rotated upright per [ImageProxy.getImageInfo], then
 * handed to ZXing.
 */
class BarcodeAnalyzer(
    private val onDetected: (ScannedBarcode) -> Unit,
) : ImageAnalysis.Analyzer {

    private val reader = MultiFormatReader()
    private val hints = mapOf<DecodeHintType, Any>(DecodeHintType.TRY_HARDER to true)

    override fun analyze(imageProxy: ImageProxy) {
        try {
            val source = imageProxy.toLuminanceSource()
            val result = decode(source) ?: return
            val value = result.text
            if (!value.isNullOrEmpty()) {
                onDetected(ScannedBarcode(value, formatLabel(result.barcodeFormat)))
            }
        } finally {
            imageProxy.close()
        }
    }

    /** Tries the frame as-is, then inverted (for light-on-dark codes). */
    private fun decode(source: LuminanceSource): Result? =
        tryDecode(source) ?: tryDecode(source.invert())

    private fun tryDecode(source: LuminanceSource): Result? = try {
        reader.decode(BinaryBitmap(HybridBinarizer(source)), hints)
    } catch (_: NotFoundException) {
        null
    }

    private fun ImageProxy.toLuminanceSource(): PlanarYUVLuminanceSource {
        val luminance = extractLuminance()
        val (data, w, h) = rotate(luminance, width, height, imageInfo.rotationDegrees)
        return PlanarYUVLuminanceSource(data, w, h, 0, 0, w, h, false)
    }

    /** Copies a tightly-packed Y plane out of the (possibly strided) buffer. */
    private fun ImageProxy.extractLuminance(): ByteArray {
        val plane = planes[0]
        val buffer = plane.buffer
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        val w = width
        val h = height
        val out = ByteArray(w * h)

        if (pixelStride == 1 && rowStride == w) {
            buffer.get(out, 0, w * h)
            return out
        }

        val rowData = ByteArray(rowStride)
        for (row in 0 until h) {
            buffer.position(row * rowStride)
            val toRead = minOf(rowStride, buffer.remaining())
            buffer.get(rowData, 0, toRead)
            if (pixelStride == 1) {
                System.arraycopy(rowData, 0, out, row * w, minOf(w, toRead))
            } else {
                var col = 0
                var i = 0
                while (col < w && i < toRead) {
                    out[row * w + col] = rowData[i]
                    col++
                    i += pixelStride
                }
            }
        }
        return out
    }

    /** Rotates a luminance plane clockwise by [degrees] (0/90/180/270) so codes decode upright. */
    private fun rotate(data: ByteArray, w: Int, h: Int, degrees: Int): Triple<ByteArray, Int, Int> =
        when (((degrees % 360) + 360) % 360) {
            90 -> {
                val out = ByteArray(data.size)
                for (y in 0 until h) for (x in 0 until w) {
                    out[x * h + (h - 1 - y)] = data[y * w + x]
                }
                Triple(out, h, w)
            }
            180 -> {
                val out = ByteArray(data.size)
                for (i in data.indices) out[data.size - 1 - i] = data[i]
                Triple(out, w, h)
            }
            270 -> {
                val out = ByteArray(data.size)
                for (y in 0 until h) for (x in 0 until w) {
                    out[(w - 1 - x) * h + y] = data[y * w + x]
                }
                Triple(out, h, w)
            }
            else -> Triple(data, w, h)
        }

    private fun formatLabel(format: BarcodeFormat): String = when (format) {
        BarcodeFormat.QR_CODE -> "QR code"
        BarcodeFormat.AZTEC -> "Aztec"
        BarcodeFormat.DATA_MATRIX -> "Data Matrix"
        BarcodeFormat.PDF_417 -> "PDF417"
        BarcodeFormat.EAN_13, BarcodeFormat.EAN_8,
        BarcodeFormat.UPC_A, BarcodeFormat.UPC_E,
        BarcodeFormat.CODE_128, BarcodeFormat.CODE_39,
        BarcodeFormat.CODE_93, BarcodeFormat.CODABAR,
        BarcodeFormat.ITF -> "barcode"
        else -> "code"
    }
}
