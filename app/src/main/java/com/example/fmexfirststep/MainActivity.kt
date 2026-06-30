package com.example.fmexfirststep

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fmexfirststep.ui.theme.FMEXFirstStepTheme
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FMEXFirstStepTheme {
                FibromyalgiaFirstStepApp()
            }
        }
    }
}

private enum class AppStep {
    Top,
    SavedRecords,
    BasicInfo,
    SelfCheck,
    Result,
    BeforeStart,
    DeepBreathingLevel1,
    DeepBreathingLevel2,
    StandingLevel3,
    DeepSquatLevel32,
    IndoorWalkingLevel4,
    FamilyProgramCompleted,
    SocialRehabilitationTop,
    SocialRehabilitationLevel1,
    SocialRehabilitationLevel2,
    SocialRehabilitationLevel2Solo,
    SocialRehabilitationLevel2Ride,
    SocialRehabilitationLevel3
}

private data class SelfCheckState(
    val pain: Int = 0,
    val fatigue: Int = 0,
    val sleep: Int = 0,
    val breathing: Int = 0,
    val comparison: Int = 0,
    val getUp: Int = 0,
    val sit: Int = 0,
    val stand: Int = 0,
    val indoorWalk: Int = 0,
    val outdoor: Int = 0
)

private data class ProgramLevel(
    val name: String,
    val message: String
)

private data class ExerciseProgram(
    val programName: String,
    val level: String,
    val content: String,
    val countChoices: List<String>
)

private data class SavedExerciseRecord(
    val date: String,
    val time: String,
    val level: String,
    val programName: String,
    val content: String,
    val selfEvaluation: String,
    val preExerciseMemo: String
)

