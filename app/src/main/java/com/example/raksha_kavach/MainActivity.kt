package com.example.rakshakavach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.Context


// ================= COLORS =================

val IndustrialYellow = Color(0xFFFFD600)
val DeepBlack = Color(0xFF121212)
val DangerRed = Color(0xFFD32F2F)
val SafeGreen = Color(0xFF388E3C)

// ================= DATA MODEL =================

data class SafetyTask(

    val englishName: String,
    val kannadaName: String,
    val hindiName: String,

    val englishPpe: List<String>,
    val kannadaPpe: List<String>,
    val hindiPpe: List<String>,

    val riskValues: Map<String, Int>
)

data class NearMissReport(

    val taskName: String,

    val dangerLevel: Int,

    val missingEquipment: String
)
val nearMissReports = mutableStateListOf<NearMissReport>()

// ================= MAIN ACTIVITY =================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.SEND_SMS),
                1
            )
        }
        setContent {
            RakshaKavachApp()
        }
    }
}

// ================= LANGUAGE TEXT FUNCTION =================

fun getText(
    language: String,
    english: String,
    kannada: String,
    hindi: String
): String {

    return when (language) {

        "Kannada" -> kannada

        "Hindi" -> hindi

        else -> english
    }
}

// ================= MAIN APP =================

@Composable
fun RakshaKavachApp() {

    var selectedLanguage by remember {
        mutableStateOf("")
    }

    var languageSelected by remember {
        mutableStateOf(false)
    }

    var isLoggedIn by remember {
        mutableStateOf(false)
    }

    var workerName by remember {
        mutableStateOf("")
    }

    var supervisorNumber by remember {
        mutableStateOf("")
    }

    var selectedTask by remember {
        mutableStateOf<SafetyTask?>(null)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBlack
    ) {

        when {

            !languageSelected -> {

                LanguageSelectionScreen(

                    onLanguageSelected = {

                        selectedLanguage = it
                        languageSelected = true
                    }
                )
            }

            !isLoggedIn -> {

                LoginScreen(

                    language = selectedLanguage,

                    onLogin = { name, supervisor ->

                        workerName = name

                        supervisorNumber = supervisor

                        isLoggedIn = true
                    }
                )
            }

            selectedTask == null -> {

                TaskSelectionScreen(

                    language = selectedLanguage,

                    workerName = workerName,

                    onTaskSelected = {
                        selectedTask = it
                    }
                )
            }

            else -> {

                SafetyChecklistScreen(

                    language = selectedLanguage,

                    task = selectedTask!!,

                    supervisorNumber = supervisorNumber,

                    onBack = {
                        selectedTask = null
                    }
                )
            }
        }
    }
}

// ================= LANGUAGE SCREEN =================

