package com.pocketlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                PocketLabApp()
            }
        }
    }
}

private enum class Tool(val title: String, val subtitle: String) {
    HOME("الرئيسية", "أدواتك اليومية في مكان واحد"),
    CONVERTER("تحويل الوحدات", "حوّل بين الوحدات بسرعة"),
    ELECTRICITY("الكهرباء", "احسب القيم الكهربائية الأساسية"),
    STORAGE("التخزين", "حوّل أحجام البيانات")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PocketLabApp() {
    var currentTool by remember { mutableStateOf(Tool.HOME) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("PocketLab", fontWeight = FontWeight.Bold)
                        Text(
                            currentTool.subtitle,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentTool == Tool.HOME) {
                    HomeScreen(onOpen = { currentTool = it })
                } else {
                    Button(onClick = { currentTool = Tool.HOME }) {
                        Text("← الرئيسية")
                    }
                    when (currentTool) {
                        Tool.CONVERTER -> ConverterScreen()
                        Tool.ELECTRICITY -> ElectricityScreen()
                        Tool.STORAGE -> StorageScreen()
                        Tool.HOME -> Unit
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "يعمل PocketLab دون اتصال بالإنترنت",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(onOpen: (Tool) -> Unit) {
    Text(
        "مرحباً بك في مختبر الجيب",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
    )
    Text(
        "مجموعة أدوات خفيفة وسريعة، مصممة لتعمل محلياً على هاتفك.",
        style = MaterialTheme.typography.bodyMedium
    )
    Tool.entries.filter { it != Tool.HOME }.forEach { tool ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            onClick = { onOpen(tool) }
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(tool.title, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(tool.subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ConverterScreen() {
    var category by remember { mutableStateOf("الطول") }
    var input by remember { mutableStateOf("1") }
    var result by remember { mutableStateOf("—") }

    Text("محول الوحدات", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("الطول", "الوزن", "السرعة", "الحرارة").forEach { item ->
            FilterChip(
                selected = category == item,
                onClick = { category = item; result = "—" },
                label = { Text(item) }
            )
        }
    }
    OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("القيمة") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Text(conversionDescription(category), style = MaterialTheme.typography.bodySmall)
    Button(onClick = {
        val value = input.toDoubleOrNull()
        result = if (value == null) "أدخل رقماً صحيحاً" else formatNumber(convert(value, category))
    }) {
        Text("تحويل")
    }
    ResultCard("النتيجة", result)
}

private fun conversionDescription(category: String): String = when (category) {
    "الطول" -> "متر ← كيلومتر"
    "الوزن" -> "كيلوغرام ← غرام"
    "السرعة" -> "كم/ساعة ← متر/ثانية"
    else -> "درجة مئوية ← فهرنهايت"
}

private fun convert(value: Double, category: String): Double = when (category) {
    "الطول" -> value / 1000.0
    "الوزن" -> value * 1000.0
    "السرعة" -> value / 3.6
    else -> (value * 9.0 / 5.0) + 32.0
}

@Composable
private fun ElectricityScreen() {
    var voltage by remember { mutableStateOf("12") }
    var current by remember { mutableStateOf("2") }
    var result by remember { mutableStateOf("أدخل القيم ثم اضغط احسب") }

    Text("حاسبة الكهرباء", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
    NumberField("الجهد (V)", voltage) { voltage = it }
    NumberField("التيار (A)", current) { current = it }
    Button(onClick = {
        val v = voltage.toDoubleOrNull()
        val i = current.toDoubleOrNull()
        result = when {
            v == null || i == null -> "تحقق من القيم المدخلة"
            i == 0.0 -> "التيار لا يمكن أن يكون صفراً عند حساب المقاومة"
            else -> "المقاومة: ${formatNumber(v / i)} Ω\nالاستطاعة: ${formatNumber(v * i)} W"
        }
    }) {
        Text("احسب")
    }
    ResultCard("النتائج", result)
}

@Composable
private fun StorageScreen() {
    var megabytes by remember { mutableStateOf("1024") }
    var result by remember { mutableStateOf("—") }
    Text("محول التخزين", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
    NumberField("الحجم بالميغابايت (MB)", megabytes) { megabytes = it }
    Button(onClick = {
        val value = megabytes.toDoubleOrNull()
        result = if (value == null || value < 0) {
            "أدخل قيمة صحيحة"
        } else {
            "${formatNumber(value / 1000.0)} GB (عشري)\n${formatNumber(value / 1024.0)} GiB (ثنائي)"
        }
    }) {
        Text("تحويل")
    }
    ResultCard("النتيجة", result)
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun ResultCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun formatNumber(value: Double): String =
    String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
