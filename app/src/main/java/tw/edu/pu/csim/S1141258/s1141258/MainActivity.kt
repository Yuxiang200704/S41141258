package tw.edu.pu.csim.S1141258.s1141258

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tw.edu.pu.csim.S1141258.s1141258.ui.theme.S41141258Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S41141258Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamLayoutScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text( "余宇翔" )

        Spacer(modifier = Modifier.height(20.dp))

        Image(
            painter = painterResource(id = R.drawable.sheep),
            contentDescription = "sheep",
            modifier = Modifier.size(150.dp)
        )
    }
}

@Composable
fun ExamLayoutScreen(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDF7FF))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左側：標題、提示與原本的 ExamScreen（可上下捲動）
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.28f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "動物塗鴉(余宇翔)")
            Text(text = "上下捲動，點選動物")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                ExamScreen()
            }
        }

        // 右側：按鈕列 + 藍色邊框畫布占位
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.72f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E548E))
                ) {
                    Text("辨識")
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E548E))
                ) {
                    Text("清除")
                }
                Text(text = "請在畫布塗鴉，再按「辨識」")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .border(2.dp, Color(0xFF0000FF))
            )
        }
    }
}

