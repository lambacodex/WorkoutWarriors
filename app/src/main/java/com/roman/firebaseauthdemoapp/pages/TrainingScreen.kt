package com.roman.firebaseauthdemoapp.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ShowTraining(navController: NavHostController) {
    val user = FirebaseAuth.getInstance().currentUser
    val email = user?.email ?: "No user signed in"

    val context = LocalContext.current
    val db = DatabaseProvider.getDatabase(context)
    val userDao = db.userDao()

    var userDetail by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(email) {
        try {
            userDetail = userDao.getUserByName(email)
        } catch (e: Exception) {
            errorMessage = "Error al cargar los usuarios: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    // Envolvemos la Column con el modificador verticalScroll
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()) // Habilitar scroll vertical
    ) {
        Text("Training", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Text("Cargando usuario...", style = MaterialTheme.typography.bodyLarge)
        } else {
            if (errorMessage != null) {
                Text(errorMessage ?: "", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
            } else {
                userDetail?.let { user ->
                    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {

                            Text("${user.training}", style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { navController.navigate("home") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("home")
                            }
                        }
                    }
                } ?: run {
                    Text("No hay datos.", style = MaterialTheme.typography.bodyLarge)
                    navController.navigate("formtraining")
                }
            }
        }
    }
}