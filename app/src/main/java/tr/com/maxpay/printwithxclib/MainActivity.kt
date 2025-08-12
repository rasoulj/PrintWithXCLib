package tr.com.maxpay.printwithxclib

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import tr.com.maxpay.printwithxclib.printer.PrintRow
import tr.com.maxpay.printwithxclib.printer.print
import tr.com.maxpay.printwithxclib.ui.theme.PrintWithXCLibTheme



private const val TAG = "testPrint"





fun testPrint(context: Context) {
    val list = listOf(
        PrintRow.br(30),
        PrintRow.hr(),
        PrintRow.left("Left"),
        PrintRow.right("Right"),
        PrintRow.center("Center"),
        PrintRow.text2("text1", "text2"),
        PrintRow.text3("text1", "text2", "text3"),
        PrintRow.text("Text", large = true, bold = true),
        PrintRow.hr(),
        PrintRow.br(60),
    )

    list.print(
        context = context,
        onFinish = {
            Log.i(TAG, "Printing Finished")
        },
        onError = { code, message ->
            Log.e(TAG, "Printing Finished with error: $code, $message", )
        }
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrintWithXCLibTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PrintButton()
                    }
                }
            }
        }
    }
}

@Composable
fun PrintButton() {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            testPrint(context)
        }
    ) {
        Text("Test Print!")
    }
}