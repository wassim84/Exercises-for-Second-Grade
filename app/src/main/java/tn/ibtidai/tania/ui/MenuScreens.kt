package tn.ibtidai.tania.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.ibtidai.tania.R
import tn.ibtidai.tania.data.Prefs

/** صفحات القائمة */
enum class MenuPage(val title: String, val emoji: String) {
    PROFILE("ملفّي", "👤"),
    SETTINGS("الإعدادات", "⚙️"),
    ABOUT("حول التطبيق", "ℹ️"),
}

private val MenuColor = Color(0xFF3F51B5)

/** زرّ ☰ في الشريط العلوي يفتح القائمة */
@Composable
fun MainMenuButton(onPage: (MenuPage) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) { Text("☰", color = Color.White, fontSize = 26.sp) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            MenuPage.entries.forEach { p ->
                DropdownMenuItem(
                    text = { Text("${p.emoji}  ${p.title}", fontSize = 20.sp) },
                    onClick = { open = false; onPage(p) },
                )
            }
        }
    }
}

@Composable
fun MenuPageScreen(page: MenuPage, prefs: Prefs, onBack: () -> Unit, onCheckUpdates: () -> Unit) {
    Scaffold(topBar = { TaniaTopBar(page.title, MenuColor, onBack) }) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (page) {
                MenuPage.PROFILE -> ProfileContent(prefs, onBack)
                MenuPage.SETTINGS -> SettingsContent(prefs, onCheckUpdates)
                MenuPage.ABOUT -> AboutContent()
            }
        }
    }
}

@Composable
private fun ProfileContent(prefs: Prefs, onDone: () -> Unit) {
    var name by remember { mutableStateOf(prefs.childName) }
    var school by remember { mutableStateOf(prefs.school) }
    Text("👦👧", fontSize = 64.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    OutlinedTextField(
        value = name, onValueChange = { name = it }, singleLine = true,
        label = { Text("اسمي") }, textStyle = TextStyle(fontSize = 22.sp),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = school, onValueChange = { school = it }, singleLine = true,
        label = { Text("مدرستي") }, textStyle = TextStyle(fontSize = 22.sp),
        modifier = Modifier.fillMaxWidth(),
    )
    Text("السنة الثانية ابتدائي", fontSize = 20.sp, color = Color.Gray)
    Button(
        onClick = { prefs.childName = name; prefs.school = school; onDone() },
        colors = ButtonDefaults.buttonColors(containerColor = Correct),
        modifier = Modifier.fillMaxWidth().height(56.dp),
    ) { Text("💾 حفظ", fontSize = 20.sp) }
}

@Composable
private fun SettingsContent(prefs: Prefs, onCheckUpdates: () -> Unit) {
    var auto by remember { mutableStateOf(prefs.autoUpdate) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text("تحميل التمارين الجديدة تلقائيًا", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("عند فتح التطبيق، إن وُجد إنترنت", fontSize = 16.sp, color = Color.Gray)
        }
        Switch(checked = auto, onCheckedChange = { auto = it; prefs.autoUpdate = it })
    }
    HorizontalDivider()
    Button(
        onClick = onCheckUpdates,
        modifier = Modifier.fillMaxWidth().height(56.dp),
    ) { Text("🔄 البحث عن تمارين جديدة الآن", fontSize = 19.sp) }
}

@Composable
private fun AboutContent() {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ic_logo),
            contentDescription = null,
            modifier = Modifier.size(120.dp),
        )
    }
    Text(
        "الثانية ابتدائي", fontSize = 26.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
    )
    if (version.isNotBlank()) {
        Text("الإصدار $version", fontSize = 16.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
    Text(
        "تطبيق تمارين تفاعليّة لتلاميذ السنة الثانية من التعليم الابتدائي في تونس: " +
            "رياضيات، قراءة، إنتاج كتابي، إيقاظ علمي وتربية إسلاميّة، مقسّمة على الثلاثيات الثلاثة.\n\n" +
            "يكتب التلميذ إجاباته ثم يضغط «تحقّق»، فتظهر الإجابة الصحيحة بالأخضر والخاطئة بالأحمر.\n\n" +
            "يعمل التطبيق دون إنترنت، ولا يجمع أيّ معلومات شخصيّة: الاسم يبقى على الهاتف فقط.",
        fontSize = 19.sp, lineHeight = 30.sp,
    )
}