@Composable
private fun FibromyalgiaFirstStepApp() {
    var step by remember { mutableStateOf(AppStep.Top) }
    var checkState by remember { mutableStateOf(SelfCheckState()) }
    var dateText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("") }
    var basicMemo by remember { mutableStateOf("") }
    var level by remember { mutableStateOf<ProgramLevel?>(null) }
    val scrollState = rememberScrollState()

    LaunchedEffect(step) {
        scrollState.scrollTo(0)
    }

    Scaffold { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ScreenBackground),
            color = ScreenBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (step) {
                    AppStep.Top -> TopScreen(
                        onStart = {
                            val now = Date()
                            dateText = SimpleDateFormat("yyyy年M月d日", Locale.JAPAN).format(now)
                            timeText = SimpleDateFormat("HH:mm", Locale.JAPAN).format(now)
                            basicMemo = ""
                            step = AppStep.BasicInfo
                        },
                        onStartSocialProgram = { step = AppStep.SocialRehabilitationTop },
                        onShowRecords = { step = AppStep.SavedRecords }
                    )

                    AppStep.SavedRecords -> SavedRecordsScreen(
                        onBack = { step = AppStep.Top }
                    )

                    AppStep.BasicInfo -> BasicInfoScreen(
                        dateText = dateText,
                        timeText = timeText,
                        memo = basicMemo,
                        onMemoChange = { basicMemo = it },
                        onNext = { step = AppStep.SelfCheck }
                    )

                    AppStep.SelfCheck -> SelfCheckScreen(
                        state = checkState,
                        onStateChange = { checkState = it },
                        onEvaluate = {
                            level = judgeProgramLevel(checkState)
                            step = AppStep.Result
                        }
                    )

                    AppStep.Result -> ResultScreen(
                        level = level ?: judgeProgramLevel(checkState),
                        onNext = { step = AppStep.BeforeStart },
                        onRecheck = { step = AppStep.SelfCheck }
                    )

                    AppStep.BeforeStart -> BeforeStartScreen(
                        onStartProgram = { step = AppStep.DeepBreathingLevel1 }
                    )

                    AppStep.DeepBreathingLevel1 -> DeepBreathingLevel1Screen(
                        preExerciseMemo = basicMemo,
                        onBackToTop = { step = AppStep.Top },
                        onNext = { step = AppStep.DeepBreathingLevel2 }
                    )

                    AppStep.DeepBreathingLevel2 -> DeepBreathingLevel2Screen(
                        preExerciseMemo = basicMemo,
                        onBackToTop = { step = AppStep.Top },
                        onNext = { step = AppStep.StandingLevel3 }
                    )

                    AppStep.StandingLevel3 -> StandingLevel3Screen(
                        preExerciseMemo = basicMemo,
                        onBackToTop = { step = AppStep.Top },
                        onNext = { step = AppStep.DeepSquatLevel32 }
                    )

                    AppStep.DeepSquatLevel32 -> DeepSquatLevel32Screen(
                        preExerciseMemo = basicMemo,
                        onBackToTop = { step = AppStep.Top },
                        onNext = { step = AppStep.IndoorWalkingLevel4 }
                    )

                    AppStep.IndoorWalkingLevel4 -> IndoorWalkingLevel4Screen(
                        preExerciseMemo = basicMemo,
                        onBackToTop = { step = AppStep.Top },
                        onComplete = { step = AppStep.FamilyProgramCompleted }
                    )

                    AppStep.FamilyProgramCompleted -> FamilyProgramCompletedScreen(
                        onBackToTop = { step = AppStep.Top },
                        onStartSocialProgram = { step = AppStep.SocialRehabilitationTop }
                    )

                    AppStep.SocialRehabilitationTop -> SocialRehabilitationTopScreen(
                        onStartLevel1 = { step = AppStep.SocialRehabilitationLevel1 },
                        onStartLevel2 = { step = AppStep.SocialRehabilitationLevel2 },
                        onBackToTop = { step = AppStep.Top }
                    )

                    AppStep.SocialRehabilitationLevel1 -> SocialRehabilitationLevel1Screen(
                        onBack = { step = AppStep.SocialRehabilitationTop }
                    )

                    AppStep.SocialRehabilitationLevel2 -> SocialRehabilitationLevel2Screen(
                        onSolo = { step = AppStep.SocialRehabilitationLevel2Solo },
                        onRide = { step = AppStep.SocialRehabilitationLevel2Ride },
                        onBack = { step = AppStep.SocialRehabilitationTop }
                    )

                    AppStep.SocialRehabilitationLevel2Solo -> SocialRehabilitationLevel2SoloScreen(
                        onBack = { step = AppStep.SocialRehabilitationLevel2 },
                        onNextLevel3 = { step = AppStep.SocialRehabilitationLevel3 }
                    )

                    AppStep.SocialRehabilitationLevel2Ride -> SocialRehabilitationLevel2RideScreen(
                        onBack = { step = AppStep.SocialRehabilitationLevel2 },
                        onNextLevel3 = { step = AppStep.SocialRehabilitationLevel3 }
                    )

                    AppStep.SocialRehabilitationLevel3 -> SocialRehabilitationLevel3Screen(
                        onBack = { step = AppStep.SocialRehabilitationLevel2 }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopScreen(
    onStart: () -> Unit,
    onStartSocialProgram: () -> Unit,
    onShowRecords: () -> Unit
) {
    Text(
        text = "家庭生活復帰プログラム",
        color = TextPrimary,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 34.sp
    )
    Text(
        text = "現在の状態を確認し、安全に次の一歩へ進みます。",
        color = TextPrimary,
        fontSize = 20.sp,
        lineHeight = 28.sp
    )
    MessageCard(
        text = "このアプリは現在の能力を評価したり、患者同士を比較するためのものではありません。\n\n現在の状態は、評価ではなく出発点です。\n\n一人の患者も見捨てないことを基本理念とします。"
    )
    Button(
        onClick = onStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("家庭生活復帰プログラムを開始する")
    }
    Button(
        onClick = onStartSocialProgram,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("社会復帰プログラムを開始する")
    }
    OutlinedButton(
        onClick = onShowRecords,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("保存した記録を見る")
    }
}

@Composable
private fun SavedRecordsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val records = remember { loadExerciseRecordsSafely(context) }

    ScreenTitle("保存した記録")
    if (records.isEmpty()) {
        MessageCard(text = "まだ保存された記録はありません。")
    } else {
        records.forEach { record ->
            SectionCard(
                title = "${record.level} ${record.programName}",
                body = "日付：${record.date}\n\n時刻：${record.time}\n\n実施内容：${record.content}\n\n実施後の自己評価：${record.selfEvaluation}\n\n開始前メモ：${record.preExerciseMemo.ifBlank { "メモなし" }}"
            )
        }
    }
    OutlinedButton(
        onClick = onBack,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("戻る")
    }
}

@Composable
private fun BasicInfoScreen(
    dateText: String,
    timeText: String,
    memo: String,
    onMemoChange: (String) -> Unit,
    onNext: () -> Unit
) {
    ScreenTitle("基本情報")
    Label("日付")
    ValueBox(dateText)
    Label("時間")
    ValueBox(timeText)
    Label("開始前メモ")
    Text(
        text = "運動を始める前に、覚えていることや気になることがあれば記録してください。",
        color = TextPrimary,
        lineHeight = 22.sp
    )
    OutlinedTextField(
        value = memo,
        onValueChange = onMemoChange,
        modifier = Modifier.fillMaxWidth(),
        minLines = 4,
        placeholder = {
            Text("例：昨日よく眠れなかった。朝から首が重い。外出後に疲れが残っている。")
        }
    )
    PrimaryButton(text = "次へ", onClick = onNext)
}

@Composable
private fun SelfCheckScreen(
    state: SelfCheckState,
    onStateChange: (SelfCheckState) -> Unit,
    onEvaluate: () -> Unit
) {
    ScreenTitle("自己評価")
    Text(
        text = "これは点数をつける画面ではありません。今日の現在位置を確認し、安全な次の一歩を決めるための入力です。",
        color = TextPrimary,
        lineHeight = 22.sp
    )

    ChoiceField("痛み", PainChoices, state.pain) { onStateChange(state.copy(pain = it)) }
    ChoiceField("疲労", FatigueChoices, state.fatigue) { onStateChange(state.copy(fatigue = it)) }
    ChoiceField("睡眠", SleepChoices, state.sleep) { onStateChange(state.copy(sleep = it)) }
    ChoiceField("呼吸状態", BreathingChoices, state.breathing) { onStateChange(state.copy(breathing = it)) }
    ChoiceField("昨日との比較", ComparisonChoices, state.comparison) { onStateChange(state.copy(comparison = it)) }
    ChoiceField("起き上がれるか", AbilityChoices, state.getUp) { onStateChange(state.copy(getUp = it)) }
    ChoiceField("座れるか", AbilityChoices, state.sit) { onStateChange(state.copy(sit = it)) }
    ChoiceField("立てるか", AbilityChoices, state.stand) { onStateChange(state.copy(stand = it)) }
    ChoiceField("屋内を歩けるか", AbilityChoices, state.indoorWalk) { onStateChange(state.copy(indoorWalk = it)) }
    ChoiceField("屋外へ出られるか", AbilityChoices, state.outdoor) { onStateChange(state.copy(outdoor = it)) }

    PrimaryButton(text = "現在位置を確認する", onClick = onEvaluate)
}

@Composable
private fun ResultScreen(
    level: ProgramLevel,
    onNext: () -> Unit,
    onRecheck: () -> Unit
) {
    ScreenTitle("プログラム評価")
    MessageCard(
        text = level.name,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )
    MessageCard(text = level.message)
    PrimaryButton(text = "次へ", onClick = onNext)
    OutlinedButton(
        onClick = onRecheck,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("自己評価を見直す")
    }
}

@Composable
private fun BeforeStartScreen(onStartProgram: () -> Unit) {
    ScreenTitle("開始前確認")
    MessageCard(
        text = "すべての運動は深呼吸から始まります。\n\n深呼吸は準備運動ではありません。\n\n今日の身体の状態を確認するための最初の評価です。"
    )
    PrimaryButton(
        text = "運動プログラム開始",
        onClick = onStartProgram
    )
}

@Composable
private fun DeepBreathingLevel1Screen(
    preExerciseMemo: String,
    onBackToTop: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var breathlessness by remember { mutableStateOf(0) }
    var dizziness by remember { mutableStateOf(0) }
    var chestPain by remember { mutableStateOf(0) }
    var afterPractice by remember { mutableStateOf(0) }
    var recordMessage by remember { mutableStateOf("") }

    ScreenTitle("レベル1 深呼吸の練習")
    SectionCard(
        title = "目的",
        body = "正しい深呼吸を身につけることです。\n\n回数を増やすことが目的ではありません。\n\nゆっくりと深く呼吸する感覚を身につけることが目的です。"
    )
    SectionCard(
        title = "練習方法",
        body = "① 楽な姿勢になります。\n\n② 鼻からゆっくり息を吸います。\n\n③ 胸とお腹が自然に動くことを確認します。\n\n④ ゆっくり最後まで息を吐きます。\n\n⑤ これを3回繰り返します。"
    )
    SectionCard(
        title = "実施期間",
        body = "最初の3日間は、この深呼吸の練習のみを行います。\n\n身体が新しい刺激に慣れる時間を大切にしてください。\n\nもし少し悪化した場合は、4日間このレベルを続けてください。"
    )
    Label("安全確認")
    ChoiceField("息苦しさはありませんか。", SafetyCheckChoices, breathlessness) { breathlessness = it }
    ChoiceField("めまいはありませんか。", SafetyCheckChoices, dizziness) { dizziness = it }
    ChoiceField("胸の痛みはありませんか。", SafetyCheckChoices, chestPain) { chestPain = it }
    Label("練習後の状態確認")
    ChoiceField("深呼吸後の状態", AfterPracticeChoices, afterPractice) { afterPractice = it }
    SectionCard(
        title = "次のレベルへ進む条件",
        body = "深呼吸の練習を3日間続け、大きな悪化がないことです。\n\n少し悪化した場合は、4日間続けてから次へ進みます。"
    )
    RecordButton(
        onClick = {
            recordMessage = if (
                saveExerciseRecordSafely(
                    context = context,
                    program = DeepBreathingLevel1Program,
                    count = DeepBreathingCountChoices.first(),
                    selfEvaluation = AfterPracticeChoices[afterPractice],
                    dizziness = SafetyCheckChoices[dizziness],
                    breathlessness = SafetyCheckChoices[breathlessness],
                    strongPain = RecordNotChecked,
                    fallRisk = RecordNotChecked,
                    preExerciseMemo = preExerciseMemo
                )
            ) {
                "今日の記録を保存しました。"
            } else {
                "記録できませんでした。もう一度お試しください。"
            }
        }
    )
    if (recordMessage.isNotBlank()) {
        MessageCard(text = recordMessage)
        PrimaryButton(text = "最初に戻る", onClick = onBackToTop)
    }
    PrimaryButton(text = "レベル2へ進む", onClick = onNext)
}

@Composable
private fun DeepBreathingLevel2Screen(
    preExerciseMemo: String,
    onBackToTop: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var afterPractice by remember { mutableStateOf(0) }
    var recordMessage by remember { mutableStateOf("") }

    ScreenTitle("第1歩 深呼吸 レベル2")
    Text(
        text = "4日目以降",
        color = TextPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 24.sp
    )
    SectionCard(
        title = "開始条件",
        body = "同じ深呼吸プログラムを3日間継続し、大きな悪化がない場合に開始します。\n\n※少し悪化した場合は、4日間同じレベルを継続してから次へ進みます。"
    )
    SectionCard(
        title = "目的",
        body = "胸郭と横隔膜の柔軟性を高め、呼吸運動をさらに改善することを目的とします。"
    )
    SectionCard(
        title = "実施方法",
        body = "まず通常の深呼吸を3回行います。\n\nその後、息を十分吸ったところで、さらに少しだけ息を吸い足します（補気）。\n\n無理に大きく吸う必要はありません。\n\n胸郭と横隔膜が心地よく伸びる程度で十分です。\n\nそのまま数秒保ち、ゆっくり最後まで息を吐きます。\n\nこれを3回繰り返します。"
    )
    SectionCard(
        title = "確認項目",
        body = "・胸が広がる感じがありますか。\n\n・息苦しさはありませんか。\n\n・めまいはありませんか。\n\n・胸の痛みはありませんか。"
    )
    Label("深呼吸後の自己評価")
    ChoiceField("深呼吸後の状態", AfterPracticeChoices, afterPractice) { afterPractice = it }
    SectionCard(
        title = "注意",
        body = "胸や肩に力を入れ過ぎないでください。\n\n身体が心地よく伸びる範囲で行います。\n\n無理をしないことが最も重要です。"
    )
    RecordButton(
        onClick = {
            recordMessage = if (
                saveExerciseRecordSafely(
                    context = context,
                    program = DeepBreathingLevel2Program,
                    count = DeepBreathingCountChoices.first(),
                    selfEvaluation = AfterPracticeChoices[afterPractice],
                    dizziness = RecordNotChecked,
                    breathlessness = RecordNotChecked,
                    strongPain = RecordNotChecked,
                    fallRisk = RecordNotChecked,
                    preExerciseMemo = preExerciseMemo
                )
            ) {
                "今日の記録を保存しました。"
            } else {
                "記録できませんでした。もう一度お試しください。"
            }
        }
    )
    if (recordMessage.isNotBlank()) {
        MessageCard(text = recordMessage)
        PrimaryButton(text = "最初に戻る", onClick = onBackToTop)
    }
    PrimaryButton(text = "レベル3へ進む", onClick = onNext)
}

@Composable
private fun StandingLevel3Screen(
    preExerciseMemo: String,
    onBackToTop: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var dizziness by remember { mutableStateOf(0) }
    var breathlessness by remember { mutableStateOf(0) }
    var strongPain by remember { mutableStateOf(0) }
    var fallRisk by remember { mutableStateOf(0) }
    var afterPractice by remember { mutableStateOf(0) }
    var recordMessage by remember { mutableStateOf("") }

    ScreenTitle("レベル3 起立練習")
    SectionCard(
        title = "目的",
        body = "安全に立ち上がる動作を始めることです。\n\n立ち上がる回数を競うことが目的ではありません。\n\n身体が起立動作に慣れることを目的とします。"
    )
    SectionCard(
        title = "開始条件",
        body = "深呼吸レベル2を3日間継続し、大きな悪化がない場合に開始します。\n\n少し悪化した場合は、4日間継続してから次へ進みます。"
    )
    SectionCard(
        title = "実施方法",
        body = "① 深呼吸を3回行います。\n\n② 安定した椅子に座ります。\n\n③ 必要に応じて手すりや机を使用します。\n\n④ ゆっくり立ち上がります。\n\n⑤ 数秒間立位を保ちます。\n\n⑥ ゆっくり座ります。\n\n最初は 1回 行います。\n\n身体の状態が安定していれば、3日ごと（または4日ごと）に 1回 → 2回 → 3回 と少しずつ増やしてください。"
    )
    Label("安全確認")
    ChoiceField("めまいはありませんか。", SafetyCheckChoices, dizziness) { dizziness = it }
    ChoiceField("息苦しさはありませんか。", SafetyCheckChoices, breathlessness) { breathlessness = it }
    ChoiceField("強い痛みはありませんか。", SafetyCheckChoices, strongPain) { strongPain = it }
    ChoiceField("転倒しそうな感じはありませんか。", SafetyCheckChoices, fallRisk) { fallRisk = it }
    Label("終了後の自己評価")
    ChoiceField("起立練習後の状態", AfterPracticeChoices, afterPractice) { afterPractice = it }
    SectionCard(
        title = "次のレベルへ進む条件",
        body = "起立練習を3回、安全に行えるようになり、大きな悪化がないこと。\n\n少し悪化した場合は、4日間継続してから次へ進みます。"
    )
    RecordButton(
        onClick = {
            recordMessage = if (
                saveExerciseRecordSafely(
                    context = context,
                    program = StandingLevel3Program,
                    count = StandingCountChoices.first(),
                    selfEvaluation = AfterPracticeChoices[afterPractice],
                    dizziness = SafetyCheckChoices[dizziness],
                    breathlessness = SafetyCheckChoices[breathlessness],
                    strongPain = SafetyCheckChoices[strongPain],
                    fallRisk = SafetyCheckChoices[fallRisk],
                    preExerciseMemo = preExerciseMemo
                )
            ) {
                "今日の記録を保存しました。"
            } else {
                "記録できませんでした。もう一度お試しください。"
            }
        }
    )
    if (recordMessage.isNotBlank()) {
        MessageCard(text = recordMessage)
        PrimaryButton(text = "最初に戻る", onClick = onBackToTop)
    }
    PrimaryButton(text = "レベル3-2へ進む", onClick = onNext)
}

@Composable
private fun DeepSquatLevel32Screen(
    preExerciseMemo: String,
    onBackToTop: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var dizziness by remember { mutableStateOf(0) }
    var strongPain by remember { mutableStateOf(0) }
    var fallRisk by remember { mutableStateOf(0) }
    var heldTenSeconds by remember { mutableStateOf(0) }
    var afterPractice by remember { mutableStateOf(0) }
    var recordMessage by remember { mutableStateOf("") }

    ScreenTitle("レベル3-2 和式座り")
    Text(
        text = "Deep Squat",
        color = TextPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 24.sp
    )
    SectionCard(
        title = "目的",
        body = "下肢・股関節・骨盤・体幹の柔軟性と安定性を改善することを目的とします。\n\n和式座りは、日本人が昔から行ってきた自然な姿勢です。\n\n無理に深くしゃがむ必要はありません。\n\n痛みのない範囲で行ってください。"
    )
    SectionCard(
        title = "開始条件",
        body = "起立練習を安全に行えるようになり、大きな悪化がない場合に開始します。\n\n少し悪化した場合は、現在のレベルを4日間継続してから次へ進んでください。"
    )
    SectionCard(
        title = "実施方法",
        body = "① 安定した場所で行います。\n\n② 必要に応じて机や手すりを使用してください。\n\n③ ゆっくり和式座り（Deep Squat）の姿勢になります。\n\n④ 10秒間保持します。\n\n⑤ ゆっくり立ち上がります。\n\n1日1回のみ実施してください。"
    )
    Label("安全確認")
    ChoiceField("めまいはありませんか。", SafetyCheckChoices, dizziness) { dizziness = it }
    ChoiceField("強い痛みはありませんか。", SafetyCheckChoices, strongPain) { strongPain = it }
    ChoiceField("転倒しそうな感じはありませんか。", SafetyCheckChoices, fallRisk) { fallRisk = it }
    Label("記録")
    ChoiceField("10秒保持できたか", HoldTenSecondsChoices, heldTenSeconds) { heldTenSeconds = it }
    Label("終了後の自己評価")
    ChoiceField("和式座り後の状態", AfterPracticeChoices, afterPractice) { afterPractice = it }
    RecordButton(
        onClick = {
            recordMessage = if (
                saveExerciseRecordSafely(
                    context = context,
                    program = DeepSquatLevel32Program,
                    count = HoldTenSecondsChoices[heldTenSeconds],
                    selfEvaluation = AfterPracticeChoices[afterPractice],
                    dizziness = SafetyCheckChoices[dizziness],
                    breathlessness = RecordNotChecked,
                    strongPain = SafetyCheckChoices[strongPain],
                    fallRisk = SafetyCheckChoices[fallRisk],
                    preExerciseMemo = preExerciseMemo
                )
            ) {
                "今日の記録を保存しました。"
            } else {
                "記録できませんでした。もう一度お試しください。"
            }
        }
    )
    if (recordMessage.isNotBlank()) {
        MessageCard(text = recordMessage)
        PrimaryButton(text = "最初に戻る", onClick = onBackToTop)
    }
    PrimaryButton(text = "レベル4へ進む", onClick = onNext)
}

@Composable
private fun IndoorWalkingLevel4Screen(
    preExerciseMemo: String,
    onBackToTop: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    var dizziness by remember { mutableStateOf(0) }
    var breathlessness by remember { mutableStateOf(0) }
    var strongPain by remember { mutableStateOf(0) }
    var fallRisk by remember { mutableStateOf(0) }
    var toilet by remember { mutableStateOf(false) }
    var washroom by remember { mutableStateOf(false) }
    var kitchen by remember { mutableStateOf(false) }
    var diningTable by remember { mutableStateOf(false) }
    var entrance by remember { mutableStateOf(false) }
    var afterPractice by remember { mutableStateOf(0) }
    var recordMessage by remember { mutableStateOf("") }

    val achievedPlaces = listOfNotNull(
        "トイレ".takeIf { toilet },
        "洗面所".takeIf { washroom },
        "台所".takeIf { kitchen },
        "食卓".takeIf { diningTable },
        "玄関".takeIf { entrance }
    )
    val achievedText = achievedPlaces.ifEmpty { listOf("未選択") }.joinToString("、")

    ScreenTitle("レベル4 屋内歩行練習")
    SectionCard(
        title = "目的",
        body = "歩くこと自体が目的ではありません。\n\n日常生活の中で必要な場所へ、安全に移動できるようになることが目的です。\n\n焦らず、一つずつ生活範囲を広げていきます。"
    )
    SectionCard(
        title = "開始条件",
        body = "起立練習を安全に行えるようになり、大きな悪化がない場合に開始します。\n\n少し悪化した場合は、現在のレベルを4日間継続してから次へ進んでください。"
    )
    SectionCard(
        title = "実施方法",
        body = "次の目標を一つずつ達成していきます。\n\n□ トイレまで歩いて行く\n\n□ 洗面所まで歩いて行く\n\n□ 台所まで歩いて行く\n\n□ 食卓まで歩いて行く\n\n□ 玄関まで歩いて行く\n\nすべてを一度に行う必要はありません。\n\nその日に達成できた目標だけで十分です。"
    )
    Label("安全確認")
    ChoiceField("めまいはありませんか。", SafetyCheckChoices, dizziness) { dizziness = it }
    ChoiceField("息苦しさはありませんか。", SafetyCheckChoices, breathlessness) { breathlessness = it }
    ChoiceField("強い痛みはありませんか。", SafetyCheckChoices, strongPain) { strongPain = it }
    ChoiceField("転倒しそうな感じはありませんか。", SafetyCheckChoices, fallRisk) { fallRisk = it }
    Label("今日達成できた場所")
    CheckItem("トイレ", toilet) { toilet = it }
    CheckItem("洗面所", washroom) { washroom = it }
    CheckItem("台所", kitchen) { kitchen = it }
    CheckItem("食卓", diningTable) { diningTable = it }
    CheckItem("玄関", entrance) { entrance = it }
    Label("終了後の自己評価")
    ChoiceField("屋内歩行練習後の状態", AfterPracticeChoices, afterPractice) { afterPractice = it }
    SectionCard(
        title = "記録",
        body = "今日到達できた場所を記録してください。\n\n達成した場所、自己評価、実施日時を保存してください。\n\n途中で症状が悪化した場合は、その時点で終了し、現在到達した場所までを記録してください。"
    )
    RecordButton(
        onClick = {
            recordMessage = if (
                saveExerciseRecordSafely(
                    context = context,
                    program = IndoorWalkingLevel4Program,
                    count = achievedText,
                    selfEvaluation = AfterPracticeChoices[afterPractice],
                    dizziness = SafetyCheckChoices[dizziness],
                    breathlessness = SafetyCheckChoices[breathlessness],
                    strongPain = SafetyCheckChoices[strongPain],
                    fallRisk = SafetyCheckChoices[fallRisk],
                    preExerciseMemo = preExerciseMemo
                )
            ) {
                "今日の記録を保存しました。"
            } else {
                "記録できませんでした。もう一度お試しください。"
            }
        }
    )
    if (recordMessage.isNotBlank()) {
        MessageCard(text = recordMessage)
        PrimaryButton(text = "最初に戻る", onClick = onBackToTop)
    }
    SectionCard(
        title = "確認",
        body = "今日の目標を達成できたことを確認してください。\n\n無理に次の目標へ進む必要はありません。\n\n生活範囲を少しずつ広げることが、このレベルの目的です。"
    )
    PrimaryButton(
        text = "家庭生活復帰プログラム修了へ進む",
        onClick = onComplete
    )
}

@Composable
private fun FamilyProgramCompletedScreen(
    onBackToTop: () -> Unit,
    onStartSocialProgram: () -> Unit
) {
    ScreenTitle("家庭生活復帰プログラム修了")
    MessageCard(
        text = "お疲れさまでした。\n\n家庭生活復帰プログラムを修了しました。\n\n次の目標に進む方は、\n\n社会復帰プログラムを開始してください。"
    )
    PrimaryButton(
        text = "家庭生活復帰プログラムを終了する",
        onClick = onBackToTop
    )
    PrimaryButton(
        text = "社会復帰プログラムを開始する",
        onClick = onStartSocialProgram
    )
}

@Composable
private fun SocialRehabilitationTopScreen(
    onStartLevel1: () -> Unit,
    onStartLevel2: () -> Unit,
    onBackToTop: () -> Unit
) {
    ScreenTitle("社会復帰プログラム")
    MessageCard(
        text = "家庭生活復帰プログラムを修了された方、\n\nまたは医師から勧められた方が対象です。\n\n準備ができたら、\n\n「開始」\n\nを押してください。"
    )
    PrimaryButton(
        text = "開始",
        onClick = onStartLevel1
    )
    PrimaryButton(
        text = "社会復帰編 レベル2 買い物練習",
        onClick = onStartLevel2
    )
    OutlinedButton(
        onClick = onBackToTop,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("トップ画面へ戻る")
    }
}

@Composable
private fun SocialRehabilitationLevel1Screen(
    onBack: () -> Unit
) {
    val now = remember { Date() }
    val dateText = remember { SimpleDateFormat("yyyy年M月d日", Locale.JAPAN).format(now) }
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.JAPAN).format(now) }
    var timeOfDay by remember { mutableStateOf(0) }
    var targetPoint by remember { mutableStateOf(0) }
    var reachedPoint by remember { mutableStateOf(0) }
    var walkedTenSeconds by remember { mutableStateOf(false) }
    var walkedTwentySeconds by remember { mutableStateOf(false) }
    var walkedThirtySeconds by remember { mutableStateOf(false) }
    var restedThirtySeconds by remember { mutableStateOf(false) }
    var restedOneMinute by remember { mutableStateOf(false) }
    var returnedSafely by remember { mutableStateOf(false) }
    var selfEvaluation by remember { mutableStateOf(0) }
    var nextDayWorse by remember { mutableStateOf(0) }

    ScreenTitle("社会復帰編 レベル1")
    Text(
        text = "5分以内の屋外歩行",
        color = TextPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 28.sp
    )
    SectionCard(
        title = "目的",
        body = "自宅から5分以内で行ける場所まで、休みながら歩く練習を行います。\n\n目的地に到達することが目的ではありません。\n\n「ここまでなら安全に行って帰って来られる」という範囲を確認することが目的です。"
    )
    SectionCard(
        title = "実施方法",
        body = "① 自宅から5分以内で行ける目標地点を決めます。\n\n② 最初は10秒歩きます。\n\n③ その後、30秒休みます。\n\n④ 次に20秒歩きます。\n\n⑤ その後、30秒休みます。\n\n⑥ 次に30秒歩きます。\n\n⑦ その後、30秒休みます。\n\n⑧ 以後は、\n\n30秒歩行 → 30秒休み\n\nのペースで、目標地点を目指します。\n\n⑨ 「今日はここまで」と思った場所で止まります。\n\n⑩ その場で1分休みます。\n\n⑪ 同じ道を歩いて自宅へ戻ります。\n\n⑫ 午前1回、午後1回までとします。"
    )
    SectionCard(
        title = "重要ルール",
        body = "・無理に目的地まで行かないでください。\n\n・途中でつらくなったら、その場所を今日の到達点とします。\n\n・到達点で1分休んでから引き返します。\n\n・帰宅後に無理に追加して歩かないでください。\n\n・翌日に悪化していないことを確認してから次へ進みます。"
    )
    Label("記録項目")
    Label("日付")
    ValueBox(dateText)
    Label("時刻")
    ValueBox(timeText)
    ChoiceField("午前／午後", SocialTimeOfDayChoices, timeOfDay) { timeOfDay = it }
    ChoiceField("目標地点", SocialWalkingMinuteChoices, targetPoint) { targetPoint = it }
    ChoiceField("今日の到達地点", SocialWalkingMinuteChoices, reachedPoint) { reachedPoint = it }
    CheckItem("10秒歩行を行えた", walkedTenSeconds) { walkedTenSeconds = it }
    CheckItem("20秒歩行を行えた", walkedTwentySeconds) { walkedTwentySeconds = it }
    CheckItem("30秒歩行を行えた", walkedThirtySeconds) { walkedThirtySeconds = it }
    CheckItem("30秒休憩を守れた", restedThirtySeconds) { restedThirtySeconds = it }
    CheckItem("到達点で1分休憩できた", restedOneMinute) { restedOneMinute = it }
    CheckItem("安全に帰宅できた", returnedSafely) { returnedSafely = it }
    ChoiceField("実施後の自己評価", AfterPracticeChoices, selfEvaluation) { selfEvaluation = it }
    ChoiceField("翌日の悪化", NextDayWorseChoices, nextDayWorse) { nextDayWorse = it }
    SectionCard(
        title = "次へ進む条件",
        body = "午前1回、午後1回の歩行を行っても、\n\n翌日に大きな悪化がないこと。"
    )
    OutlinedButton(
        onClick = onBack,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("戻る")
    }
}

