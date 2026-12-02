package com.example.klspaint.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.klspaint.viewmodel.KLSViewModel
import com.example.klspaint.viewmodel.KLSViewModelProvider
import com.example.klspaint.viewmodel.AuthViewModel
import com.example.klspaint.viewmodel.CloudViewModel
import com.example.klspaint.viewmodel.CloudViewModelProvider

@RequiresApi(Build.VERSION_CODES.Q) // suggested fix for an error, i don't know what it does
@Composable
fun MyAppNav (myNavController: NavHostController, startDestination: String){

    val klsViewModel: KLSViewModel = viewModel(factory = KLSViewModelProvider.Factory)
    val authViewModel: AuthViewModel = viewModel()
    val cloudViewModel: CloudViewModel = viewModel(factory = CloudViewModelProvider.Factory)

    NavHost(myNavController, startDestination) {
        composable("splash") { SplashScreen(myNavController) }
        composable("canvas") { CanvasScreen(klsViewModel, myNavController) }
        composable("main") { MainWindow(klsViewModel, cloudViewModel, myNavController, authViewModel) }
        composable("login") { LoginScreen(authViewModel, myNavController) }
    }
}
