package edu.saihs.skills08.emoquiz

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.gson.Gson
import edu.saihs.skills08.emoquiz.ui.theme.EmoQuizTheme
import kotlin.math.roundToInt


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmoQuizTheme {
                mainpage()
            }
        }
    }
}


data class QuizRespone(
    val info: info,
    val score: score,
    val data: List<data>
)

data class info(
    val name: String,
    val info: String,
    val version: String,
    val author: List<String>,
    val totalQuestionCount: Int
)

data class score(
    val easy: Int,
    val medium: Int,
    val hard: Int,
    val penalty: Int
)

data class data(
    val id: Int,
    val content: String,
    val difficulty: String,
    val options: List<option>,
    val correctAnswer: List<Int>
)

data class option(
    val id: Int,
    val title: String
)

class QuizViewModel(context: Application) : AndroidViewModel(context) {
    val jsonString = context.assets.open("questions.json").bufferedReader().use { it.readText() }
    val quizdata = Gson().fromJson(jsonString, QuizRespone::class.java)
    var seletedchinese = mutableStateListOf("", "", "")
    var totalquestion = 0
    fun setupQuizConfig(selected: List<String>, count: Int) {
        seletedchinese.clear()
        seletedchinese.addAll(selected)
        totalquestion = count
    }

    fun getFinalQuestions(): List<data> {
        val difficultymap = mapOf(
            "" to null,
            "簡單" to "easy",
            "普通" to "medium",
            "困難" to "hard"
        )
        val selectedenglish = seletedchinese.map { difficultymap[it] }
        return quizdata.data
            .filter { it.difficulty in selectedenglish }
            .shuffled()
            .take(totalquestion)
    }

    fun readscore(difficulty: String): Int {
        return when (difficulty) {
            "easy" -> quizdata.score.easy
            "medium" -> quizdata.score.medium
            "hard" -> quizdata.score.hard
            "penalty" -> quizdata.score.penalty
            else -> {
                0
            }
        }
    }
}

@Composable
fun mainpage(viewModel: QuizViewModel = viewModel()) {
    val navController = rememberNavController()
    var viewModel = viewModel
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    var cursorOffset by remember { mutableStateOf(Offset(0f, 0f)) }
    var basePitch by remember { mutableStateOf(0f) }
    var baseRoll by remember { mutableStateOf(0f) }
    DisposableEffect(Unit) {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val currentPitch = -orientation[1]
                val currentRoll = orientation[2]
                cursorOffset = Offset(
                    x = (currentRoll - baseRoll) * 1500f,
                    y = (currentPitch - basePitch) * 1500f
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_FASTEST)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
    NavHost(
        navController = navController, startDestination = "home"
    ) {
        composable("home") { home(navController, viewModel) }
        composable("quiz") { quiz(navController, viewModel) }
        composable("totalrecord") { totalrecord(navController) }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val limitX = with(density) { (maxWidth / 2 - 25.dp).toPx() }
        val limitY = with(density) { (maxHeight / 2 - 25.dp).toPx() }
        val animatedX by animateFloatAsState(targetValue = cursorOffset.x.coerceIn(-limitX, limitX))
        val animatedY by animateFloatAsState(targetValue = cursorOffset.y.coerceIn(-limitY, limitY))
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedX.roundToInt(), animatedY.roundToInt()) }
        ) {
            Image(
                painter = painterResource(R.drawable.outline_arrow_selector_tool_24),
                contentDescription = null,
                Modifier.size(30.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 15.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            IconButton(
                onClick = {
                    baseRoll += cursorOffset.x / 1500f
                    basePitch += cursorOffset.y / 1500f
                },
            ) {
                Icon(Icons.Default.Refresh, null)
            }
        }
    }
}