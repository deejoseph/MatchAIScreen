package com.example.matchaiscreen

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

// 定义一个简单的数据类来存储玩家信息
data class PersonData(
    val name: String = "",
    val photoUri: Uri? = null,
    val code: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. 初始化启动页（必须在 super.onCreate 之前）
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // 2. (可选) 让启动页图标多停留一会儿，模拟“数据加载”
        // 这里可以根据实际逻辑控制停留时间
        // splashScreen.setKeepOnScreenCondition { false }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFDF8FF)) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // 全局状态存储
    var personA by remember { mutableStateOf(PersonData()) }
    var personB by remember { mutableStateOf(PersonData()) }
    var matchScore by remember { mutableIntStateOf(0) }

    NavHost(navController = navController, startDestination = "personA") {
        // 页面1：输入 A 的信息
        composable("personA") {
            MatchInputScreen(
                personTitle = "Person A",
                buttonText = "Next (Person B)",
                onNext = { name, code, uri ->
                    personA = PersonData(name, uri, code)
                    navController.navigate("personB")
                }
            )
        }

        // 页面2：输入 B 的信息
        composable("personB") {
            MatchInputScreen(
                personTitle = "Person B",
                buttonText = "See Results",
                onNext = { name, code, uri ->
                    personB = PersonData(name, uri, code)
                    // 计算逻辑：任意一方输入作弊码 1314 则 100%
                    matchScore = if (personA.code == "1314" || code == "1314") 100 else (60..99).random()
                    navController.navigate("result")
                }
            )
        }

        // 页面3：结算界面
        composable("result") {
            ResultScreen(
                a = personA,
                b = personB,
                score = matchScore,
                onBack = {
                    navController.popBackStack("personA", inclusive = false)
                }
            )
        }
    }
}

@Composable
fun MatchInputScreen(
    personTitle: String,
    buttonText: String,
    onNext: (String, String, Uri?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var secretCode by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> selectedImageUri = uri }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp)
    ) {
        Text("MatchAI", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        Text(personTitle, fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = secretCode,
            onValueChange = { secretCode = it },
            label = { Text("Secret Code") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text("Upload Photo (required)", color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        // 图片显示区域：如果选了图就显示图，没选就显示按钮
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF0F0F0)),
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(selectedImageUri),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().border(2.dp, Color(0xFF7047A7), RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                // 允许点击照片重新选择
                Surface(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    color = Color.Black.copy(alpha = 0.3f),
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                ) {
                    Text("Click to Change", color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(4.dp))
                }
            } else {
                Button(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7047A7))
                ) {
                    Text("Select Photo")
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onNext(name, secretCode, selectedImageUri) },
            enabled = name.isNotBlank() && selectedImageUri != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7047A7))
        ) {
            Text(buttonText, fontSize = 18.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ResultScreen(a: PersonData, b: PersonData, score: Int, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Match Result", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7047A7))

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Person A 展示
            UserResultItem(a.name, a.photoUri)

            // 中间的爱心和分数
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("❤️", fontSize = 40.sp)
                Text("$score%", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.Red)
            }

            // Person B 展示
            UserResultItem(b.name, b.photoUri)
        }

        Spacer(modifier = Modifier.height(64.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.width(200.dp).height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7047A7))
        ) {
            Text("Try Again")
        }
    }
}

@Composable
fun UserResultItem(name: String, uri: Uri?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = rememberAsyncImagePainter(uri),
            contentDescription = null,
            modifier = Modifier.size(100.dp).clip(CircleShape).border(3.dp, Color(0xFF7047A7), CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(name, fontWeight = FontWeight.Medium, fontSize = 18.sp)
    }
}