@Composable
private fun SocialRehabilitationLevel2Screen(
    onSolo: () -> Unit,
    onRide: () -> Unit,
    onBack: () -> Unit
) {
    ScreenTitle("社会復帰編 レベル2")
    Text(
        text = "買い物練習",
        color = TextPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 28.sp
    )
    SectionCard(
        title = "目的",
        body = "買い物に行くこと自体が目的ではありません。\n\n買い物中に無理をせず、休みながら安全に行動できる範囲を確認することが目的です。\n\nどちらで買い物を行いますか？"
    )
    PrimaryButton(
        text = "一人でスーパーへ行く",
        onClick = onSolo
    )
    PrimaryButton(
        text = "スーパーまで送ってもらう",
        onClick = onRide
    )
    OutlinedButton(
        onClick = onBack,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("戻る")
    }
}

@Composable
private fun SocialRehabilitationLevel2SoloScreen(
    onBack: () -> Unit,
    onNextLevel3: () -> Unit
) {
    val now = remember { Date() }
    val dateText = remember { SimpleDateFormat("yyyy年M月d日", Locale.JAPAN).format(now) }
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.JAPAN).format(now) }
    var keptActivityAndRest by remember { mutableStateOf(false) }
    var returnedSafely by remember { mutableStateOf(false) }
    var almostExtended by remember { mutableStateOf(false) }
    var avoidedExtraAction by remember { mutableStateOf(false) }
    var continuedThreeDayCycle by remember { mutableStateOf(false) }
    var sleptAfterShopping by remember { mutableStateOf(false) }
    var exceededTimeGreatly by remember { mutableStateOf(false) }
    var strongFatigueAfterReturning by remember { mutableStateOf(false) }
    var selfEvaluation by remember { mutableStateOf(0) }
    var nextDayWorse by remember { mutableStateOf(0) }

    ScreenTitle("社会復帰編 レベル2")
    Text(
        text = "一人でスーパーへ行く",
        color = TextPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 28.sp
    )
    SectionCard(
        title = "目的",
        body = "買い物に行くこと自体が目的ではありません。\n\n買い物中に無理をせず、休みながら安全に行動できる範囲を確認することが目的です。\n\n買い物は楽しくなりやすく、やり過ぎて失敗することがあります。\n\nそのため、時間と休憩を守ることを最優先にしてください。"
    )
    SectionCard(
        title = "実施方法",
        body = "1. 社会復帰編レベル1の歩行パターンでスーパーへ向かいます。\n\n2. 店に入ったら、まず30秒休みます。\n\n3. 30秒だけ買い物をします。\n\n4. その後、30秒休みます。\n\n5. 以後は、\n\n30秒買い物 → 30秒休み\n\nを繰り返します。\n\n6. 店内での買い物時間は、合計5分を超えないようにしてください。\n\n7. 買い物が終わったら、\n\n30秒歩行 → 30秒休み\n\nの歩行パターンで帰宅します。"
    )
    SectionCard(
        title = "重要ルール",
        body = "・30秒歩行・30秒休憩でスーパーへ向かいます。\n\n・店内での買い物時間は5分以内です。\n\n・帰りも30秒歩行・30秒休憩を守ります。\n\n・楽しくなっても延長しないでください。\n\n・帰宅できる体力を必ず残してください。"
    )

    Label("記録項目")
    Label("日付")
    ValueBox(dateText)
    Label("時刻")
    ValueBox(timeText)
    Label("実施方法")
    ValueBox("一人でスーパーへ行く")
    Label("店内での買い物時間")
    ValueBox("5分以内")
    CheckItem("30秒活動と30秒休憩を守れたか", keptActivityAndRest) { keptActivityAndRest = it }
    CheckItem("安全に帰宅できたか", returnedSafely) { returnedSafely = it }
    CheckItem("楽しくなって延長しそうになったか", almostExtended) { almostExtended = it }
    CheckItem("買い物後に無理な追加行動をしなかった", avoidedExtraAction) { avoidedExtraAction = it }
    CheckItem("3日サイクルで安定して確認できた", continuedThreeDayCycle) { continuedThreeDayCycle = it }
    CheckItem("買い物後に寝込んだ", sleptAfterShopping) { sleptAfterShopping = it }
    CheckItem("予定時間を大きく超えた", exceededTimeGreatly) { exceededTimeGreatly = it }
    CheckItem("帰宅後に強い疲労が出た", strongFatigueAfterReturning) { strongFatigueAfterReturning = it }
    ChoiceField("実施後の自己評価", AfterPracticeChoices, selfEvaluation) { selfEvaluation = it }
    ChoiceField("翌日の悪化", NextDayWorseChoices, nextDayWorse) { nextDayWorse = it }
    SectionCard(
        title = "次の段階へ進む目安",
        body = "□ 買い物中に30秒活動・30秒休憩を続けられた\n\n□ 買い物時間を守れた\n\n□ 安全に帰宅できた\n\n□ 翌日に大きな悪化がなかった\n\nすべてを確認できたら、次の段階へ進むことを考えましょう。"
    )
    SectionCard(
        title = "一つ前の段階へ戻る目安",
        body = "□ 翌日に明らかな悪化があった\n\n□ 買い物後に寝込んだ\n\n□ 安全に帰宅できなかった\n\n□ 楽しくなって予定時間を大きく超えてしまった\n\n一つでも当てはまる場合は、一つ前の段階へ戻ることを考えましょう。"
    )
    MessageCard(
        text = "このプログラムは合格・不合格を判定するものではありません。\n\n身体の状態を確認しながら、安全に次の段階へ進むための目安として使ってください。"
    )
    NextDayPainCompassGuide()
    CalmNextStageButton(
        text = "次の段階へ進む",
        onClick = onNextLevel3
    )
    CalmBackButton(onClick = onBack)
}

