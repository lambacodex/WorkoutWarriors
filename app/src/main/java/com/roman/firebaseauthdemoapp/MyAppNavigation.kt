package com.roman.firebaseauthdemoapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.roman.firebaseauthdemoapp.pages.ChatPage
import com.roman.firebaseauthdemoapp.pages.DietFormScreen
import com.roman.firebaseauthdemoapp.pages.HomePage
import com.roman.firebaseauthdemoapp.pages.LoginPage
import com.roman.firebaseauthdemoapp.pages.ShowDiet
import com.roman.firebaseauthdemoapp.pages.ShowTraining
import com.roman.firebaseauthdemoapp.pages.SignupPage
import com.roman.firebaseauthdemoapp.pages.TrainingFormScreen
import com.roman.firebaseauthdemoapp.pages.WeightHistoryPage

@Composable
fun MyAppNavigation(modifier: Modifier = Modifier,authViewModel: AuthViewModel){
    val navController = rememberNavController()
    // Usar la función viewModel() para obtener el ChatViewModel
    val chatViewModel: ChatViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login",builder = {
        composable("login"){
            LoginPage(modifier,navController,authViewModel)
        }

        composable("signup"){
            SignupPage(modifier,navController,authViewModel)
        }

        composable("home"){
            HomePage(modifier,navController,authViewModel)
        }

        composable("formdiet"){
            DietFormScreen(modifier,navController,authViewModel)
        }
        composable("formtraining"){
            TrainingFormScreen(modifier,navController,authViewModel)
        }

        composable("nutritionist"){
            ChatPage(modifier, navController, chatViewModel)
        }

        composable("diet"){
            ShowDiet(navController)
        }
        composable("training"){
            ShowTraining(navController)
        }
        composable("weights"){
            WeightHistoryPage(navController)
        }
    })
}
