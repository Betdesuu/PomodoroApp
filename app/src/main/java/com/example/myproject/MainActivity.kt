package com.example.myproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

enum class AppScreen {
    MainPage,
    Timer,
    Task,
    Profile
}



val DarkPurple = Color(0xFF3C2C70)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MyApp() }
    }
}

@Composable
fun MyApp() {
    val navController = rememberNavController()
    var selectedItem by remember { mutableStateOf("Timer") }
    var setCounter by remember { mutableStateOf(0) }
    var totalTime = 25 * 60
    var timeLeft by remember { mutableStateOf(totalTime) }
    var isRunning by remember { mutableStateOf(false) }
    var tasks by remember { mutableStateOf(listOf<Pair<String, Boolean>>()) }
    val completedTaskCount = tasks.count { it.second }

    val onSetCounterChange: (Int) -> Unit = { setCounter = it }
    val onTimeLeftChange: (Int) -> Unit = {timeLeft = it}
    val onIsRunningChange: (Boolean) -> Unit = {isRunning = it}
    val onTaskChange: (List<Pair<String, Boolean>>) -> Unit = { newList ->
        tasks = newList
    }



    NavHost(
        navController = navController,
        startDestination = AppScreen.MainPage.name
    ) {
        composable(AppScreen.MainPage.name) {
            MainPage(navController)
        }
        composable(AppScreen.Timer.name) {
            TimerPage(
                navController = navController,
                selectedItem = selectedItem,
                setCounter = setCounter,
                timeLeft = timeLeft,
                isRunning = isRunning,
                totalTime = totalTime,
                onSetCounterChange = onSetCounterChange,
                onTimeLeftChange = onTimeLeftChange,
                onIsRunningChange = onIsRunningChange,
                onItemSelected = { selectedItem = it }
            )
        }
        composable(AppScreen.Task.name) {
            TaskPage(
                navController = navController,
                selectedItem = selectedItem,
                tasks = tasks,
                onItemSelected = { selectedItem = it },
                onTaskChange = onTaskChange
            )
        }
        composable(AppScreen.Profile.name) {
            ProfilePage(
                navController = navController,
                selectedItem = selectedItem,
                setCounter = setCounter,
                onSetCounterChange = onSetCounterChange,
                completedTaskCount = completedTaskCount,
                onItemSelected = { selectedItem = it }
            )
        }
    }
}
@Composable
fun BottomNavBar(
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedItem == "Timer",
            onClick = { onItemSelected("Timer") },
            icon = { Icon(Icons.Filled.AccessTime, contentDescription = "Timer") },
            label = { Text("Timer") }
        )
        NavigationBarItem(
            selected = selectedItem == "Task",
            onClick = {onItemSelected("Task")},
            icon = { Icon(Icons.Filled.Task, contentDescription = "Task")},
            label = {Text("Task")}
        )
        NavigationBarItem(
            selected = selectedItem == "Profile",
            onClick = { onItemSelected("Profile") },
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}

