package com.offlineclub.app

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Cream = Color(0xFFF7F5EC)
private val Sage = Color(0xFFDCE7D8)
private val Forest = Color(0xFF315B48)
private val Sand = Color(0xFFECE5D5)
private val Ink = Color(0xFF26352D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OfflineClubApp(
            hasUsageAccess = { hasUsageAccess() },
            openUsageSettings = { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        ) }
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        return appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        ) == AppOpsManager.MODE_ALLOWED
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineClubApp(hasUsageAccess: () -> Boolean, openUsageSettings: () -> Unit) {
    var selected by remember { mutableIntStateOf(0) }
    var goal by remember { mutableIntStateOf(3) }
    var focusMinutes by remember { mutableIntStateOf(25) }
    var trackingGranted by remember { mutableStateOf(hasUsageAccess()) }
    val tabs = listOf("الرئيسية", "التركيز", "الأهداف", "التحديات", "حسابي")

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            secondary = Sage,
            background = Cream,
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Cream,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("OFFLINE CLUB", fontWeight = FontWeight.ExtraBold, color = Forest, letterSpacing = 1.sp)
                            Text("وقت أقل فالتليفون، حياة أكثر", fontSize = 12.sp, color = Ink.copy(alpha = .65f))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Cream)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val icons = listOf(Icons.Default.Home, Icons.Default.Timer, Icons.Default.Flag, Icons.Default.EmojiEvents, Icons.Default.Person)
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    trackingGranted = trackingGranted,
                    onGrant = {
                        openUsageSettings()
                    },
                    goal = goal
                )
                1 -> FocusScreen(Modifier.padding(padding), focusMinutes) { focusMinutes = it }
                2 -> GoalsScreen(Modifier.padding(padding), goal) { goal = it }
                3 -> ChallengesScreen(Modifier.padding(padding))
                else -> ProfileScreen(Modifier.padding(padding), trackingGranted) {
                    openUsageSettings()
                    trackingGranted = hasUsageAccess()
                }
            }
        }
    }
}

@Composable
private fun PageColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = { item { Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content) } }
    )
}

@Composable
private fun HomeScreen(modifier: Modifier, trackingGranted: Boolean, onGrant: () -> Unit, goal: Int) {
    PageColumn(modifier) {
        Text("مرحبا بيك 👋", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest)
        Text("اليوم فرصة جديدة باش ترجع تتحكم فوقتك.", color = Ink.copy(alpha = .7f))
        Card(colors = CardDefaults.cardColors(containerColor = Sage), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("وقت استعمال الهاتف اليوم", fontWeight = FontWeight.SemiBold)
                Text("-- ساعة -- دقيقة", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Forest)
                Text("ربط صلاحية تتبع الاستعمال باش يبان الوقت الحقيقي.")
                Button(onClick = onGrant, colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
                    Text(if (trackingGranted) "إعدادات تتبع الاستعمال" else "فعّل تتبع الاستعمال")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("الهدف اليومي", "$goal س", Modifier.weight(1f))
            StatCard("وقت التركيز", "0 د", Modifier.weight(1f))
        }
        SectionCard("خطوة صغيرة اليوم", "خلي التليفون بعيد عليك لمدة 20 دقيقة وجرب تدير حاجة كتعجبك.")
        SectionCard("تحدي اليوم 🌱", "ساعة بلا تصفح عشوائي. واش تقدر عليها؟")
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Ink.copy(alpha = .65f), fontSize = 12.sp)
            Text(value, color = Forest, fontWeight = FontWeight.Bold, fontSize = 21.sp)
        }
    }
}

@Composable
private fun SectionCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Forest, fontWeight = FontWeight.Bold)
            Text(body, color = Ink.copy(alpha = .8f))
        }
    }
}

@Composable
private fun FocusScreen(modifier: Modifier, minutes: Int, onMinutes: (Int) -> Unit) {
    var running by remember { mutableStateOf(false) }
    PageColumn(modifier) {
        Text("وقت التركيز", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest)
        SectionCard("جلسة تركيز", "اختار المدة وخلي المشتتات على جنب.")
        Card(colors = CardDefaults.cardColors(containerColor = Sage), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$minutes دقيقة", fontSize = 34.sp, color = Forest, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 25, 45, 60).forEach {
                        FilterChip(selected = minutes == it, onClick = { onMinutes(it) }, label = { Text("$it د") })
                    }
                }
                Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
                    Text(if (running) "وقف الجلسة" else "بدا التركيز")
                }
                Text(if (running) "الجلسة بدات — بالتوفيق 🌿" else "ملي تكون واجد، بدا الجلسة.")
            }
        }
    }
}

@Composable
private fun GoalsScreen(modifier: Modifier, goal: Int, onGoal: (Int) -> Unit) {
    PageColumn(modifier) {
        Text("الأهداف والعادات", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest)
        SectionCard("الهدف اليومي", "حدد شحال بغيتي يكون الحد الأقصى لاستعمال الهاتف.")
        listOf(2, 3, 4, 5, 6).forEach { h ->
            Card(colors = CardDefaults.cardColors(containerColor = if (goal == h) Sage else Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("$h ساعات", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    RadioButton(selected = goal == h, onClick = { onGoal(h) })
                }
            }
        }
        SectionCard("عادة مقترحة", "أول 30 دقيقة من نهارك بلا هاتف.")
    }
}

@Composable
private fun ChallengesScreen(modifier: Modifier) {
    PageColumn(modifier) {
        Text("التحديات", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest)
        SectionCard("تحدي 7 أيام", "نقص من التصفح العشوائي كل نهار، وخلي وقت أكثر للحياة الواقعية.")
        SectionCard("نهار بلا هاتف فالصباح", "بدا نهارك بلا شبكات اجتماعية لمدة 30 دقيقة.")
        SectionCard("ساعة ديال القراءة", "بدل ساعة ديال التصفح بساعة قراءة.")
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier, granted: Boolean, onSettings: () -> Unit) {
    PageColumn(modifier) {
        Text("حسابي", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest)
        SectionCard("OFFLINE CLUB", "نسخة تجريبية أولى. الإعدادات والمزامنة السحابية غادي يتزادوا فالمراحل الجاية.")
        SectionCard("صلاحية تتبع الاستعمال", if (granted) "الصلاحية مفعّلة." else "الصلاحية مازال ما تفعّلاتش.")
        Button(onClick = onSettings, colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
            Text("إعدادات الهاتف")
        }
    }
}
