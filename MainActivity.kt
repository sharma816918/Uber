package com.example.uber

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

// ---------- DATA
data class Ride(val type: String, val price: Int, val pickup:String, val drop:String)
data class RideHistory(val type: String, val price: Int, val pickup:String, val drop:String)

// ---------- COLORS (WHITE + RED + GREEN)
val BG = Color.White
val RED = Color.Red
val GREEN = Color(0xFF00C853)

// ---------- MAIN
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { UberApp(this) }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun UberApp(context: Context) {

    var screen by remember { mutableStateOf("splash") }
    var selectedRide by remember { mutableStateOf<Ride?>(null) }
    val history = remember { mutableStateListOf<RideHistory>() }

    AnimatedContent(targetState = screen, label = "") {
        when (it) {
            "splash" -> SplashScreen { screen = "login" }
            "login" -> Login(context,{screen="home"},{screen="register"})
            "register" -> Register(context){screen="login"}
            "home" -> MainHome {
                selectedRide = it
                screen="confirm"
            }
            "confirm" -> ConfirmScreen(selectedRide!!){screen="payment"}
            "payment" -> PaymentScreen(selectedRide!!){
                history.add(it)
                screen="history"
            }
            "history" -> HistoryScreen(history){screen="home"}
        }
    }
}

// ---------- TEXT FIELD COLORS
@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedBorderColor = RED
)

// ---------- SPLASH SCREEN
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        onTimeout()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "UBERCLONE",
            color = Color.White,
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.sp
        )
    }
}

// ---------- LOGIN
@Composable
fun Login(context: Context, onLogin: () -> Unit, onRegister: () -> Unit) {

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(BG)
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Text("UBERCLONE", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
        
        Spacer(Modifier.weight(0.2f))
        
        Text("Enter your details", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            email, { email = it },
            label = { Text("Email or Phone") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            pass, { pass = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Next", color = Color.White, fontSize = 18.sp)
        }

        Spacer(Modifier.height(16.dp))

        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Create an account", color = Color.Gray)
        }
        
        Spacer(Modifier.weight(0.3f))
    }
}

// ---------- REGISTER
@Composable
fun Register(context: Context, onDone: () -> Unit) {

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(BG).padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Register", color = RED)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(email,{email=it},label={Text("Email")},colors=fieldColors())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(pass,{pass=it},label={Text("Password")},colors=fieldColors())

        Spacer(Modifier.height(20.dp))

        Button(onClick = onDone, colors = ButtonDefaults.buttonColors(containerColor = RED)) {
            Text("Register", color = Color.White)
        }
    }
}

// ---------- MAIN HOME
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHome(onRideSelected: (Ride) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UBERCLONE", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            HomeScreen(onRideSelected)
        }
    }
}

// ---------- HOME
@Composable
fun HomeScreen(onRideSelected: (Ride) -> Unit) {

    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }
    var distanceInput by remember { mutableStateOf("") }

    val distance = distanceInput.toIntOrNull() ?: 0

    val rides = if (distance > 0 && pickup.isNotEmpty() && drop.isNotEmpty()) {
        listOf(
            Ride("UBERCLONE Go", distance * 10, pickup, drop),
            Ride("UBERCLONE Premier", distance * 15, pickup, drop),
            Ride("UBERCLONE XL", distance * 22, pickup, drop)
        )
    } else emptyList()

    Column(Modifier.fillMaxSize().background(BG)) {
        
        // Map Placeholder
        Box(Modifier.fillMaxWidth().height(200.dp).background(Color(0xFFEEEEEE)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(50.dp), tint = Color.Gray)
            Text("Map View Placeholder", color = Color.Gray)
        }

        Column(Modifier.padding(16.dp)) {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Request a ride", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(16.dp))
                    
                    InputRow(Icons.Default.RadioButtonChecked, pickup, "Enter pickup location") { pickup = it }
                    HorizontalDivider(Modifier.padding(start = 32.dp, top = 8.dp, bottom = 8.dp))
                    InputRow(Icons.Default.LocationOn, drop, "Where to?") { drop = it }
                    Spacer(Modifier.height(8.dp))
                    InputRow(Icons.Default.Straighten, distanceInput, "Distance (KM)") { distanceInput = it }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (rides.isNotEmpty()) {
                Text("Available Rides", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Spacer(Modifier.height(12.dp))
            }

            LazyColumn {
                items(rides) { ride ->
                    RideItem(ride) { onRideSelected(ride) }
                }
            }
        }
    }
}

@Composable
fun RideItem(ride: Ride, onClick: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color.Black)
            
            Spacer(Modifier.width(16.dp))
            
            Column(Modifier.weight(1f)) {
                Text(ride.type, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("3 min away", color = Color.Gray, fontSize = 12.sp)
            }
            
            Text("₹${ride.price}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun InputRow(icon: ImageVector, value: String, label: String, onValueChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = if(label.contains("pickup")) Color.Blue else Color.Black, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(label, fontSize = 15.sp) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent
            ),
            singleLine = true
        )
    }
}

// ---------- CONFIRM
@Composable
fun ConfirmScreen(r: Ride, onConfirm: () -> Unit) {
    Column(Modifier.fillMaxSize().background(BG), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.DirectionsCar, null, Modifier.size(80.dp), tint = Color.Black)
        Spacer(Modifier.height(20.dp))
        Text("Confirm your ${r.type}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("${r.pickup} → ${r.drop}", color = Color.Gray)
        Spacer(Modifier.height(10.dp))
        Text("Total Fare: ₹${r.price}", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        Spacer(Modifier.height(30.dp))
        Button(
            onClick = onConfirm, 
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Confirm UBERCLONE", fontSize = 18.sp)
        }
    }
}

// ---------- PAYMENT (FIXED)
@Composable
fun PaymentScreen(r: Ride, onDone: (RideHistory) -> Unit) {

    var paid by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {

        if (!paid) {
            Text("Pay ₹${r.price}")
            Button(onClick = { paid = true },
                colors = ButtonDefaults.buttonColors(containerColor = RED)) {
                Text("Pay Now")
            }
        } else {
            Text("✔", color = GREEN)
            Text("Payment Successful", color = GREEN)

            Button(onClick = {
                onDone(RideHistory(r.type, r.price, r.pickup, r.drop))
            }) {
                Text("Go to History")
            }
        }
    }
}

// ---------- HISTORY (FIXED)
@Composable
fun HistoryScreen(list: List<RideHistory>, onBack: () -> Unit) {

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        Text("Ride History", fontWeight = FontWeight.Bold)

        LazyColumn {
            items(list) {
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(it.type, fontWeight = FontWeight.Bold)
                        Text("${it.pickup} → ${it.drop}")
                        Text("₹${it.price}", color = GREEN)
                    }
                }
            }
        }

        Button(onClick = onBack) {
            Text("Back")
        }
    }
}