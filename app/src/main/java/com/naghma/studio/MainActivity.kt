package com.naghma.studio

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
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
    var status by remember { mutableStateOf("جاهز للتسجيل") }
    var savedFile by remember { mutableStateOf("") }

    fun startRecording() {
        try {
            val folder = File(
                context.getExternalFilesDir(Environment.DIRECTORY_MUSIC),
                "NaghmaRecordings"
            )
            folder.mkdirs()

            val file = File(folder, "Naghma_${System.currentTimeMillis()}.m4a")

            val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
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
            status = "جاري تسجيل الصوت..."
            savedFile = ""
        } catch (e: Exception) {
            recorder?.release()
            recorder = null
            isRecording = false
            status = "تعذّر بدء التسجيل: ${e.message}"
        }
    }

    fun stopRecording() {
        try {
            recorder?.stop()
            status = "تم حفظ التسجيل بنجاح"
            savedFile = "تم الحفظ داخل مجلد تسجيلات نغمة"
        } catch (e: Exception) {
            status = "حدث خطأ أثناء حفظ التسجيل"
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
            status = "يجب السماح باستخدام الميكروفون"
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            seconds++
        }
    }

    val timeText = "%02d:%02d".format(seconds / 60, seconds % 60)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("NAGHMA STUDIO", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text("استديو نغمة", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                timeText,
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(status, style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    if (isRecording) {
                        stopRecording()
                    } else {
                        if (context.checkSelfPermission(
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            startRecording()
                        } else {
                            permissionLauncher.launch(
                                Manifest.permission.RECORD_AUDIO
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isRecording) "إيقاف التسجيل وحفظه"
                    else "بدء تسجيل صوت جديد"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(savedFile)
        }
    }
}