@Composable
private fun SocialRehabilitationLevel2RideScreen(
    onBack: () -> Unit,
    onNextLevel3: () -> Unit
) {
    val now = remember { Date() }
    val dateText = remember { SimpleDateFormat("yyyy年M月d日", Locale.JAPAN).format(now) }
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.JAPAN).format(now) }
    var keptActivityAndRest by remember { mutableStateOf(false) }
    var usedCart by remember { mutableStateOf(false) }
    var returnedSafely by remember { mutableStateOf(false) }
    var almostExtended by remember { mutableStateOf(false) }
    var avoidedExtraAction by remember { mutableStateOf(false) }
    var continuedThreeDayCycle by remember { mutableStateOf(false) }
    var sleptAfterShopping by remember { mutableStateOf(false) }
    var exceededTimeGreatly by remember { mutableStateOf(false) }
    var strongFatigueAfterReturning by remember { mutableStateOf(false) }
    var selfEvaluation by remember { mutableStateOf(0) }
    var nextDayWorse by remember { mutableStateOf(0) }

    ScreenTitle("社会復帰編 レベル2")
    Text(
        text = "スーパーまで送ってもらう",
        color = TextPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 28.sp
    )
    SectionCard(
        title = "目的",
        body = "買い物に行くこと自体が目的ではありません。\n\n買い物中に無理をせず、休みながら安全に行動できる範囲を確認することが目的です。\n\n買い物は楽しくなりやすく、やり過ぎて失敗することがあります。\n\nそのため、時間と休憩を守ることを最優先にしてください。"
    )
    SectionCard(
        title = "実施方法",
        body = "1. スーパーまで家族や知人に送ってもらいます。\n\n2. 店に入ったら、カートにつかまります。\n\n3. カートにつかまりながら、30秒動きます。\n\n4. その後、30秒休みます。\n\n5. 以後は、\n\n30秒動く → 30秒休む\n\nを繰り返します。\n\n6. 店内での買い物時間は、合計10分を超えないようにしてください。"
    )
    SectionCard(
        title = "重要ルール",
        body = "・カートにつかまりながら行います。\n\n・30秒活動・30秒休憩を守ります。\n\n・店内での買い物時間は10分以内です。\n\n・楽に感じても延長しないでください。\n\n・楽しくなってやり過ぎることが一番の注意点です。"
    )
    Label("記録項目")
    Label("日付")
    ValueBox(dateText)
    Label("時刻")
    ValueBox(timeText)
    Label("実施方法")
    ValueBox("スーパーまで送ってもらう")
    Label("店内での買い物時間")
    ValueBox("10分以内")
    CheckItem("30秒活動と30秒休憩を守れたか", keptActivityAndRest) { keptActivityAndRest = it }
    CheckItem("カートを使用したか", usedCart) { usedCart = it }
    CheckItem("安全に帰宅できたか", returnedSafely) { returnedSafely = it }
    CheckItem("楽しくなって延長しそうになったか", almostExtended) { almostExtended = it }
    CheckItem("買い物後に無理な追加行動をしなかった", avoidedExtraAction) { avoidedExtraAction = it }
    CheckItem("3日サイクルで安定して確認できた", continuedThreeDayCycle) { continuedThreeDayCycle = it }
    CheckItem("買い物後に寝込んだ", sleptAfterShopping) { sleptAfterShopping = it }
    CheckItem("予定時間を大きく超えた", exceededTimeGreatly) { exceededTimeGreatly = it }
    CheckItem("帰宅後に強い疲労が出た", strongFatigueAfterReturning) { strongFatigueAfterReturning = it }
    ChoiceField("実施後の自己評価", AfterPracticeChoices, selfEvaluation) { selfEvaluation = it }
    ChoiceField("翌日の悪化", NextDayWorseChoices, nextDayWorse) { nextDayWorse = it }
    SectionCard(
        title = "次の段階へ進む目安",
        body = "□ 買い物中に30秒活動・30秒休憩を続けられた\n\n□ 買い物時間を守れた\n\n□ 安全に帰宅できた\n\n□ 翌日に大きな悪化がなかった\n\nすべてを確認できたら、次の段階へ進むことを考えましょう。"
    )
    SectionCard(
        title = "一つ前の段階へ戻る目安",
        body = "□ 翌日に明らかな悪化があった\n\n□ 買い物後に寝込んだ\n\n□ 安全に帰宅できなかった\n\n□ 楽しくなって予定時間を大きく超えてしまった\n\n一つでも当てはまる場合は、一つ前の段階へ戻ることを考えましょう。"
    )
    MessageCard(
        text = "このプログラムは合格・不合格を判定するものではありません。\n\n身体の状態を確認しながら、安全に次の段階へ進むための目安として使ってください。"
    )
    NextDayPainCompassGuide()
    CalmNextStageButton(
        text = "次の段階へ進む",
        onClick = onNextLevel3
    )
    CalmBackButton(onClick = onBack)
}

