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
data class DietForm(
    var goal: String = "",
    var gender: String = "",
    var age: String = "",
    var weight: String = "",
    var height: String = "",
    var bodyFatPercentage: String = "",
    var activityLevel: String = "",
    var mealPreferences: String = "",
    var restrictions: String = "",
    var mealFrequency: String = "",
    var healthHistory: String = "",
    var energyLevel: String = "",
    var macroPreferences: String = "",
    var supplementation: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietFormScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel = viewModel()
) {
    // Estado único para todo el formulario
    var dietForm by remember { mutableStateOf(DietForm()) }

    // Estado para manejar la respuesta de la IA
    var iaResponse by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // Obtención del contexto para el Toast
    val context = LocalContext.current
    val db = remember { DatabaseProvider.getDatabase(context) }
    val userDao = db.userDao()

    // Scrollable Column para permitir desplazamiento
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()), // scroll vertical
        horizontalAlignment = Alignment.Start
    ) {
        Text("Formulario Dieta", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Campos de entrada del formulario

        Text("Edad")
        TextField(
            value = dietForm.age,
            onValueChange = { dietForm = dietForm.copy(age = it) },
            label = { Text("Ej: 21 años") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text("Tu sexo")
        TextField(
            value = dietForm.gender,
            onValueChange = { dietForm = dietForm.copy(gender = it) },
            label = { Text("Ej: Hombre/Mujer") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text("Objetivo principal de entrenamiento")
        TextField(
            value = dietForm.goal,
            onValueChange = { dietForm = dietForm.copy(goal = it) },
            label = { Text("Ej: Bajar de peso") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Peso actual (kg)")
        TextField(
            value = dietForm.weight,
            onValueChange = { dietForm = dietForm.copy(weight = it) },
            label = { Text("Ej: 75") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Altura (cm)")
        TextField(
            value = dietForm.height,
            onValueChange = { dietForm = dietForm.copy(height = it) },
            label = { Text("Ej: 175") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Nivel de actividad física")
        TextField(
            value = dietForm.activityLevel,
            onValueChange = { dietForm = dietForm.copy(activityLevel = it) },
            label = { Text("Ej: Moderado") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Preferencias alimentarias")
        TextField(
            value = dietForm.mealPreferences,
            onValueChange = { dietForm = dietForm.copy(mealPreferences = it) },
            label = { Text("Ej: Vegetariano") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Restricciones alimentarias")
        TextField(
            value = dietForm.restrictions,
            onValueChange = { dietForm = dietForm.copy(restrictions = it) },
            label = { Text("Ej: Sin gluten") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Frecuencia de comidas al día")
        TextField(
            value = dietForm.mealFrequency,
            onValueChange = { dietForm = dietForm.copy(mealFrequency = it) },
            label = { Text("Ej: 3") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Historial de salud")
        TextField(
            value = dietForm.healthHistory,
            onValueChange = { dietForm = dietForm.copy(healthHistory = it) },
            label = { Text("Ej: Hipertensión") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Nivel de energía")
        TextField(
            value = dietForm.energyLevel,
            onValueChange = { dietForm = dietForm.copy(energyLevel = it) },
            label = { Text("Ej: Alto") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Preferencias de macronutrientes")
        TextField(
            value = dietForm.macroPreferences,
            onValueChange = { dietForm = dietForm.copy(macroPreferences = it) },
            label = { Text("Ej: Alto en proteínas") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Suplementación")
        TextField(
            value = dietForm.supplementation,
            onValueChange = { dietForm = dietForm.copy(supplementation = it) },
            label = { Text("Ej: Creatina") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón de enviar
        Button(
            onClick = {
                // Construir un mensaje para enviar a la IA
                val dietMessage = """
                    Objetivo: ${dietForm.goal}
                    Genero:${dietForm.gender}
                    Edad:${dietForm.age}
                    Peso: ${dietForm.weight} kg
                    Altura: ${dietForm.height} cm
                    Nivel de actividad: ${dietForm.activityLevel}
                    Preferencias alimentarias: ${dietForm.mealPreferences}
                    Restricciones: ${dietForm.restrictions}
                    Frecuencia de comidas: ${dietForm.mealFrequency}
                    Historial de salud: ${dietForm.healthHistory}
                    Nivel de energía: ${dietForm.energyLevel}
                    Preferencias de macronutrientes: ${dietForm.macroPreferences}
                    Suplementación: ${dietForm.supplementation}
                """.trimIndent()

                // Enviar el mensaje al modelo de IA
                isLoading = true // Activar el estado de carga
                chatViewModel.sendMessage("Genera un plan de dieta para gimnasio que incluya las calorías de cada " +
                        "comida, con diferentes opciones para cada tipo de comida, basándote en los siguientes datos: " +
                        "$dietMessage. Responde solo con la dieta")

                // Limpiar la respuesta anterior
                iaResponse = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar")
        }

        // Mostrar la respuesta de la IA
        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Recibiendo respuesta de la IA...")
        }

        // Observar los mensajes del chatViewModel
        val latestModelMessage = chatViewModel.messageList.lastOrNull { it.role == "model" }

        // Si la respuesta es válida, actualizar el estado y mostrarlo
        if (latestModelMessage != null && latestModelMessage.message.isNotEmpty()) {
            iaResponse = latestModelMessage.message
            isLoading = false // Desactivar el estado de carga

            // Ahora que hemos recibido la respuesta, navegar
            val user = FirebaseAuth.getInstance().currentUser
            val email = user?.email ?: "No user signed in"

            // Guardar la respuesta de la IA en la base de datos
            if (iaResponse.isNotEmpty() && iaResponse != "Typing...") {
                CoroutineScope(Dispatchers.IO).launch {
                    val existingUser = userDao.getUserByName(email)
                    if (existingUser == null) {
                        val newUser = User(name = email, diet = iaResponse, training = "Sin entrenamiento")
                        userDao.insert(newUser)

                        withContext(Dispatchers.Main) {
                            navController.navigate("formtraining")
                        }
                    }
                }
            }
        }
    }
}
