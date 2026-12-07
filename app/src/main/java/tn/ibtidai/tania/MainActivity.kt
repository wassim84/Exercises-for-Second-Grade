package tn.ibtidai.tania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import tn.ibtidai.tania.data.Exercise
import tn.ibtidai.tania.data.ExerciseRepository
import tn.ibtidai.tania.data.Prefs
import tn.ibtidai.tania.data.Subject
import tn.ibtidai.tania.data.Trimester
import tn.ibtidai.tania.ui.ExerciseListScreen
import tn.ibtidai.tania.ui.ExerciseScreen
import tn.ibtidai.tania.ui.HomeScreen
import tn.ibtidai.tania.ui.MenuPage
import tn.ibtidai.tania.ui.MenuPageScreen
import tn.ibtidai.tania.ui.SplashScreen
import tn.ibtidai.tania.ui.TaniaTheme
import tn.ibtidai.tania.ui.TrimesterScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ExerciseRepository(applicationContext)
        val prefs = Prefs(applicationContext)
        setContent {
            TaniaTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    App(repo, prefs)
                }
            }
        }
    }
}

@Composable
private fun App(repo: ExerciseRepository, prefs: Prefs) {
    var menuPage by remember { mutableStateOf<MenuPage?>(null) }
    var childName by remember { mutableStateOf(prefs.childName) }
    var manualSync by remember { mutableIntStateOf(0) }
    var trimester by remember { mutableStateOf<Trimester?>(null) }
    var subject by remember { mutableStateOf<Subject?>(null) }
    var exercise by remember { mutableStateOf<Exercise?>(null) }
    var contentVersion by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<String?>(null) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2500)
        showSplash = false
    }

    // عند فتح التطبيق (إن كان التحديث التلقائي مفعّلًا) أو عند الضغط على «البحث الآن» في الإعدادات:
    // نتحقق من وجود تمارين جديدة على GitHub (بدون إنترنت نكمل بما هو موجود)
    LaunchedEffect(manualSync) {
        val manual = manualSync > 0
        if (!manual && !prefs.autoUpdate) return@LaunchedEffect
        if (manual) notice = "⏳ جارٍ البحث عن تمارين جديدة…"
        val result = withContext(Dispatchers.IO) { runCatching { repo.sync.sync() } }
        val changes = result.getOrDefault(0)
        if (changes > 0) contentVersion++
        notice = when {
            changes > 0 -> "🎉 وصلت تمارين جديدة!"
            !manual -> null
            result.isFailure -> "📡 لا يوجد اتصال بالإنترنت"
            else -> "✅ لديك كل التمارين"
        }
        if (notice != null) {
            delay(3000)
            notice = null
        }
    }

    BackHandler(enabled = trimester != null || menuPage != null) {
        when {
            menuPage != null -> { menuPage = null; childName = prefs.childName }
            exercise != null -> exercise = null
            subject != null -> subject = null
            else -> trimester = null
        }
    }

    val t = trimester
    val s = subject
    val e = exercise
    Box(Modifier.fillMaxSize()) {
    Crossfade(targetState = showSplash, label = "splash") { splash ->
    if (splash) SplashScreen(onDone = { showSplash = false }) else
    when {
        menuPage != null -> MenuPageScreen(
            page = menuPage!!,
            prefs = prefs,
            onBack = { menuPage = null; childName = prefs.childName },
            onCheckUpdates = { manualSync++ },
        )
        t == null -> TrimesterScreen(childName = childName, onTrimester = { trimester = it }, onMenu = { menuPage = it })
        s == null -> HomeScreen(trimester = t, childName = childName, onBack = { trimester = null }, onSubject = { subject = it })
        e == null -> ExerciseListScreen(
            subject = s,
            exercises = remember(t, s, contentVersion) { repo.list(s, t) },
            onBack = { subject = null },
            onOpen = { exercise = it },
        )
        else -> ExerciseScreen(subject = s, exercise = e, onBack = { exercise = null })
    }
    }
    notice?.let {
        Snackbar(Modifier.align(Alignment.BottomCenter).padding(16.dp)) { Text(it, fontSize = 18.sp) }
    }
    }
}