@Composable
private fun NextDayPainCompassGuide() {
    var message by remember { mutableStateOf("") }

    SectionCard(
        title = "翌日記録の案内",
        body = "買い物や外出は、身体への負荷が大きい活動です。\n\n当日の状態だけではなく、翌日の状態を確認することが大切です。\n\n明日、疼痛コンパスに戻って、痛み・疲労・回復の状態を記録してください。\n\n翌日の記録が、次の段階へ進むか、同じ段階を続けるか、一つ前の段階へ戻るかを判断する大切な情報になります。"
    )
    PrimaryButton(
        text = "疼痛コンパスに戻る",
        onClick = {
            message = "明日、疼痛コンパスで翌日の状態を記録してください。"
        }
    )
    if (message.isNotBlank()) {
        MessageCard(text = message)
    }
}

@Composable
private fun SocialRehabilitationLevel3Screen(
    onBack: () -> Unit
) {
    ScreenTitle("社会復帰編 レベル3")
    MessageCard(
        text = "社会復帰編 レベル3は現在作成中です。"
    )
    OutlinedButton(
        onClick = onBack,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("戻る")
    }
}

@Composable
private fun ExerciseRecordScreen(
    program: ExerciseProgram?,
    hasNext: Boolean,
    nextButtonText: String,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val currentProgram = program ?: DeepBreathingLevel1Program
    val now = remember(currentProgram) { Date() }
    val dateText = remember(currentProgram) { SimpleDateFormat("yyyy年M月d日", Locale.JAPAN).format(now) }
    val timeText = remember(currentProgram) { SimpleDateFormat("HH:mm", Locale.JAPAN).format(now) }
    var count by remember(currentProgram) { mutableStateOf(0) }
    var selfEvaluation by remember(currentProgram) { mutableStateOf(0) }
    var dizziness by remember(currentProgram) { mutableStateOf(0) }
    var breathlessness by remember(currentProgram) { mutableStateOf(0) }
    var strongPain by remember(currentProgram) { mutableStateOf(0) }
    var fallRisk by remember(currentProgram) { mutableStateOf(0) }
    var saved by remember(currentProgram) { mutableStateOf(false) }

    ScreenTitle("運動記録")
    Label("実施日")
    ValueBox(dateText)
    Label("実施時刻")
    ValueBox(timeText)
    SectionCard(
        title = "プログラム",
        body = "プログラム名：${currentProgram.programName}\n\nレベル：${currentProgram.level}\n\n実施内容：${currentProgram.content}"
    )
    ChoiceField("実施回数", currentProgram.countChoices, count) { count = it }
    ChoiceField("実施後の自己評価", AfterPracticeChoices, selfEvaluation) { selfEvaluation = it }
    Label("安全確認")
    ChoiceField("めまいなし", RecordSafetyChoices, dizziness) { dizziness = it }
    ChoiceField("息苦しさなし", RecordSafetyChoices, breathlessness) { breathlessness = it }
    ChoiceField("強い痛みなし", RecordSafetyChoices, strongPain) { strongPain = it }
    ChoiceField("転倒しそうな感じなし", RecordSafetyChoices, fallRisk) { fallRisk = it }

    if (saved) {
        MessageCard(text = "今日の記録を保存しました。")
    } else {
        PrimaryButton(
            text = "記録を保存",
            onClick = {
                saveExerciseRecord(
                    context = context,
                    dateText = dateText,
                    timeText = timeText,
                    program = currentProgram,
                    count = currentProgram.countChoices[count],
                    selfEvaluation = AfterPracticeChoices[selfEvaluation],
                    dizziness = RecordSafetyChoices[dizziness],
                    breathlessness = RecordSafetyChoices[breathlessness],
                    strongPain = RecordSafetyChoices[strongPain],
                    fallRisk = RecordSafetyChoices[fallRisk]
                )
                saved = true
            }
        )
    }

    if (saved && hasNext) {
        PrimaryButton(text = nextButtonText.ifBlank { "次へ" }, onClick = onContinue)
    }
}