fun navigateToScreen(navController: NavController, screen: String) {
    val route = when (screen) {
        "Timer" -> AppScreen.Timer.name
        "Profile" -> AppScreen.Profile.name
        "Task" -> AppScreen.Task.name
        else -> AppScreen.MainPage.name
    }
    navController.navigate(route)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPage(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.mainpage),
            contentDescription = "Main Background",
            colorFilter = ColorFilter.tint(
                Color.Black.copy(alpha = 0.6f),
                blendMode = BlendMode.Multiply
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .fillMaxHeight(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Less scrolling,\nmore smashing goals!",
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 50.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate(AppScreen.Timer.name) },
                colors = ButtonDefaults.buttonColors(containerColor = DarkPurple),
                modifier = Modifier
                    .width(150.dp)
                    .height(60.dp)
            ) {
                Text(text = "START", fontSize = 25.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerPage(
    navController: NavController,
    selectedItem: String,
    setCounter: Int,
    onItemSelected: (String) -> Unit,
    onSetCounterChange: (Int) -> Unit,
    onTimeLeftChange: (Int) -> Unit,
    onIsRunningChange: (Boolean) -> Unit,
    timeLeft: Int,
    isRunning: Boolean,
    totalTime: Int
) {


    LaunchedEffect(isRunning, timeLeft) {
        if (isRunning && timeLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            onTimeLeftChange(timeLeft - 1)
        } else if (timeLeft == 0) {
            onIsRunningChange(false)
            onSetCounterChange(setCounter + 1)
            onTimeLeftChange(totalTime)
        }
    }


    Scaffold(
        topBar = { TopAppBar(title = { Text("Pomodoro")})},
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedItem,
                onItemSelected = { newItem ->
                    onItemSelected(newItem)
                    navigateToScreen(navController, newItem)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,

                ) {

                Text(
                    text = String.format("%02d:%02d",timeLeft/ 60,timeLeft % 60),
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier= Modifier.height(16.dp))


                Text(
                    text= "Sets: $setCounter",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))


                Row {
                    Button(
                        onClick ={onIsRunningChange(false)},
                        enabled= isRunning
                    ) {
                        Text("Stop")
                    }

                    Button(
                        onClick = {onIsRunningChange(true)},
                        enabled = !isRunning
                    ) {
                        Text("Start")
                    }

                    Button(
                        onClick = {
                            onIsRunningChange(false)
                            onTimeLeftChange(totalTime)
                        }

                    ) {
                        Text("Reset")
                    }
                }

            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskPage(
    navController: NavHostController,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    tasks: List<Pair<String, Boolean>>,
    onTaskChange : (List<Pair<String, Boolean>>) ->Unit
) {

    var newTaskText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tasks") }
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedItem,
                onItemSelected = { newItem ->
                    onItemSelected(newItem)
                    navigateToScreen(navController, newItem)
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (newTaskText.isNotBlank()) {

                        val updatedTasks = tasks.toMutableList()
                        updatedTasks.add(newTaskText to false)
                        onTaskChange(updatedTasks)

                        newTaskText = ""
                    }
                }
            ) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = newTaskText,
                onValueChange = { newTaskText = it },
                placeholder = { Text("Add new task...") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))


            tasks.forEachIndexed { index, task ->
                val text = task.first
                val isCompleted = task.second

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = text,
                        style = TextStyle(
                            fontSize = 18.sp,
                            textDecoration = if (isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                    )

                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { checked ->
                            val updatedTasks = tasks.toMutableList()
                            updatedTasks[index] = text to checked
                            onTaskChange(updatedTasks)
                        }
                    )

                }

                Divider()
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePage(
    navController: NavController,
    selectedItem: String,
    setCounter: Int,
    onItemSelected: (String) -> Unit,
    onSetCounterChange: (Int) -> Unit,
    completedTaskCount: Int
) {

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) },
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedItem,
                onItemSelected = { newItem ->
                    onItemSelected(newItem)
                    navigateToScreen(navController, newItem)
                }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)

        ) {

            Spacer(Modifier.height(50.dp))
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Profile Icon",
                tint = Color.DarkGray,
                modifier= Modifier
                    .size(160.dp)
            )

            Text(
                text = "User",
                style = TextStyle(
                    fontSize = 30.sp
                )
            )

            Text(
                text = "Betul TUTUNCU",
                style = TextStyle(
                    fontSize = 30.sp
                )
            )
            Text(
                text = "Group: MKDfu-22",
                style = TextStyle(
                    fontSize = 30.sp
                )
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Completed Sets", fontSize = 16.sp)
                        Text(text = "$setCounter", fontSize = 16.sp)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Completed Tasks", fontSize = 16.sp)
                        Text(text = "$completedTaskCount", fontSize = 16.sp)
                    }


                }
            }
        }

    }
}