@Composable
fun LanguageSelectionScreen(
    onLanguageSelected: (String) -> Unit
) {

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        verticalArrangement = Arrangement.Center,

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "🛡 RAKSHA KAVACH",

            color = IndustrialYellow,

            fontSize = 34.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Select Language",

            color = Color.White,

            fontSize = 24.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(

            onClick = {
                onLanguageSelected("English")
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = IndustrialYellow
            )
        ) {

            Text(
                "English",
                color = DeepBlack,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(

            onClick = {
                onLanguageSelected("Kannada")
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = IndustrialYellow
            )
        ) {

            Text(
                "ಕನ್ನಡ",
                color = DeepBlack,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(

            onClick = {
                onLanguageSelected("Hindi")
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = IndustrialYellow
            )
        ) {

            Text(
                "हिंदी",
                color = DeepBlack,
                fontSize = 20.sp
            )
        }
    }
}

// ================= LOGIN SCREEN =================

@Composable
fun LoginScreen(
    language: String,
    onLogin: (String, String) -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var workerName by remember {
        mutableStateOf("")
    }

    var workerNumber by remember {
        mutableStateOf("")
    }

    var supervisorName by remember {
        mutableStateOf("")
    }

    var supervisorNumber by remember {
        mutableStateOf("")
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        verticalArrangement = Arrangement.Center,

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "🛡 RAKSHA KAVACH",

            color = IndustrialYellow,

            fontSize = 30.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = getText(
                language,
                "Login Page",
                "ಲಾಗಿನ್ ಪುಟ",
                "लॉगिन पेज"
            ),
            color = Color.White,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(

            value = workerName,

            onValueChange = {
                workerName = it
            },

            label = {
                Text(
                    getText(
                        language,
                        "Worker Name",
                        "ಕಾರ್ಮಿಕರ ಹೆಸರು",
                        "कर्मचारी का नाम"
                    )
                )
            },

            colors = OutlinedTextFieldDefaults.colors(

                focusedTextColor = Color.White,

                unfocusedTextColor = Color.White,

                focusedBorderColor = IndustrialYellow,

                unfocusedBorderColor = Color.Gray,

                cursorColor = IndustrialYellow
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(

            value = workerNumber,

            onValueChange = {
                workerNumber = it
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),

            label = {
                Text(
                    getText(
                        language,
                        "Worker Number",
                        "ಕಾರ್ಮಿಕರ ಸಂಖ್ಯೆ",
                        "कर्मचारी नंबर"
                    )
                )
            },

            colors = OutlinedTextFieldDefaults.colors(

                focusedTextColor = Color.White,

                unfocusedTextColor = Color.White,

                focusedBorderColor = IndustrialYellow,

                unfocusedBorderColor = Color.Gray,

                cursorColor = IndustrialYellow
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(

            value = supervisorName,

            onValueChange = {
                supervisorName = it
            },

            label = {
                Text(
                    getText(
                        language,
                        "Supervisor Name",
                        "ಮೇಲ್ವಿಚಾರಕರ ಹೆಸರು",
                        "सुपरवाइजर का नाम"
                    )
                )
            },

            colors = OutlinedTextFieldDefaults.colors(

                focusedTextColor = Color.White,

                unfocusedTextColor = Color.White,

                focusedBorderColor = IndustrialYellow,

                unfocusedBorderColor = Color.Gray,

                cursorColor = IndustrialYellow
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(

            value = supervisorNumber,

            onValueChange = {
                supervisorNumber = it
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),

            label = {
                Text(
                    getText(
                        language,
                        "Supervisor Number",
                        "ಮೇಲ್ವಿಚಾರಕರ ಸಂಖ್ಯೆ",
                        "सुपरवाइजर नंबर"
                    )
                )
            },

            colors = OutlinedTextFieldDefaults.colors(

                focusedTextColor = Color.White,

                unfocusedTextColor = Color.White,

                focusedBorderColor = IndustrialYellow,

                unfocusedBorderColor = Color.Gray,

                cursorColor = IndustrialYellow
            )
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(

            onClick = {

                val db = AppDatabase.getDatabase(context)

                scope.launch {

                    db.workerDao().insertWorker(

                        Worker(
                            workerName = workerName,
                            workerNumber = workerNumber,
                            supervisorName = supervisorName,
                            supervisorNumber = supervisorNumber
                        )
                    )
                }

                onLogin(workerName, supervisorNumber)
            },

            colors = ButtonDefaults.buttonColors(
                containerColor = IndustrialYellow
            )
        ) {

            Text(
                "Continue",
                color = DeepBlack
            )
        }
    }
}

// ================= TASK SCREEN =================

@Composable
fun TaskSelectionScreen(
    language: String,
    workerName: String,
    onTaskSelected: (SafetyTask) -> Unit
) {

    val tasks = listOf(

        // ================= WELDING =================

        SafetyTask(
            "Welding",
            "ವೆಲ್ಡಿಂಗ್ ಕೆಲಸ",
            "वेल्डिंग कार्य",

            listOf(
                "Helmet",
                "Gloves",
                "Goggles",
                "Safety Shoes",
                "Face Shield"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ಗ್ಲೌಸ್",
                "ಗಾಗಲ್ಸ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು",
                "ಫೇಸ್ ಶೀಲ್ಡ್"
            ),

            listOf(
                "हेलमेट",
                "दस्ताने",
                "गॉगल्स",
                "सुरक्षा जूते",
                "फेस शील्ड"
            ),

            mapOf(
                "Helmet" to 25,
                "Gloves" to 20,
                "Goggles" to 25,
                "Safety Shoes" to 15,
                "Face Shield" to 15
            )
        ),

        // ================= ELECTRICAL WORK =================

        SafetyTask(
            "Electrical Work",
            "ವಿದ್ಯುತ್ ಕೆಲಸ",
            "बिजली कार्य",

            listOf(
                "Rubber Gloves",
                "Helmet",
                "Insulated Boots",
                "Safety Glasses"
            ),

            listOf(
                "ರಬ್ಬರ್ ಗ್ಲೌಸ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಇನ್ಸುಲೇಟೆಡ್ ಬೂಟ್ಸ್",
                "ಸುರಕ್ಷತಾ ಗ್ಲಾಸ್"
            ),

            listOf(
                "रबर दस्ताने",
                "हेलमेट",
                "इंसुलेटेड बूट्स",
                "सुरक्षा चश्मा"
            ),

            mapOf(
                "Rubber Gloves" to 40,
                "Helmet" to 25,
                "Insulated Boots" to 20,
                "Safety Glasses" to 15
            )
        ),

        // ================= HEIGHT WORK =================

        SafetyTask(
            "Height Work",
            "ಎತ್ತರದ ಕೆಲಸ",
            "ऊंचाई कार्य",

            listOf(
                "Safety Harness",
                "Helmet",
                "Non-slip Boots",
                "Gloves"
            ),

            listOf(
                "ಸುರಕ್ಷತಾ ಹಾರ್ನೆಸ್",
                "ಹೆಲ್ಮೆಟ್",
                "ನಾನ್-ಸ್ಲಿಪ್ ಬೂಟ್ಸ್",
                "ಗ್ಲೌಸ್"
            ),

            listOf(
                "सुरक्षा हार्नेस",
                "हेलमेट",
                "नॉन-स्लिप बूट्स",
                "दस्ताने"
            ),

            mapOf(
                "Safety Harness" to 50,
                "Helmet" to 25,
                "Non-slip Boots" to 15,
                "Gloves" to 10
            )
        ),

        // ================= EXCAVATION =================

        SafetyTask(
            "Excavation",
            "ತೋಡುವ ಕೆಲಸ",
            "खुदाई कार्य",

            listOf(
                "Hard Hat",
                "High Visibility Vest",
                "Steel Toe Boots",
                "Gloves"
            ),

            listOf(
                "ಹಾರ್ಡ್ ಹ್ಯಾಟ್",
                "ಹೈ ವಿಸಿಬಿಲಿಟಿ ವೆಸ್ಟ್",
                "ಸ್ಟೀಲ್ ಟೋ ಬೂಟ್ಸ್",
                "ಗ್ಲೌಸ್"
            ),

            listOf(
                "हार्ड हैट",
                "हाई विजिबिलिटी जैकेट",
                "स्टील टो बूट्स",
                "दस्ताने"
            ),

            mapOf(
                "Hard Hat" to 35,
                "High Visibility Vest" to 20,
                "Steel Toe Boots" to 25,
                "Gloves" to 20
            )
        ),

        // ================= CONCRETE WORK =================

        SafetyTask(
            "Concrete Work",
            "ಕಾಂಕ್ರೀಟ್ ಕೆಲಸ",
            "कंक्रीट कार्य",

            listOf(
                "Rubber Boots",
                "Gloves",
                "Helmet",
                "Safety Glasses"
            ),

            listOf(
                "ರಬ್ಬರ್ ಬೂಟ್ಸ್",
                "ಗ್ಲೌಸ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಸುರಕ್ಷತಾ ಗ್ಲಾಸ್"
            ),

            listOf(
                "रबर बूट्स",
                "दस्ताने",
                "हेलमेट",
                "सुरक्षा चश्मा"
            ),

            mapOf(
                "Rubber Boots" to 30,
                "Gloves" to 20,
                "Helmet" to 25,
                "Safety Glasses" to 25
            )
        ),

        // ================= ROOFING =================

        SafetyTask(
            "Roofing",
            "ಮೇಲ್ಛಾವಣಿ ಕೆಲಸ",
            "छत कार्य",

            listOf(
                "Safety Harness",
                "Helmet",
                "Soft Sole Shoes",
                "Gloves"
            ),

            listOf(
                "ಸುರಕ್ಷತಾ ಹಾರ್ನೆಸ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಸಾಫ್ಟ್ ಶೂಗಳು",
                "ಗ್ಲೌಸ್"
            ),

            listOf(
                "सुरक्षा हार्नेस",
                "हेलमेट",
                "सॉफ्ट शूज",
                "दस्ताने"
            ),

            mapOf(
                "Safety Harness" to 50,
                "Helmet" to 25,
                "Soft Sole Shoes" to 15,
                "Gloves" to 10
            )
        ),

        // ================= PAINTING =================

        SafetyTask(
            "Painting Work",
            "ಬಣ್ಣ ಹಚ್ಚುವ ಕೆಲಸ",
            "पेंटिंग कार्य",

            listOf(
                "Mask",
                "Gloves",
                "Safety Glasses",
                "Protective Clothing"
            ),

            listOf(
                "ಮಾಸ್ಕ್",
                "ಗ್ಲೌಸ್",
                "ಸುರಕ್ಷತಾ ಗ್ಲಾಸ್",
                "ರಕ್ಷಣಾತ್ಮಕ ಉಡುಪು"
            ),

            listOf(
                "मास्क",
                "दस्ताने",
                "सुरक्षा चश्मा",
                "सुरक्षात्मक कपड़े"
            ),

            mapOf(
                "Mask" to 35,
                "Gloves" to 20,
                "Safety Glasses" to 20,
                "Protective Clothing" to 25
            )
        ),

        // ================= DEMOLITION =================

        SafetyTask(
            "Demolition",
            "ಧ್ವಂಸ ಕೆಲಸ",
            "तोड़फोड़ कार्य",

            listOf(
                "Dust Mask",
                "Helmet",
                "Heavy Gloves",
                "Steel Toe Boots"
            ),

            listOf(
                "ಧೂಳು ಮಾಸ್ಕ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಹೆವಿ ಗ್ಲೌಸ್",
                "ಸ್ಟೀಲ್ ಟೋ ಬೂಟ್ಸ್"
            ),

            listOf(
                "डस्ट मास्क",
                "हेलमेट",
                "भारी दस्ताने",
                "स्टील टो बूट्स"
            ),

            mapOf(
                "Dust Mask" to 25,
                "Helmet" to 35,
                "Heavy Gloves" to 20,
                "Steel Toe Boots" to 20
            )
        ),

        // ================= CHEMICAL HANDLING =================

        SafetyTask(
            "Chemical Handling",
            "ರಾಸಾಯನಿಕ ಕೆಲಸ",
            "रासायनिक कार्य",

            listOf(
                "Face Shield",
                "Chemical Apron",
                "Nitrile Gloves",
                "Respirator"
            ),

            listOf(
                "ಫೇಸ್ ಶೀಲ್ಡ್",
                "ಕೆಮಿಕಲ್ ಅಪ್ರಾನ್",
                "ನೈಟ್ರೈಲ್ ಗ್ಲೌಸ್",
                "ರೆಸ್ಪಿರೇಟರ್"
            ),

            listOf(
                "फेस शील्ड",
                "केमिकल एप्रन",
                "नाइट्राइल दस्ताने",
                "रेस्पिरेटर"
            ),

            mapOf(
                "Face Shield" to 25,
                "Chemical Apron" to 25,
                "Nitrile Gloves" to 25,
                "Respirator" to 25
            )
        ),

        // ================= MACHINE REPAIR =================

        SafetyTask(
            "Machine Repair",
            "ಯಂತ್ರ ದುರಸ್ತಿ",
            "मशीन मरम्मत",

            listOf(
                "Cut Resistant Gloves",
                "Helmet",
                "Safety Shoes",
                "Ear Plugs"
            ),

            listOf(
                "ಕಟ್ ರೆಸಿಸ್ಟೆಂಟ್ ಗ್ಲೌಸ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು",
                "ಇಯರ್ ಪ್ಲಗ್ಸ್"
            ),

            listOf(
                "कट रेसिस्टेंट दस्ताने",
                "हेलमेट",
                "सुरक्षा जूते",
                "ईयर प्लग्स"
            ),

            mapOf(
                "Cut Resistant Gloves" to 35,
                "Helmet" to 25,
                "Safety Shoes" to 20,
                "Ear Plugs" to 20
            )
        ),

        // ================= FIRE SAFETY =================

        SafetyTask(
            "Fire Safety",
            "ಅಗ್ನಿ ಸುರಕ್ಷತೆ",
            "अग्नि सुरक्षा",

            listOf(
                "Fire Suit",
                "Helmet",
                "Gloves",
                "Respirator"
            ),

            listOf(
                "ಫೈರ್ ಸೂಟ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಗ್ಲೌಸ್",
                "ರೆಸ್ಪಿರೇಟರ್"
            ),

            listOf(
                "फायर सूट",
                "हेलमेट",
                "दस्ताने",
                "रेस्पिरेटर"
            ),

            mapOf(
                "Fire Suit" to 40,
                "Helmet" to 20,
                "Gloves" to 20,
                "Respirator" to 20
            )
        ),
        // ================= BRICK WORK =================

        SafetyTask(
            "Brick Work",
            "ಇಟ್ಟಿಗೆ ಕೆಲಸ",
            "ईंट कार्य",

            listOf(
                "Helmet",
                "Gloves",
                "Safety Shoes",
                "Dust Mask"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ಗ್ಲೌಸ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು",
                "ಧೂಳು ಮಾಸ್ಕ್"
            ),

            listOf(
                "हेलमेट",
                "दस्ताने",
                "सुरक्षा जूते",
                "डस्ट मास्क"
            ),

            mapOf(
                "Helmet" to 30,
                "Gloves" to 20,
                "Safety Shoes" to 30,
                "Dust Mask" to 20
            )
        ),

// ================= PLUMBING =================

        SafetyTask(
            "Plumbing",
            "ಪ್ಲಂಬಿಂಗ್ ಕೆಲಸ",
            "प्लंबिंग कार्य",

            listOf(
                "Helmet",
                "Rubber Gloves",
                "Safety Boots",
                "Safety Glasses"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ರಬ್ಬರ್ ಗ್ಲೌಸ್",
                "ಸುರಕ್ಷತಾ ಬೂಟ್ಸ್",
                "ಸುರಕ್ಷತಾ ಗ್ಲಾಸ್"
            ),

            listOf(
                "हेलमेट",
                "रबर दस्ताने",
                "सुरक्षा बूट्स",
                "सुरक्षा चश्मा"
            ),

            mapOf(
                "Helmet" to 25,
                "Rubber Gloves" to 25,
                "Safety Boots" to 25,
                "Safety Glasses" to 25
            )
        ),

// ================= TILE WORK =================

        SafetyTask(
            "Tile Work",
            "ಟೈಲ್ ಕೆಲಸ",
            "टाइल कार्य",

            listOf(
                "Knee Pads",
                "Gloves",
                "Safety Shoes",
                "Mask"
            ),

            listOf(
                "ಮೂಳೆ ಪ್ಯಾಡ್",
                "ಗ್ಲೌಸ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು",
                "ಮಾಸ್ಕ್"
            ),

            listOf(
                "नी पैड",
                "दस्ताने",
                "सुरक्षा जूते",
                "मास्क"
            ),

            mapOf(
                "Knee Pads" to 25,
                "Gloves" to 20,
                "Safety Shoes" to 30,
                "Mask" to 25
            )
        ),

// ================= SCAFFOLDING =================

        SafetyTask(
            "Scaffolding",
            "ಸ್ಕಾಫೋಲ್ಡಿಂಗ್ ಕೆಲಸ",
            "स्कैफोल्डिंग कार्य",

            listOf(
                "Helmet",
                "Safety Harness",
                "Gloves",
                "Safety Boots"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ಸುರಕ್ಷತಾ ಹಾರ್ನೆಸ್",
                "ಗ್ಲೌಸ್",
                "ಸುರಕ್ಷತಾ ಬೂಟ್ಸ್"
            ),

            listOf(
                "हेलमेट",
                "सुरक्षा हार्नेस",
                "दस्ताने",
                "सुरक्षा बूट्स"
            ),

            mapOf(
                "Helmet" to 25,
                "Safety Harness" to 40,
                "Gloves" to 15,
                "Safety Boots" to 20
            )
        ),

// ================= DRILLING =================

        SafetyTask(
            "Drilling",
            "ಡ್ರಿಲ್ಲಿಂಗ್ ಕೆಲಸ",
            "ड्रिलिंग कार्य",

            listOf(
                "Helmet",
                "Ear Protection",
                "Safety Glasses",
                "Gloves"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ಕಿವಿ ರಕ್ಷಣೆ",
                "ಸುರಕ್ಷತಾ ಗ್ಲಾಸ್",
                "ಗ್ಲೌಸ್"
            ),

            listOf(
                "हेलमेट",
                "कान सुरक्षा",
                "सुरक्षा चश्मा",
                "दस्ताने"
            ),

            mapOf(
                "Helmet" to 25,
                "Ear Protection" to 25,
                "Safety Glasses" to 25,
                "Gloves" to 25
            )
        ),

// ================= FORKLIFT OPERATION =================

        SafetyTask(
            "Forklift Operation",
            "ಫೋರ್ಕ್ಲಿಫ್ಟ್ ಕಾರ್ಯಾಚರಣೆ",
            "फोर्कलिफ्ट संचालन",

            listOf(
                "Helmet",
                "Reflective Jacket",
                "Safety Shoes",
                "Seat Belt"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ರಿಫ್ಲೆಕ್ಟಿವ್ ಜಾಕೆಟ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು",
                "ಸೀಟ್ ಬೆಲ್ಟ್"
            ),

            listOf(
                "हेलमेट",
                "रिफ्लेक्टिव जैकेट",
                "सुरक्षा जूते",
                "सीट बेल्ट"
            ),

            mapOf(
                "Helmet" to 25,
                "Reflective Jacket" to 25,
                "Safety Shoes" to 25,
                "Seat Belt" to 25
            )
        ),

// ================= LOADING & UNLOADING =================

        SafetyTask(
            "Loading & Unloading",
            "ಲೋಡಿಂಗ್ ಮತ್ತು ಅನ್ಲೋಡಿಂಗ್",
            "लोडिंग और अनलोडिंग",

            listOf(
                "Helmet",
                "Back Support Belt",
                "Gloves",
                "Safety Shoes"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ಬ್ಯಾಕ್ ಸಪೋರ್ಟ್ ಬೆಲ್ಟ್",
                "ಗ್ಲೌಸ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು"
            ),

            listOf(
                "हेलमेट",
                "बैक सपोर्ट बेल्ट",
                "दस्ताने",
                "सुरक्षा जूते"
            ),

            mapOf(
                "Helmet" to 25,
                "Back Support Belt" to 30,
                "Gloves" to 20,
                "Safety Shoes" to 25
            )
        ),

// ================= CUTTING OPERATION =================

        SafetyTask(
            "Cutting Operation",
            "ಕಟ್ಟಿಂಗ್ ಕಾರ್ಯ",
            "कटिंग कार्य",

            listOf(
                "Cut Resistant Gloves",
                "Face Shield",
                "Helmet",
                "Safety Shoes"
            ),

            listOf(
                "ಕಟ್ ರೆಸಿಸ್ಟೆಂಟ್ ಗ್ಲೌಸ್",
                "ಫೇಸ್ ಶೀಲ್ಡ್",
                "ಹೆಲ್ಮೆಟ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು"
            ),

            listOf(
                "कट रेसिस्टेंट दस्ताने",
                "फेस शील्ड",
                "हेलमेट",
                "सुरक्षा जूते"
            ),

            mapOf(
                "Cut Resistant Gloves" to 35,
                "Face Shield" to 30,
                "Helmet" to 15,
                "Safety Shoes" to 20
            )
        ),

// ================= FACTORY ASSEMBLY =================

        SafetyTask(
            "Factory Assembly",
            "ಫ್ಯಾಕ್ಟರಿ ಅಸೆಂಬ್ಲಿ",
            "फैक्ट्री असेंबली",

            listOf(
                "Gloves",
                "Hair Net",
                "Safety Shoes",
                "Mask"
            ),

            listOf(
                "ಗ್ಲೌಸ್",
                "ಹೇರ್ ನೆಟ್",
                "ಸುರಕ್ಷತಾ ಶೂಗಳು",
                "ಮಾಸ್ಕ್"
            ),

            listOf(
                "दस्ताने",
                "हेयर नेट",
                "सुरक्षा जूते",
                "मास्क"
            ),

            mapOf(
                "Gloves" to 25,
                "Hair Net" to 20,
                "Safety Shoes" to 30,
                "Mask" to 25
            )
        ),

// ================= HEAVY MACHINE OPERATION =================

        SafetyTask(
            "Heavy Machine Operation",
            "ಹೆವಿ ಮೆಷಿನ್ ಕಾರ್ಯಾಚರಣೆ",
            "भारी मशीन संचालन",

            listOf(
                "Helmet",
                "Ear Protection",
                "Reflective Jacket",
                "Safety Boots"
            ),

            listOf(
                "ಹೆಲ್ಮೆಟ್",
                "ಕಿವಿ ರಕ್ಷಣೆ",
                "ರಿಫ್ಲೆಕ್ಟಿವ್ ಜಾಕೆಟ್",
                "ಸುರಕ್ಷತಾ ಬೂಟ್ಸ್"
            ),

            listOf(
                "हेलमेट",
                "कान सुरक्षा",
                "रिफ्लेक्टिव जैकेट",
                "सुरक्षा बूट्स"
            ),

            mapOf(
                "Helmet" to 25,
                "Ear Protection" to 25,
                "Reflective Jacket" to 20,
                "Safety Boots" to 30
            )
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = getText(
                language,
                "Welcome $workerName",
                "ಸ್ವಾಗತ $workerName",
                "स्वागत $workerName"
            ),

            color = Color.White,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = getText(
                language,
                "Select Your Task",
                "ನಿಮ್ಮ ಕೆಲಸ ಆಯ್ಕೆಮಾಡಿ",
                "अपना कार्य चुनें"
            ),

            color = IndustrialYellow,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {

            items(tasks) { task ->

                Button(

                    onClick = {
                        onTaskSelected(task)
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(60.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndustrialYellow
                    )
                ) {

                    Text(

                        text = when(language) {

                            "Kannada" -> task.kannadaName

                            "Hindi" -> task.hindiName

                            else -> task.englishName
                        },

                        color = DeepBlack,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ================= SAFETY CHECKLIST =================

@Composable
fun SafetyChecklistScreen(
    language: String,
    task: SafetyTask,
    supervisorNumber: String,
    onBack: () -> Unit
) {

    val checkedItems: SnapshotStateMap<String, Boolean> = remember {
        mutableStateMapOf()
    }

    var dangerLevel by remember {
        mutableStateOf(0)
    }

    var showDialog by remember {
        mutableStateOf(false)
    }

    var showReports by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    val missingItems = mutableListOf<String>()

    dangerLevel = 0

    missingItems.clear()

    task.englishPpe.forEachIndexed { index, item ->

        val checked = checkedItems[item] ?: false

        if (!checked) {

            dangerLevel += task.riskValues[item] ?: 0

            val displayItem = when(language) {

                "Kannada" -> task.kannadaPpe[index]

                "Hindi" -> task.hindiPpe[index]

                else -> item
            }

            missingItems.add(displayItem)
        }
    }

    val injuryRisk = when {

        dangerLevel >= 80 ->
            "Severe Injury Risk"

        dangerLevel >= 50 ->
            "High Injury Risk"

        dangerLevel >= 30 ->
            "Medium Injury Risk"

        else ->
            "Low Injury Risk"
    }

    val displayTaskName = when(language) {

        "Kannada" -> task.kannadaName

        "Hindi" -> task.hindiName

        else -> task.englishName
    }

    val displayPpe = when(language) {

        "Kannada" -> task.kannadaPpe

        "Hindi" -> task.hindiPpe

        else -> task.englishPpe
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = displayTaskName,

            color = IndustrialYellow,

            fontSize = 30.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        displayPpe.forEachIndexed { index, item ->

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(

                    checked = checkedItems[task.englishPpe[index]] ?: false,

                    onCheckedChange = {
                        checkedItems[task.englishPpe[index]] = it
                    }
                )

                Text(
                    text = item,
                    color = Color.White,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = getText(
                language,
                "Danger Level: $dangerLevel%",
                "ಅಪಾಯ ಮಟ್ಟ: $dangerLevel%",
                "खतरे का स्तर: $dangerLevel%"
            ),

            color =
                if (dangerLevel > 50)
                    DangerRed
                else
                    SafeGreen,

            fontSize = 24.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(

            text = "Possible Risk: $injuryRisk",

            color = DangerRed,

            fontSize = 20.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = getText(
                language,
                "Missing Equipment:",
                "ಕಾಣೆಯಾದ ಸಾಧನಗಳು:",
                "गायब उपकरण:"
            ),

            color = Color.White,
            fontSize = 18.sp
        )

        missingItems.forEach {

            Text(
                text = "• $it",
                color = DangerRed,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(

            onClick = {

                showDialog = true

                if (dangerLevel > 30) {

                    val smsMessage =

                        "Safety Alert!\n" +
                                "Task: ${task.englishName}\n" +
                                "Danger Level: $dangerLevel%\n" +
                                "Missing Equipment:\n${missingItems.joinToString("\n")}"

                    try {

                        val smsManager = SmsManager.getDefault()

                        smsManager.sendTextMessage(
                            supervisorNumber,
                            null,
                            smsMessage,
                            null,
                            null
                        )

                        Toast.makeText(
                            context,
                            "Alert Message Sent Successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {

                        Toast.makeText(
                            context,
                            "SMS Failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = IndustrialYellow
            )
        ) {

            Text(
                text = getText(
                    language,
                    "Verify Safety",
                    "ಸುರಕ್ಷತೆ ಪರಿಶೀಲಿಸಿ",
                    "सुरक्षा सत्यापित करें"
                ),

                color = DeepBlack
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(

            onClick = {

                nearMissReports.add(

                    NearMissReport(

                        taskName = task.englishName,

                        dangerLevel = dangerLevel,

                        missingEquipment =
                            missingItems.joinToString(", ")
                    )
                )


                Toast.makeText(
                    context,
                    "Near Miss Report Saved",
                    Toast.LENGTH_SHORT
                ).show()
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = DangerRed
            )
        ) {

            Text(

                text = getText(
                    language,
                    "Report Near Miss",
                    "ನಿಯರ್ ಮಿಸ್ ವರದಿ ಮಾಡಿ",
                    "नियर मिस रिपोर्ट करें"
                ),

                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Button(

            onClick = {
                showReports = true
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0)
            )
        ) {

            Text(

                text = "View Near Miss Reports",

                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Button(

            onClick = {
                onBack()
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7E57C2)
            )
        )
        {

            Text(
                getText(
                    language,
                    "Back",
                    "ಹಿಂದೆ",
                    "वापस"
                )
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(

            text = "Near Miss Reports",

            color = IndustrialYellow,

            fontSize = 22.sp,

            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(

            modifier = Modifier.height(200.dp)
        ) {

            items(nearMissReports) { report ->

                Card(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = Color.DarkGray
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(10.dp)
                    ) {

                        Text(
                            text = "Task: ${report.taskName}",
                            color = Color.White
                        )

                        Text(
                            text = "Danger Level: ${report.dangerLevel}%",
                            color = DangerRed
                        )

                        Text(
                            text = "Missing Equipment: ${report.missingEquipment}",
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (showDialog) {

            AlertDialog(

                onDismissRequest = {
                    showDialog = false
                },

                confirmButton = {

                    Button(

                        onClick = {
                            showDialog = false
                        }
                    ) {

                        Text("OK")
                    }
                },

                title = {

                    Text(

                        text =
                            if (dangerLevel > 0)

                                getText(
                                    language,
                                    "⚠ Safety Warning",
                                    "⚠ ಸುರಕ್ಷತಾ ಎಚ್ಚರಿಕೆ",
                                    "⚠ सुरक्षा चेतावनी"
                                )

                            else

                                getText(
                                    language,
                                    "✅ Safety Verified",
                                    "✅ ಸುರಕ್ಷತೆ ಪರಿಶೀಲಿಸಲಾಗಿದೆ",
                                    "✅ सुरक्षा सत्यापित"
                                )
                    )
                },

                text = {

                    Text(

                        text =
                            if (dangerLevel > 0)

                                getText(
                                    language,

                                    "Worker is missing safety equipment.\n\nDanger Level: $dangerLevel%\n\nPossible Risk: $injuryRisk\n\nMissing Equipment:\n${missingItems.joinToString("\n")}\n\nAlert sent to Worker and Supervisor",

                                    "ಕಾರ್ಮಿಕರು ಸುರಕ್ಷತಾ ಸಾಧನಗಳನ್ನು ಧರಿಸಿಲ್ಲ.\n\nಅಪಾಯ ಮಟ್ಟ: $dangerLevel%\n\nಸಂಭಾವ್ಯ ಅಪಾಯ: $injuryRisk\n\nಕಾಣೆಯಾದ ಸಾಧನಗಳು:\n${missingItems.joinToString("\n")}\n\nಎಚ್ಚರಿಕೆ ಕಾರ್ಮಿಕ ಮತ್ತು ಮೇಲ್ವಿಚಾರಕರಿಗೆ ಕಳುಹಿಸಲಾಗಿದೆ",

                                    "कर्मचारी सुरक्षा उपकरण नहीं पहन रहा है।\n\nखतरे का स्तर: $dangerLevel%\n\nसंभावित जोखिम: $injuryRisk\n\nगायब उपकरण:\n${missingItems.joinToString("\n")}\n\nअलर्ट कर्मचारी और सुपरवाइजर को भेजा गया"
                                )

                            else

                                getText(
                                    language,
                                    "All safety equipment verified successfully.",
                                    "ಎಲ್ಲಾ ಸುರಕ್ಷತಾ ಸಾಧನಗಳನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಪರಿಶೀಲಿಸಲಾಗಿದೆ.",
                                    "सभी सुरक्षा उपकरण सफलतापूर्वक सत्यापित किए गए।"
                                )
                    )
                }
            )
        }
        if (showReports) {

            AlertDialog(

                onDismissRequest = {
                    showReports = false
                },

                confirmButton = {

                    Button(

                        onClick = {
                            showReports = false
                        }
                    ) {

                        Text("Close")
                    }
                },

                title = {

                    Text("Near Miss Reports")
                },

                text = {

                    if (nearMissReports.isEmpty()) {

                        Text(
                            "No Reports Found"
                        )

                    } else {

                        LazyColumn {

                            items(nearMissReports) { report ->

                                Column(

                                    modifier = Modifier.padding(5.dp)
                                ) {

                                    Text(
                                        "Task: ${report.taskName}"
                                    )

                                    Text(
                                        "Danger Level: ${report.dangerLevel}%"
                                    )

                                    Text(
                                        "Missing Equipment: ${report.missingEquipment}"
                                    )

                                    Spacer(
                                        modifier = Modifier.height(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}
