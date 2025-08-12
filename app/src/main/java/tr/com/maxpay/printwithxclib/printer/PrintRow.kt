package tr.com.maxpay.printwithxclib.printer


/*

```
//For inserting a horizontal line: e.g. --------------
PrintRow.hr()

//For inserting an empty line
PrintRow.br()

//For inserting a simple line aligned on Left
PrintRow.left("label", "text")

//For inserting a simple line aligned on Right
PrintRow.right("label", "text")

//For inserting a simple line aligned on Center
PrintRow.center("label", "text")

//For inserting a 2 column line aligned on Left & Right
PrintRow.text2(
    text1 = "Left",
    text2 = "Right"
)

//For inserting a 3 column line aligned on Left, Center & Right
PrintRow.text3(
    text1 = "Left",
    text2 = "Center",
    text3 = "Right"
)

For Inserting a BMP using its resource ID
PrintRow.bmp(context!!, resID)

For Inserting a BMP using its QR-Code Data
PrintRow.bmp(qrCodeData)
```

 */

data class PrintRow (
    val hr: Boolean = false,
    val br: Boolean = false,
    val bold: Boolean = false,

    val bmpBase64: String? = null,
    val center: Boolean = false,
    val text1: String? = null,
    val label1: String = "",
    val text2: String? = null,
    val label2: String = "",
    val text3: String? = null,
    val label3: String = "",
    val charsPerLine: Int = 40,

    ) {
    companion object {

        private fun calcPrintLineType(line: String): Triple<Boolean, Boolean, String>? {
            val tt = line.split("|")
            if(tt.size != 2) return null
            val size = tt[0] != "S"
            val bold = tt[0] == "K"
            return Triple(size, bold, tt[1])
        }

        private fun getSize(large: Boolean): Int = if(large) 20 else 40

        //For inserting a horizontal line: e.g. --------------
        fun hr(): PrintRow = PrintRow(hr = true)

        //For inserting an empty line
        fun br(size: Int = 2): PrintRow = PrintRow(br = true, charsPerLine = size)

        //For inserting a simple line aligned on Left
        fun left(
            text: String?,
            label: String = "",
            large: Boolean = false,
            bold: Boolean = false
        ): PrintRow = PrintRow(
            label1 = label,
            text1 = text,
            charsPerLine = getSize(large),
            bold = bold
        )

        //For inserting a simple line aligned on Right
        fun right(
            text: String?,
            label: String = "",
            large: Boolean = false,
            bold: Boolean = false
        ): PrintRow = text2(
            text1 = "",
            label2 = label,
            text2 = text,
            large = large,
            bold = bold
        )

        //For inserting a simple line aligned on Center
        fun center(
            text: String?,
            label: String = "",
            large: Boolean = false,
            bold: Boolean = false
        ): PrintRow = PrintRow(
            center = true,
            label1 = label,
            text1 = text,
            charsPerLine = getSize(large),
            bold = bold
        )

        private fun centerLine(
            line: String
        ): PrintRow? {
            val p = calcPrintLineType(line) ?: return null
            return center(p.third, "", p.first, p.second)
        }

        fun text(
            text: String?,
            large: Boolean = false,
            bold: Boolean = false
       ): PrintRow = left(
           label = "",
           text = text,
           large = large,
           bold = bold
       )

        fun centerLines(list: List<String>?): List<PrintRow> {
            return list?.mapNotNull { centerLine(it) } ?: emptyList()
        }

        //For inserting a 2 column line aligned on Left & Right
        fun text2(
            text1: String?,
            text2: String?,
            label1: String = "",
            label2: String = "",
            large: Boolean = false,
            bold: Boolean = false
        ): PrintRow = PrintRow(
            label1 = label1,
            text1 = text1,
            label2 = label2,
            text2 = text2,
            charsPerLine = getSize(large),
            bold = bold
        )

        //For inserting a 3 column line aligned on Left, Center & Right
        fun text3(
            text1: String,
            text2: String,
            text3: String,
            large: Boolean = false,
            bold: Boolean = false
        ): PrintRow = PrintRow(
            label1 = "",
            text1 = text1,
            label2 = "",
            text2 = text2,
            label3 = "",
            text3 = text3,
            charsPerLine = getSize(large),
            bold = bold
        )

        //For Inserting a BMP using its resource ID
        fun bmp(
            base64: String
        ): PrintRow = PrintRow(
            bmpBase64 = base64
        )

    }
}
