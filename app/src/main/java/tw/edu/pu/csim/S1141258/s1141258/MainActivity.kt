package tw.edu.pu.csim.S1141258.s1141258

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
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

data class AnimalItem(
    val imageRes: Int,
    val label: String,
    val englishName: String
)


@Composable
fun ExamLayoutScreen(modifier: Modifier = Modifier) {
    val animals = listOf(
        AnimalItem(R.drawable.fish, "幸福魚", "fish"),
        AnimalItem(R.drawable.sheep, "喜樂羊", "sheep"),
        AnimalItem(R.drawable.dove, "平安鴿", "dove")
    )
    var promptText by remember { mutableStateOf("上下捲動，點選動物") }
    var statusText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    val strokes = remember { mutableStateListOf<Path>() }
    var activePath by remember { mutableStateOf<Path?>(null) }
    var drawTick by remember { mutableStateOf(0) }
    var selectedAnimal by remember { mutableStateOf<AnimalItem?>(null) }
    var inkBuilder by remember { mutableStateOf(Ink.builder()) }
    var strokeBuilder by remember { mutableStateOf<Ink.Stroke.Builder?>(null) }
    var isModelReady by remember { mutableStateOf(false) }

    val recognizer = remember {
        val modelIdentifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
        val model = DigitalInkRecognitionModel.builder(modelIdentifier!!).build()
        DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build())
    }

    LaunchedEffect(Unit) {
        val modelIdentifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
        if (modelIdentifier != null) {
            val model = DigitalInkRecognitionModel.builder(modelIdentifier).build()
            val remoteModelManager = RemoteModelManager.getInstance()
            remoteModelManager.download(model, DownloadConditions.Builder().build())
                .addOnSuccessListener { isModelReady = true }
                .addOnFailureListener { statusText = "模型下載失敗" }
        }
    }

    DisposableEffect(Unit) {
        onDispose { recognizer.close() }
    }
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
            Text(text = promptText)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                animals.forEach { animal ->
                    Image(
                        painter = painterResource(id = animal.imageRes),
                        contentDescription = animal.englishName,
                        modifier = Modifier
                            .size(150.dp)
                            .clickable {
                                promptText = "請畫出 ${animal.label} (${animal.englishName})"
                            }
                    )
                }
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
                    onClick = {
                        if (strokes.isEmpty() && activePath == null) {
                            statusText = "請先塗鴉"
                        } else if (!isModelReady) {
                            statusText = "模型載入中，請稍候"
                        } else {
                            val ink = inkBuilder.build()
                            recognizer.recognize(ink)
                                .addOnSuccessListener { result ->
                                    val recognized = result.candidates.firstOrNull()?.text ?: "未知"
                                    val target = selectedAnimal?.englishName
                                    statusText = if (target != null && result.candidates.any { it.text.equals(target, ignoreCase = true) }) {
                                        "辨識結果: $target，答對了！"
                                    } else {
                                        "辨識結果: $recognized，與題目不符！"
                                    }
                                }
                                .addOnFailureListener {
                                    statusText = "辨識失敗"
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E548E))
                ) {
                    Text("辨識")
                }
                Button(
                    onClick = {
                        strokes.clear()
                        activePath = null
                        inkBuilder = Ink.builder()
                        strokeBuilder = null
                        drawTick++
                        statusText = "請在畫布塗鴉，再按「辨識」"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E548E))
                ) {
                    Text("清除")
                }
                Text(text = statusText)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .border(2.dp, Color(0xFF0000FF))
            ){
                val strokeStyle = remember {
                    Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val path = Path().apply {
                                        moveTo(offset.x, offset.y)
                                    }
                                    activePath = path
                                    strokeBuilder = Ink.Stroke.builder().apply {
                                        addPoint(Ink.Point.create(offset.x, offset.y, System.currentTimeMillis()))
                                    }
                                    drawTick++
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePath?.lineTo(change.position.x, change.position.y)
                                    strokeBuilder?.addPoint(
                                        Ink.Point.create(change.position.x, change.position.y, System.currentTimeMillis())
                                    )
                                    drawTick++
                                },
                                onDragEnd = {
                                    activePath?.let { strokes.add(it) }
                                    activePath = null
                                    strokeBuilder?.let { inkBuilder.addStroke(it.build()) }
                                    strokeBuilder = null
                                    drawTick++
                                },
                                onDragCancel = {
                                    activePath = null
                                    strokeBuilder = null
                                    drawTick++
                                }
                            )
                        }
                ) {
                    // 讀取 drawTick 確保 Path 內部更新時會觸發重繪
                    @Suppress("UNUSED_EXPRESSION")
                    drawTick

                    strokes.forEach { path ->
                        drawPath(
                            path = path,
                            color = Color.Black,
                            style = strokeStyle
                        )
                    }
                    activePath?.let { path ->
                        drawPath(
                            path = path,
                            color = Color.Black,
                            style = strokeStyle
                        )
                    }
                }
            }
        }
    }
}

