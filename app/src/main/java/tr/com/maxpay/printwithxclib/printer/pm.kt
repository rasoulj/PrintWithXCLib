package tr.com.maxpay.techposlib.printer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import tr.com.maxpay.printwithxclib.printer.PrintRow
import tr.com.maxpay.printwithxclib.printer.calcReportItems

internal object pm {
    const val fontSize20 = 22
    const val fontSize40 = 12

}

@Composable
internal fun pm.Center(
    line: String?,
    pre: String = "",
    size: Int = fontSize40,
    bold: Boolean = false,
) {
    if (line == null) return
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(text = pre+line, size, bold)
    }
}

@Composable
internal fun pm.Br(size: Int = 2) {
    Text2(leftStr = "", rightStr = "", size = size)
}

@Composable
internal fun pm.Text(
    text: String,
    size: Int = fontSize20,
    bold: Boolean = false
) {
    Text(text = text, style = TextStyle(fontSize = size.sp, fontWeight = if(!bold) FontWeight.Normal else FontWeight.W800))
}


@Composable
internal fun pm.Text2(
    leftStr: String?,
    rightStr: String?,
    leftPre: String = "",
    rightPre: String = "",
    size: Int = fontSize40,
    bold: Boolean = false
) {
    val items = calcReportItems(leftStr, rightStr, leftPre, rightPre) ?: return

    Row (
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ){
        Text(text = items.first, size, bold)
        Text(text = items.second, size, bold)
    }

}

@Composable
internal fun pm.Text3(
    leftStr: String?,
    rightStr: String?,
    centerStr: String?,
    leftPre: String = "",
    rightPre: String = "",
    centerPre: String = "",
    size: Int = fontSize40,
    bold: Boolean = false
) {
    val items = calcReportItems(leftStr, rightStr, leftPre, rightPre) ?: return

    Row (
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ){
        Row (
            Modifier.fillMaxWidth(0.6f)
        ) {
            Text(text = items.first, size, bold)
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = centerPre+centerStr, size, bold)
            Text(text = items.second, size, bold)
        }

    }

}




