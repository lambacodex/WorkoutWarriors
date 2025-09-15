package com.roman.firebaseauthdemoapp.pages

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.*
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LineChartScreen(navController: NavController) {
    val user = FirebaseAuth.getInstance().currentUser
    val email = user?.email ?: "No user signed in"
    val context = LocalContext.current
    val userDao = DatabaseProvider.getDatabase(context).userDao()
    val weightEntryDao = DatabaseProvider.getDatabase(context).weightEntryDao()

    // Estado para almacenar los datos de peso
    var weightEntries by remember { mutableStateOf<List<WeightEntry>>(emptyList()) }

    // Cargar datos de peso del usuario cuando cambia el email
    LaunchedEffect(email) {
        val currentUser = userDao.getUserByName(email)
        currentUser?.let { userEntity ->
            try {
                weightEntryDao.getWeightsForUser(userEntity.id).collect { entries ->
                    weightEntries = entries.distinctBy { it.date }.sortedBy { it.date }
                }
            } catch (e: Exception) {
                Log.e("WeightHistory", "Error al cargar pesos", e)
            }
        }
    }

    // Si no hay datos, mostrar mensaje
    if (weightEntries.isEmpty()) {
        Text("No hay datos de peso disponibles.")
        return
    }

    // Transformar datos para la gráfica
    val pointsData = weightEntries.mapIndexed { index, entry ->
        Point(index.toFloat(), entry.weight.toFloat())  // Índice en X, peso en Y
    }

    // Encontrar los valores mínimo y máximo del peso
    val minWeight = weightEntries.minOfOrNull { it.weight.toFloat() } ?: 0f
    val maxWeight = weightEntries.maxOfOrNull { it.weight.toFloat() } ?: 100f
    val stepSize = (maxWeight - minWeight) / 5f  // Dividir en 5 pasos para mejor visualización

    // Configurar eje X (Fechas)
    val xAxisData = AxisData.Builder()
        .axisStepSize(100.dp)
        .backgroundColor(Color.Transparent)
        .steps(pointsData.size - 1)
        .labelData { i ->
            if (i < weightEntries.size) {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                dateFormat.format(Date(weightEntries[i].date))
            } else ""
        }
        .labelAndAxisLinePadding(50.dp)
        .axisLineColor(MaterialTheme.colorScheme.tertiary)
        .axisLabelColor(MaterialTheme.colorScheme.tertiary)
        .axisLabelAngle(15f)
        .build()

    // Configurar eje Y (Pesos)
    val yAxisData = AxisData.Builder()
        .steps(5)
        .backgroundColor(Color.Transparent)
        .labelAndAxisLinePadding(20.dp)
        .labelData { i ->
            val labelValue = minWeight + (stepSize * i)
            String.format("%.1f", labelValue)  // Mostrar valores con 1 decimal
        }
        .axisLineColor(MaterialTheme.colorScheme.tertiary)
        .axisLabelColor(MaterialTheme.colorScheme.tertiary)
        .build()

    // Configuración de la gráfica
    val lineChartData = LineChartData(
        linePlotData = LinePlotData(
            lines = listOf(
                Line(
                    dataPoints = pointsData,
                    LineStyle(
                        color = MaterialTheme.colorScheme.tertiary,
                        lineType = LineType.SmoothCurve(isDotted = false)
                    ),
                    IntersectionPoint(color = MaterialTheme.colorScheme.tertiary),
                    SelectionHighlightPoint(color = MaterialTheme.colorScheme.primary),
                    ShadowUnderLine(
                        alpha = 0.5f,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.inversePrimary,
                                Color.Transparent
                            )
                        )
                    ),
                    SelectionHighlightPopUp()
                )
            )
        ),
        backgroundColor = MaterialTheme.colorScheme.surface,
        xAxisData = xAxisData,
        yAxisData = yAxisData,
        gridLines = GridLines(color = MaterialTheme.colorScheme.outlineVariant)
    )

    // Renderizar gráfica
    LineChart(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        lineChartData = lineChartData
    )
}
