package com.roman.firebaseauthdemoapp.pages

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightHistoryPage(navController: NavController) {
    val scope = rememberCoroutineScope()
    val user = FirebaseAuth.getInstance().currentUser
    val email = user?.email ?: "No user signed in"
    val context = LocalContext.current
    val userDao = DatabaseProvider.getDatabase(context).userDao()
    val weightEntryDao = DatabaseProvider.getDatabase(context).weightEntryDao()

    var currentUser by remember { mutableStateOf<User?>(null) }
    var weightEntries by remember { mutableStateOf<List<WeightEntry>>(emptyList()) }
    var weightInput by remember { mutableStateOf("") }


    LaunchedEffect(email) {
        currentUser = userDao.getUserByName(email)
        Log.d("WeightHistory", "Usuario encontrado: $currentUser")
    }

    // Recoger los pesos del usuario si existe
    LaunchedEffect(currentUser) {
        currentUser?.let { userEntity ->
            // Recolectar los pesos utilizando Flow
            weightEntryDao.getWeightsForUser(userEntity.id).collect { entries ->
                weightEntries = entries
                Log.d("WeightHistory", "Pesos recuperados: ${entries.size}")
            }
        }
    }

    val isInputValid = weightInput.toFloatOrNull() != null

    // Botón para agregar peso
    Button(
        onClick = {
            weightInput.toFloatOrNull()?.let { weight ->
                scope.launch {
                    currentUser?.let { userEntity ->
                        val newWeightEntry = WeightEntry(
                            userId = userEntity.id,
                            date = Date().time,
                            weight = weight
                        )
                        weightEntryDao.insertWeight(newWeightEntry)
                        Log.d("WeightHistory", "Peso insertado: $newWeightEntry")
                    }
                    weightInput = ""  // Limpiar campo después de guardar
                }
            }
        },
        enabled = isInputValid,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text("Añadir Peso")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Pesos") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("home") }) {
                Icon(Icons.Default.Home, contentDescription = "Ir a Inicio")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = paddingValues,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(weightEntries) { entry ->
                WeightItem(entry = entry) {
                    // Eliminar el peso del historial
                    scope.launch {
                        weightEntryDao.deleteWeight(entry.id)
                        Log.d("WeightHistory", "Peso eliminado: ${entry.id}")
                    }
                }
                Divider()
            }
        }
    }
}

@Composable
fun WeightItem(
    entry: WeightEntry,
    onDeleteClicked: () -> Unit  // Callback para manejar la eliminación del peso
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(entry.date))

    Column(modifier = Modifier.padding(8.dp)) {
        Text("Fecha: $formattedDate", fontWeight = FontWeight.Bold)
        Text("Peso: ${entry.weight} kg")
        if (entry.bodyFatWeight > 0) Text("Grasa corporal: ${entry.bodyFatWeight} kg")
        if (entry.muscleMassWeight > 0) Text("Masa muscular: ${entry.muscleMassWeight} kg")

        // Botón para eliminar el peso
        Button(
            onClick = onDeleteClicked,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Eliminar")
        }
    }
}
