package edu.saihs.skills08.emoquiz
import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


@SuppressLint("UnrememberedMutableState")
@Composable
fun home(navController: NavController, viewModel: QuizViewModel) {
    var context = LocalContext.current
    val seletedchinese = mutableStateListOf("", "", "")
    var difficulty = mutableStateListOf("簡單", "普通", "困難")
    var text1 by remember() { mutableStateOf("") }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("開始遊戲") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("totalrecord") },
                    icon = { Icon(painter = painterResource(id = R.drawable.history), null) },
                    label = { Text("遊玩紀錄") }
                )
            }
        }
    ) { innerpadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerpadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("題目選項", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.padding(20.dp))
            OutlinedTextField(
                value = text1,
                onValueChange = { text1 = it },
                label = { Text("總題數") },
                modifier = Modifier
                    .width(200.dp)
                    .height(65.dp),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                difficulty.forEachIndexed { index, it ->
                    FilterChip(
                        onClick = {
                            if (seletedchinese[index] == it) seletedchinese[index] =
                                "" else seletedchinese[index] = it
                        },
                        label = { Text(it) },
                        selected = if (seletedchinese[index] == it) true else false,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.padding(10.dp))
            FilledTonalButton(
                onClick = {
                    if (text1 == "" || seletedchinese[0] == "" && seletedchinese[1] == "" && seletedchinese[2] == "") {
                        Toast.makeText(context, "格式錯誤", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.setupQuizConfig(seletedchinese, text1.toInt())
                        navController.navigate("quiz")
                    }

                },
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(20)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.padding(3.dp))
                    Text("開始遊戲")
                }
            }

        }
    }
}