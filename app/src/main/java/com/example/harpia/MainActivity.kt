package com.example.plataformainovacao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HarpiaNavGraph()
        }
    }
}

@Composable
fun HarpiaNavGraph() {
    val navController = rememberNavController()
    val auth = remember { Firebase.auth }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                auth = auth,
                onLoginSuccess = { perfil ->
                    navController.navigate(perfil) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("operador") { OperadorScreen() }
        composable("gestor") { GestorScreen() }
        composable("lider") { LiderScreen() }
    }
}