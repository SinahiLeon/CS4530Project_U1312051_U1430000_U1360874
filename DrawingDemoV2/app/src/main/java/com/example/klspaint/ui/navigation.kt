package com.example.klspaint.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.klspaint.viewmodel.KLSViewModel
import com.example.klspaint.viewmodel.KLSViewModelProvider
import com.example.klspaint.viewmodel.AuthViewModel

@Composable
fun MyAppNav (myNavController: NavHostController, startDestination: String){

    val klsViewModel: KLSViewModel = viewModel(factory = KLSViewModelProvider.Factory)
    val authViewModel: AuthViewModel = viewModel()

    NavHost(myNavController, startDestination) {
        composable("splash") { SplashScreen(myNavController) }
        composable("canvas") { CanvasScreen(klsViewModel, myNavController) }
        composable("main") { MainWindow(klsViewModel, myNavController, authViewModel) }
        composable("login") { LoginScreen(authViewModel, myNavController) }
    }
}