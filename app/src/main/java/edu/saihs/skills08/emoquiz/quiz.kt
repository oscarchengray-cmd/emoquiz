package edu.saihs.skills08.emoquiz

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun quiz(navController: NavController, viewModel: QuizViewModel) {
    var score by remember { mutableStateOf(0) }
    var correct by remember { mutableStateOf(0) }
    val finalQuestions = remember { viewModel.getFinalQuestions() }
    var nowquestion by remember { mutableStateOf(0) }
    var totalcorrect by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (nowquestion + 1 <= finalQuestions.size) {
            Spacer(modifier = Modifier.padding(60.dp))
            Text(finalQuestions[nowquestion].difficulty)
            Text(finalQuestions[nowquestion].content)
            for (i in 0..1){
                Row() {
                    for (j in 0..1){
                        var index=i*2+j
                        OutlinedButton(
                            onClick = {
                                if (correct == 0) {
                                    if (finalQuestions[nowquestion].correctAnswer.contains(finalQuestions[nowquestion].options[index].id)) {
                                        correct = 1
                                        score += viewModel.readscore(finalQuestions[index].difficulty)
                                        totalcorrect += 1
                                    } else {
                                        correct = 2
                                        score += viewModel.readscore("penalty")
                                    }
                                }
                            }, modifier = Modifier
                                .height(50.dp)
                                .width(150.dp)
                        ) {
                            Text(finalQuestions[nowquestion].options[index].title, fontSize = 20.sp)
                        }
                    }
                }
            }
            Button(
                onClick = {
                    if (correct != 0) {
                        correct = 0
                        nowquestion += 1
                    }
                },
                enabled = correct != 0
            ) {
                Text("下一題")
            }
            Text(if (correct == 0) "未作答" else if (correct == 1) "正確" else "錯誤")
            Text("${nowquestion + 1} / ${finalQuestions.size}")
            Text("score: " + score.toString())
        } else {
            Text("作答完畢")
            Text("答對題數:$totalcorrect/${finalQuestions.size}")
            Spacer(modifier = Modifier.padding(30.dp))
            IconButton(onClick = {navController.navigate("home")}) { Icon(Icons.Default.Home,null) }
        }
    }
}