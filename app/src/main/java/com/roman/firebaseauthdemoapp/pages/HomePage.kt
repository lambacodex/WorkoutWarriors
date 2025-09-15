package com.roman.firebaseauthdemoapp.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.roman.firebaseauthdemoapp.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.roman.firebaseauthdemoapp.R
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel) {
    val authState = authViewModel.authState.observeAsState()
    val user = FirebaseAuth.getInstance().currentUser
    val email = user?.email ?: "No user signed in"
    val username = email.substringBefore("@")

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var weightInput by remember { mutableStateOf("") }
    val isInputValid = weightInput.toFloatOrNull() != null

    val context = LocalContext.current
    val database = DatabaseProvider.getDatabase(context)
    val userDao = database.userDao()
    val weightEntryDao = database.weightEntryDao()

    LaunchedEffect(authState.value) {
        when (authState.value) {
            is AuthViewModel.AuthState.Unauthentificated -> navController.navigate("login")
            else -> Unit
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.spartan_helmet_logo),
                        contentDescription = "WorkoutWarrior Logo",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Salve, $username",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(25.dp))

                    val navigateAndCloseDrawer: (String) -> Unit = { route ->
                        navController.navigate(route)
                        scope.launch { drawerState.close() }
                    }

                    OutlinedButton(
                        onClick = { navigateAndCloseDrawer("nutritionist") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Nutritionist")
                    }

                    OutlinedButton(
                        onClick = { navigateAndCloseDrawer("diet") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Diet")
                    }

                    OutlinedButton(
                        onClick = { navigateAndCloseDrawer("training") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Training")
                    }

                    OutlinedButton(
                        onClick = {
                            authViewModel.signout()
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "WorkoutWarrior",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                LineChartScreen(navController)
                Spacer(modifier = Modifier.height(30.dp))
                TextField(
                    value = weightInput,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*(\\.\\d*)?\$"))) {
                            weightInput = input
                        }
                    },
                    label = { Text("Your weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        weightInput.toFloatOrNull()?.let { weight ->
                            scope.launch {
                                user?.uid?.let { uid ->
                                    val currentUser = userDao.getUserByName(email)
                                    currentUser?.let { userEntity ->
                                        val newWeightEntry = WeightEntry(
                                            userId = userEntity.id,
                                            date = Date().time,
                                            weight = weight
                                        )
                                        weightEntryDao.insertWeight(newWeightEntry)
                                    }
                                }
                                weightInput = ""
                            }
                        }
                    },
                    enabled = isInputValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text("Add Weight")
                }

                OutlinedButton(
                    onClick = { navController.navigate("weights") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("weights")
                }

            }
        }
    }
}