@Composable
private fun SectionCard(
    title: String,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 24.sp
            )
            Text(
                text = body,
                color = TextPrimary,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
private fun ScreenTitle(text: String) {
    Text(
        text = text,
        color = TextPrimary,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp
    )
}

@Composable
private fun Label(text: String) {
    Text(
        text = text,
        color = TextPrimary,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun ValueBox(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            color = TextPrimary
        )
    }
}

@Composable
private fun ChoiceField(
    label: String,
    choices: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label(label)
        OutlinedTextField(
            value = choices[selectedIndex],
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Button(onClick = { expanded = true }) {
                    Text("選択")
                }
            }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            choices.forEachIndexed { index, choice ->
                DropdownMenuItem(
                    text = { Text(choice) },
                    onClick = {
                        onSelected(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MessageCard(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            color = TextPrimary,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text(text)
    }
}

@Composable
private fun CalmNextStageButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CalmDeepTeal,
            contentColor = Color.White
        )
    ) {
        Text(text)
    }
}

@Composable
private fun CalmBackButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color.Black
        ),
        border = BorderStroke(1.dp, CalmSubButtonBorder)
    ) {
        Text("戻る")
    }
}

@Composable
private fun RecordButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text("記録する")
    }
}

@Composable
private fun CheckItem(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = text,
            color = TextPrimary
        )
    }
}

