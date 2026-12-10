package com.naghma.studio

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File

private val Gold = Color(0xFFFFC857)
private val Purple = Color(0xFF8B5CF6)
private val Dark = Color(0xFF100D19)
private val CardDark = Color(0xFF211A30)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Gold,
                    secondary = Purple,
                    background = Dark,
                    surface = CardDark
                )
            ) {
                StudioScreen()
            }
        }
    }
}

@Composable
fun StudioScreen() {
    val context = LocalContext.current

    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("جاهز للعمل والإبداع") }
    var showAbout by remember { mutableStateOf(false) }
var audioUri by remember { mutableStateOf<Uri?>(null) }
var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
var isPlaying by remember { mutableStateOf(false) }

val audioPicker = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocument()
) { uri ->
    if (uri != null) {
        try {
            mediaPlayer?.release()
            audioUri = uri
            mediaPlayer = MediaPlayer.create(context, uri)
            isPlaying = false
            status = "تم اختيار الملف الصوتي بنجاح"
        } catch (e: Exception) {
            status = "تعذّر فتح الملف الصوتي"
        }
    }
}
    fun startRecording() {
        var newRecorder: MediaRecorder? = null
        try {
            val folder = File(
                context.getExternalFilesDir(Environment.DIRECTORY_MUSIC),
                "WassamStudio"
            )
            if (!folder.exists() && !folder.mkdirs()) {
                error("Could not create recording folder")
            }

            val file = File(folder, "Wassam_${System.currentTimeMillis()}.m4a")

            newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            newRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            newRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            newRecorder.setOutputFile(file.absolutePath)
            newRecorder.prepare()
            newRecorder.start()

            recorder = newRecorder
            seconds = 0
            isRecording = true
            status = "جاري تسجيل الصوت الآن..."
        } catch (e: Exception) {
            newRecorder?.release()
            recorder = null
            isRecording = false
            status = "تعذّر بدء التسجيل: تحقق من إذن الميكروفون"
        }
    }

    fun stopRecording() {
        try {
            recorder?.stop()
            status = "تم حفظ التسجيل بنجاح"
        } catch (e: Exception) {
            status = "لم يكتمل التسجيل، حاول مرة أخرى"
        } finally {
            recorder?.release()
            recorder = null
            isRecording = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecording()
        } else {
            status = "يرجى السماح باستخدام الميكروفون"
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            seconds++
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
            recorder = null
        }
    }

    val timeText = "%02d:%02d".format(seconds / 60, seconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            "WASSAM STUDIO",
            color = Gold,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "استديو وسام",
            color = Color.White,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "مساحتك الخاصة لصناعة الصوت والموسيقى",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(28.dp))

        if (showAbout) {
            AboutScreen(onBack = { showAbout = false })
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "استوديو التسجيل",
                        color = Gold,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "●",
                        color = if (isRecording) Color.Red else Purple,
                        fontSize = 35.sp
                    )

                    Text(
                        timeText,
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(status, color = Color.LightGray, fontSize = 14.sp)

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            if (isRecording) {
                                stopRecording()
                            } else if (
                                context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                                PackageManager.PERMISSION_GRANTED
                            ) {
                                startRecording()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) Color(0xFFB83245) else Gold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            if (isRecording) "إيقاف التسجيل وحفظه" else "بدء تسجيل صوت جديد",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "أدوات الاستديو",
                color = Gold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(Modifier.height(12.dp))

            FeatureCard(
                "🎙 التسجيل الصوتي",
                "تسجيل صوتك وحفظه داخل التطبيق",
                "متاح"
            )

            FeatureCard(
                "🎵 استيراد الملفات الصوتية",
                "إضافة ملفاتك للعمل عليها",
                "قريباً"
            )
Button(
    onClick = {
        audioPicker.launch(arrayOf("audio/*"))
    },
    modifier = Modifier.fillMaxWidth(),
    colors = ButtonDefaults.buttonColors(
        containerColor = Gold,
        contentColor = Color.Black
    )
) {
    Text("اختيار ملف صوتي من الهاتف")
}

if (audioUri != null) {
    Text(
        "تم اختيار ملف صوتي",
        color = Gold,
        modifier = Modifier.padding(8.dp)
    )

    Button(
        onClick = {
            mediaPlayer?.let { player ->
                if (isPlaying) {
                    player.pause()
                    isPlaying = false
                } else {
                    player.start()
                    isPlaying = true
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (isPlaying) "إيقاف مؤقت" else "تشغيل الملف الصوتي")
    }
}
            FeatureCard(
                "🎚 المؤثرات والمكس والماستر",
                "تحسين الصوت والتحكم بجودته",
                "قريباً"
            )

            FeatureCard(
                "🎼 الكورال والتناغم و Auto-Tune",
                "أدوات متقدمة للأداء الغنائي",
                "قريباً"
            )

            Spacer(Modifier.height(20.dp))

            OutlinedButton(
                onClick = { showAbout = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold)
            ) {
                Text("حول التطبيق وحقوق الملكية")
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Wassam Studio © 2026",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(25.dp))
    }
}@Composable
fun FeatureCard(
    title: String,
    description: String,
    state: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(description, color = Color.LightGray, fontSize = 12.sp)
            }

            Text(
                state,
                color = if (state == "متاح") Gold else Purple,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "حول التطبيق",
                color = Gold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "استديو وسام",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Wassam Studio", color = Purple, fontSize = 18.sp)

            Spacer(Modifier.height(20.dp))

            Text(
                "تطبيق لتسجيل وإنتاج الصوت والموسيقى.",
                color = Color.LightGray
            )

            Spacer(Modifier.height(22.dp))

            Text("المنشئ والمالك", color = Gold)
            Text(
                "وسام السلوم",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(15.dp))

            Text("للتواصل", color = Gold)
            Text("0997790728", color = Color.White, fontSize = 18.sp)

            Spacer(Modifier.height(22.dp))

            Text(
                "جميع الحقوق محفوظة © وسام السلوم",
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(25.dp))

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Color.Black
                )
            ) {
                Text("العودة إلى الرئيسية")
            }
        }
    }
}
