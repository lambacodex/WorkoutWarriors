package com.roman.firebaseauthdemoapp.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.roman.firebaseauthdemoapp.AuthViewModel
import com.roman.firebaseauthdemoapp.ChatViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Datos del formulario
data class TrainingForm(
    var diet:String="",
    var goal: String = "",
    var experienceLevel: String = "",
    var availableDays: String = "",
    var sessionDuration: String = "",
    var equipmentPreference: String = "",
    var cardioPreference: String = "",
    var injuryRestrictions: String = "",
    var dailyActivityLevel: String = "",
    var energyLevel: String = "",
    var nutritionPlan: String = "",
    var sleepHours: String = "",
    var equipmentAccess: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingFormScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel = viewModel()
) {
    var trainingForm by remember { mutableStateOf(TrainingForm()) }
    var iaResponse by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var dieta by remember { mutableStateOf("") }

    val context = LocalContext.current
    val db = DatabaseProvider.getDatabase(context)
    val userDao = db.userDao()

    // Obtener usuario autenticado en Firebase
    val firebaseUser = FirebaseAuth.getInstance().currentUser
    val userEmail = firebaseUser?.email ?: "No user signed in"

    // Estado para el único usuario
    var user by remember { mutableStateOf<User?>(null) }

    // Cargar el usuario desde la base de datos local que coincida con el email de Firebase
    LaunchedEffect(Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val users = userDao.getUserByName(userEmail)
            if (users != null) {
                withContext(Dispatchers.Main) {
                    user = users
                    iaResponse = users.training
                    dieta = users.diet
                }
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Text("Formulario de Entrenamiento", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Entrenamiento: Objetivo principal de entrenamiento
        Text("Objetivo principal de entrenamiento")
        TextField(
            value = trainingForm.goal,
            onValueChange = { trainingForm = trainingForm.copy(goal = it) },
            label = { Text("Ej: Ganar músculo") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Nivel de experiencia
        Text("Nivel de experiencia")
        TextField(
            value = trainingForm.experienceLevel,
            onValueChange = { trainingForm = trainingForm.copy(experienceLevel = it) },
            label = { Text("Ej: Principiante") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Días disponibles para entrenar por semana
        Text("Días disponibles para entrenar por semana")
        TextField(
            value = trainingForm.availableDays,
            onValueChange = { trainingForm = trainingForm.copy(availableDays = it) },
            label = { Text("Ej: 4") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Duración de cada sesión (minutos)
        Text("Duración de cada sesión (minutos)")
        TextField(
            value = trainingForm.sessionDuration,
            onValueChange = { trainingForm = trainingForm.copy(sessionDuration = it) },
            label = { Text("Ej: 60") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Preferencia de equipo (pesas libres o máquinas)
        Text("Preferencia de equipo (pesas libres o máquinas)")
        TextField(
            value = trainingForm.equipmentPreference,
            onValueChange = { trainingForm = trainingForm.copy(equipmentPreference = it) },
            label = { Text("Ej: Pesas libres") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Preferencia de cardio
        Text("Preferencia de cardio")
        TextField(
            value = trainingForm.cardioPreference,
            onValueChange = { trainingForm = trainingForm.copy(cardioPreference = it) },
            label = { Text("Ej: Cinta de correr") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Lesiones o restricciones físicas
        Text("Lesiones o restricciones físicas")
        TextField(
            value = trainingForm.injuryRestrictions,
            onValueChange = { trainingForm = trainingForm.copy(injuryRestrictions = it) },
            label = { Text("Ej: Dolor de rodilla") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Nivel de actividad diaria
        Text("Nivel de actividad diaria")
        TextField(
            value = trainingForm.dailyActivityLevel,
            onValueChange = { trainingForm = trainingForm.copy(dailyActivityLevel = it) },
            label = { Text("Ej: Moderado") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Nivel de energía
        Text("Nivel de energía")
        TextField(
            value = trainingForm.energyLevel,
            onValueChange = { trainingForm = trainingForm.copy(energyLevel = it) },
            label = { Text("Ej: Alto") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Horas de sueño por noche
        Text("Horas de sueño por noche")
        TextField(
            value = trainingForm.sleepHours,
            onValueChange = { trainingForm = trainingForm.copy(sleepHours = it) },
            label = { Text("Ej: 7") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Acceso a equipamiento (gimnasio completo o básico)
        Text("Acceso a equipamiento (gimnasio completo o básico)")
        TextField(
            value = trainingForm.equipmentAccess,
            onValueChange = { trainingForm = trainingForm.copy(equipmentAccess = it) },
            label = { Text("Ej: Gimnasio completo") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón de Enviar
        Button(
            onClick = {
                val trainingMessage = """
                    Objetivo: ${trainingForm.goal}
                    Dieta actual: ${trainingForm.diet}
                    Nivel de experiencia: ${trainingForm.experienceLevel}
                    Días de entrenamiento por semana: ${trainingForm.availableDays}
                    Duración de las sesiones: ${trainingForm.sessionDuration} minutos
                    Preferencia de equipo: ${trainingForm.equipmentPreference}
                    Preferencia de cardio: ${trainingForm.cardioPreference}
                    Lesiones o restricciones: ${trainingForm.injuryRestrictions}
                    Nivel de actividad diaria: ${trainingForm.dailyActivityLevel}
                    Horas de sueño: ${trainingForm.sleepHours}
                    Acceso a equipamiento: ${trainingForm.equipmentAccess}
                """.trimIndent()

                isLoading = true
                chatViewModel.sendMessage("Crea un plan de entrenamiento explicativo " +
                        "basado en estos datos: $trainingMessage. Responde solo con el plan de entrenamiento")

                iaResponse = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar")
        }

        // Indicador de carga
        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Recibiendo respuesta de la IA...")
        }

        // Obtener la respuesta de la IA
        val latestModelMessage = chatViewModel.messageList.lastOrNull { it.role == "model" }

        // Actualizamos la respuesta de la IA
        if (latestModelMessage != null && latestModelMessage.message.isNotEmpty()) {
            iaResponse = latestModelMessage.message
            isLoading = false

            // Aquí actualizamos el plan de entrenamiento en la base de datos
            if (user != null && latestModelMessage != null && latestModelMessage.message != "Typing..." +
                "" && latestModelMessage.message != "Sin entrenamiento") {
                // Actualizamos el campo `training` del usuario con la respuesta de la IA
                val updatedUser = user!!.copy(training = iaResponse)

                // Guardamos el usuario actualizado en la base de datos
                CoroutineScope(Dispatchers.IO).launch {
                    userDao.updateUser(updatedUser)
                    withContext(Dispatchers.Main) {
                        // Navegamos solo después de que la base de datos ha sido actualizada
                        navController.navigate("home")// navegacion a home
                    }
                }
            }
        }
    }
}