private fun judgeProgramLevel(state: SelfCheckState): ProgramLevel {
    return when {
        state.getUp == 2 || state.sit == 2 -> ProgramLevel(
            "寝たきりレベル",
            "今日は横になった状態から始めます。深呼吸で身体の状態を確認し、無理に起き上がらなくて大丈夫です。"
        )

        state.stand == 2 -> ProgramLevel(
            "座位レベル",
            "今日は座位を安全な出発点にします。座った状態で身体の反応を確認しながら進めます。"
        )

        state.indoorWalk == 2 -> ProgramLevel(
            "立位レベル",
            "今日は立位を安全な出発点にします。立つ動作を急がず、短く確認しながら進めます。"
        )

        state.outdoor == 2 || hasStrongBurden(state) -> ProgramLevel(
            "屋内歩行レベル",
            "今日は屋内歩行を安全な出発点にします。屋外へ進む前に、室内で身体の反応を確認します。"
        )

        else -> ProgramLevel(
            "屋外歩行レベル",
            "今日は屋外歩行を安全な出発点にできます。最初は短く、深呼吸から始めます。"
        )
    }
}

private fun hasStrongBurden(state: SelfCheckState): Boolean {
    return state.pain >= 3 ||
        state.fatigue >= 3 ||
        state.sleep >= 3 ||
        state.breathing >= 2 ||
        state.comparison >= 3
}

