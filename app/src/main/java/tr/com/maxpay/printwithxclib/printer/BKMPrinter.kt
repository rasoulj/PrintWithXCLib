package tr.com.maxpay.printwithxclib.printer

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Base64
import android.util.Log
import com.pos.sdk.printer.POIPrinterManager
import com.pos.sdk.printer.POIPrinterManager.IPrinterListener
import com.pos.sdk.printer.models.BitmapPrintLine
import com.pos.sdk.printer.models.PrintLine
import com.pos.sdk.printer.models.TextPrintLine
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

private const val TAG = "BKMPrinter"
private const val printFontSize20 = 32
private const val printFontSize40 = 15

fun base64ToBitmap(base64String: String?): Bitmap? {
    if(base64String == null) return null
    val decodedString = Base64.decode(base64String, Base64.DEFAULT)
    return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
}

internal fun copyFontToStorage(fontName: String, context: Context) {
    var inputStream: InputStream? = null
    var outputStream: OutputStream? = null
    try {
        inputStream = context.assets.open("fonts/${fontName}")
        val outFile = File(context.filesDir, fontName)
        outputStream = FileOutputStream(outFile)
        val buffer = ByteArray(1024)
        var length: Int
        while ((inputStream.read(buffer).also { length = it }) > 0) {
            outputStream.write(buffer, 0, length)
        }
        outputStream.flush()
    } catch (e: IOException) {
        e.printStackTrace()
    } finally {
        try {
            inputStream?.close()
            outputStream?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}

fun Drawable.toBitmap(): Bitmap? {
    if (this is BitmapDrawable) {
        return this.bitmap
    }
    val bitmap =
        Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}

@SuppressLint("UseCompatLoadingForDrawables")
internal fun decodeResource(res: Resources?, id: Int): Bitmap? {
    val drawable: Drawable = res?.getDrawable(id) ?: return null
    val bmp = drawable.toBitmap() ?: return null
    return bmp.toGrayscale()
}

internal fun Bitmap.toGrayscale(): Bitmap {

    val bmpGrayscale = Bitmap.createBitmap(width, height, Bitmap.Config.ALPHA_8)
    val c = Canvas(bmpGrayscale)
    val paint = Paint()
    val cm = ColorMatrix()
    cm.setSaturation(0f)
    val f = ColorMatrixColorFilter(cm)
    paint.setColorFilter(f)
    c.drawBitmap(this, 0f, 0f, paint)
    return bmpGrayscale
}

internal fun POIPrinterManager.text(line: String?, size: Int = printFontSize40, bold: Boolean = false) {
    if (line == null) return
    addPrintLine(TextPrintLine(line, PrintLine.LEFT, size))
}

internal fun POIPrinterManager.center(
    line: String?,
    pre: String = "",
    size: Int = printFontSize40,
    bold: Boolean = false,
) {
    if (line == null) return
    addPrintLine(TextPrintLine(pre+line, PrintLine.CENTER, size, bold))
}

internal fun POIPrinterManager.hr() {
    center("________________________________________")
}

internal fun POIPrinterManager.br(size: Int = 2) {
    addPrintLine(TextPrintLine("", PrintLine.CENTER, size))
}

internal fun calcReportItems(
    leftStr: String?,
    rightStr: String?,
    leftPre: String,
    rightPre: String
): Pair<String, String>? {
    if(leftStr == null && rightStr == null) return null

    val l = if(leftStr != null) leftPre+leftStr else ""
    val r = if(rightStr != null) rightPre+rightStr else ""

    return Pair(l, r)
}

internal fun POIPrinterManager.text2(
    leftStr: String?,
    rightStr: String?,
    leftPre: String = "",
    rightPre: String = "",
    size: Int = printFontSize40,
    bold: Boolean = false
) {

    val items = calcReportItems(leftStr, rightStr, leftPre, rightPre) ?: return

    val textPrintLine1 = TextPrintLine(items.first, PrintLine.LEFT, size, bold)
    val textPrintLine3 = TextPrintLine(items.second, PrintLine.RIGHT, size, bold)
    val list: MutableList<TextPrintLine> = ArrayList()
    list.add(textPrintLine1)
    list.add(textPrintLine3)
    addPrintLine(list)
}

internal fun POIPrinterManager.bitmap(logo: Bitmap?) {
    if(logo == null) return
    addPrintLine(BitmapPrintLine(logo, PrintLine.CENTER))
}

internal fun POIPrinterManager.text3(
    leftStr: String,
    centerStr: String,
    rightStr: String,
    size: Int = printFontSize40,
    bold: Boolean = false
) {
    val textPrintLine1 = TextPrintLine(leftStr, PrintLine.LEFT, size, bold)
    val textPrintLine2 = TextPrintLine(centerStr, PrintLine.CENTER, size, bold)
    val textPrintLine3 = TextPrintLine(rightStr, PrintLine.RIGHT, size, bold)
    val list: MutableList<TextPrintLine> = ArrayList()
    list.add(textPrintLine1)
    list.add(textPrintLine2)
    list.add(textPrintLine3)
    addPrintLine(list)
}

fun List<PrintRow>.print(context: Context, onFinish: () -> Unit = {}, onError: (Int, String) -> Unit): Int {

    if(isEmpty()) return 0

    val pm = POIPrinterManager(context)
    pm.open()
    pm.cleanCache()
    val state = pm.printerState
    Log.i(TAG, "printer state = $state")
    pm.setPrintFont("/system/fonts/Android-1.ttf")
    pm.setPrintGray(3000)
    pm.setLineSpace(0)
    //pm.cleanCache()

    val fontName = "arial.ttf"


    copyFontToStorage(fontName, context)
    pm.setPrintFont("${context.filesDir}/$fontName")

    for (row in this) {
        row.printRow(pm)
    }

    val listener: IPrinterListener = object : IPrinterListener {
        override fun onStart() {}
        override fun onFinish() {
            onFinish()
            pm.cleanCache()
            pm.close()
        }

        override fun onError(code: Int, msg: String) {
            onError(code, msg)
            pm.close()
        }
    }
    if (state == 4) {
        pm.close()
        return state
    }
    pm.beginPrint(listener)
    return state
}

private fun PrintRow.printRow(pm: POIPrinterManager) {
    var fontSize = printFontSize40
    if(charsPerLine == 20) fontSize = printFontSize20

    if (br) pm.br(charsPerLine)
    else if (hr) pm.hr()
    else if (bmpBase64 != null) pm.bitmap(base64ToBitmap(bmpBase64))
    else if (center) pm.center(
        line = text1,
        pre = label1,
        size = fontSize,
        bold = bold
    ) else if (text3 != null) pm.text3(
        leftStr = label1 + text1,
        centerStr = label2 + text2,
        rightStr = label3 + text3,
        size = fontSize,
        bold = bold
    ) else if (text2 != null) pm.text2(
        leftStr = text1,
        leftPre = label1,
        rightStr = text2,
        rightPre = label2,
        size = fontSize,
        bold = bold
    ) else pm.text(
        line = if (text1 == null) null else label1 + text1,
        size = fontSize,
        bold = bold,
    )
}

