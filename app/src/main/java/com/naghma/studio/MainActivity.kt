package com.naghma.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090B18)
private val Panel = Color(0xFF171A30)
private val Purple = Color(0xFF9B72FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NaghmaScreen() }
    }
}

@Composable
fun NaghmaScreen() {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Purple
    )) {
        Column(
            modifier = Modifier.fillMaxSize().background(Night)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("نغمة", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Text("NAGHMA STUDIO", color = Purple, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            FeatureCard("🎙️  استوديو التسجيل", "تجهيز واجهة التسجيل الصوتي")
            FeatureCard("🎼  Auto-Tune", "تصحيح مباشر ولاحق — قيد التطوير")
            FeatureCard("🎤  الكورال والتناغمات", "طبقات عربية وشرقية وتحكم مستقل")
            FeatureCard("🎧  فصل الغناء والموسيقى", "ميزة فصل المسارات بالذكاء الاصطناعي — قيد التطوير")
            FeatureCard("🎚️  المسارات والمؤثرات", "إدارة المسارات والمؤثرات — قيد التطوير")
            Text(
                "هذه نسخة تأسيسية للواجهة فقط. معالجة الصوت والتسجيل الفعلي لم تتم إضافتهما بعد.",
                color = Color.LightGray, fontSize = 12.sp,
                modifier = Modifier.padding(top = 18.dp)
            )
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Color.LightGray, fontSize = 13.sp)
        }
    }
}