private fun saveExerciseRecordSafely(
    context: Context,
    program: ExerciseProgram,
    count: String,
    selfEvaluation: String,
    dizziness: String,
    breathlessness: String,
    strongPain: String,
    fallRisk: String,
    preExerciseMemo: String = ""
): Boolean {
    return runCatching {
        val now = Date()
        saveExerciseRecord(
            context = context,
            dateText = SimpleDateFormat("yyyy年M月d日", Locale.JAPAN).format(now),
            timeText = SimpleDateFormat("HH:mm", Locale.JAPAN).format(now),
            program = program,
            count = count,
            selfEvaluation = selfEvaluation,
            dizziness = dizziness,
            breathlessness = breathlessness,
            strongPain = strongPain,
            fallRisk = fallRisk,
            preExerciseMemo = preExerciseMemo
        )
    }.isSuccess
}

private fun saveExerciseRecord(
    context: Context,
    dateText: String,
    timeText: String,
    program: ExerciseProgram,
    count: String,
    selfEvaluation: String,
    dizziness: String,
    breathlessness: String,
    strongPain: String,
    fallRisk: String,
    preExerciseMemo: String = ""
) {
    val preferences = context.getSharedPreferences(ExerciseRecordPreferencesName, Context.MODE_PRIVATE)
    val records = JSONArray(preferences.getString(ExerciseRecordListKey, "[]") ?: "[]")
    val record = JSONObject()
        .put("date", dateText)
        .put("time", timeText)
        .put("programName", program.programName)
        .put("level", program.level)
        .put("content", program.content)
        .put("count", count)
        .put("selfEvaluation", selfEvaluation)
        .put("preExerciseMemo", preExerciseMemo)
        .put(
            "safety",
            JSONObject()
                .put("dizziness", dizziness)
                .put("breathlessness", breathlessness)
                .put("strongPain", strongPain)
                .put("fallRisk", fallRisk)
        )
    records.put(record)
    preferences.edit().putString(ExerciseRecordListKey, records.toString()).apply()
}

private fun loadExerciseRecordsSafely(context: Context): List<SavedExerciseRecord> {
    return runCatching {
        val preferences = context.getSharedPreferences(ExerciseRecordPreferencesName, Context.MODE_PRIVATE)
        val records = JSONArray(preferences.getString(ExerciseRecordListKey, "[]") ?: "[]")
        List(records.length()) { index ->
            val record = records.getJSONObject(index)
            SavedExerciseRecord(
                date = record.optString("date"),
                time = record.optString("time"),
                level = record.optString("level"),
                programName = record.optString("programName"),
                content = record.optString("content"),
                selfEvaluation = record.optString("selfEvaluation"),
                preExerciseMemo = record.optString("preExerciseMemo")
            )
        }.asReversed()
    }.getOrDefault(emptyList())
}

private val PainChoices = listOf("痛くない", "軽い", "少しある", "強い", "かなり強い", "動くのがつらい")
private val FatigueChoices = listOf("無し", "軽い", "少しある", "強い", "かなり強い", "休息が必要")
private val SleepChoices = listOf("眠れた", "少し眠れた", "眠りが浅い", "ほとんど眠れない")
private val BreathingChoices = listOf("落ち着いている", "少し浅い", "苦しさがある", "苦しさが強い")
private val ComparisonChoices = listOf("昨日より良い", "少し良い", "変わらない", "少し悪い", "かなり悪い")
private val AbilityChoices = listOf("できる", "少しならできる", "今日は難しい")
private val SafetyCheckChoices = listOf("ない", "少しある", "ある")
private val AfterPracticeChoices = listOf("楽になった", "変わらない", "少しつらい")
private val RecordSafetyChoices = listOf("はい", "少し不安あり", "いいえ")
private val HoldTenSecondsChoices = listOf("できた", "少しできた", "今日は難しい")
private val SocialTimeOfDayChoices = listOf("午前", "午後")
private val SocialWalkingMinuteChoices = listOf("1分", "2分", "3分", "4分", "5分")
private val NextDayWorseChoices = listOf("なし", "少しあり", "明らかにあり")
private const val RecordNotChecked = "未確認"
private val DeepBreathingCountChoices = listOf("3回")
private val StandingCountChoices = listOf("1回", "2回", "3回")

private val DeepBreathingLevel1Program = ExerciseProgram(
    programName = "深呼吸の練習",
    level = "レベル1",
    content = "鼻からゆっくり息を吸い、胸とお腹の自然な動きを確認しながら、ゆっくり最後まで息を吐きます。",
    countChoices = DeepBreathingCountChoices
)

private val DeepBreathingLevel2Program = ExerciseProgram(
    programName = "深呼吸",
    level = "レベル2",
    content = "通常の深呼吸を3回行った後、息を十分吸ったところで少しだけ吸い足し、数秒保ってからゆっくり吐きます。",
    countChoices = DeepBreathingCountChoices
)

private val StandingLevel3Program = ExerciseProgram(
    programName = "起立練習",
    level = "レベル3",
    content = "安定した椅子から必要に応じて手すりや机を使用し、ゆっくり立ち上がって数秒保ち、ゆっくり座ります。",
    countChoices = StandingCountChoices
)

private val DeepSquatLevel32Program = ExerciseProgram(
    programName = "和式座り（Deep Squat）",
    level = "レベル3-2",
    content = "安定した場所で必要に応じて机や手すりを使用し、ゆっくり和式座りの姿勢になって10秒間保持します。",
    countChoices = HoldTenSecondsChoices
)

private val IndoorWalkingLevel4Program = ExerciseProgram(
    programName = "屋内歩行練習",
    level = "レベル4",
    content = "日常生活の中で必要な場所へ、安全に移動できるように、達成できる場所を一つずつ広げます。",
    countChoices = listOf("トイレ", "洗面所", "台所", "食卓", "玄関")
)

private const val ExerciseRecordPreferencesName = "exercise_records"
private const val ExerciseRecordListKey = "records"

private val ScreenBackground = Color(0xFFF7FAF8)
private val TextPrimary = Color(0xFF1F2D2A)
private val CalmDeepTeal = Color(0xFF1F6B5C)
private val CalmSubButtonBorder = Color(0xFFE0E3E1)

@Preview(showBackground = true)
@Composable
private fun FibromyalgiaFirstStepPreview() {
    FMEXFirstStepTheme {
        FibromyalgiaFirstStepApp()
    }
}
