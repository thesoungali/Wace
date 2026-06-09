package com.wace.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.wace.app.R
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wace.app.navigation.Screen
import com.wace.app.ui.screens.HomeScreen
import com.wace.app.ui.screens.LoginScreen
import com.wace.app.ui.theme.WaceTheme
import com.wace.app.viewmodel.AuthViewModel

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WaceTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val user by authViewModel.currentUser.collectAsState()
                val isLoading by authViewModel.isLoading.collectAsState()

                // Google Sign In Configuration
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(getString(R.string.default_web_client_id))
                    .requestEmail()
                    .build()
                val googleSignInClient = GoogleSignIn.getClient(this, gso)

                val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    try {
                        val account = task.getResult(ApiException::class.java)
                        account.idToken?.let { token ->
                            authViewModel.signInWithGoogle(token) { success ->
                                if (success) {
                                    // Navigation is handled by the state observer in NavHost
                                }
                            }
                        }
                    } catch (e: ApiException) {
                        // Handle error
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isLoading) {
                        val startDestination = remember(user) {
                            when {
                                user == null -> Screen.Login.route
                                user?.username.isNullOrEmpty() -> Screen.UsernameSelection.route
                                else -> Screen.Home.route
                            }
                        }

                        NavHost(navController = navController, startDestination = startDestination) {
                            composable(Screen.Login.route) {
                                LoginScreen(onLoginClick = {
                                    launcher.launch(googleSignInClient.signInIntent)
                                })
                            }
                            composable(Screen.UsernameSelection.route) {
                                UsernameSelectionScreen(
                                    onComplete = { username ->
                                        authViewModel.setUsername(username) { success ->
                                            if (success) {
                                                navController.navigate(Screen.Home.route) {
                                                    popUpTo(Screen.Login.route) { inclusive = true }
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                            composable(Screen.Home.route) {
                                HomeScreen(
                                    isAdmin = user?.isAdministrator ?: false,
                                    currentUserId = user?.uid ?: ""
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UsernameSelectionScreen(onComplete: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Choisissez un nom d'utilisateur", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nom d'utilisateur") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { onComplete(username) },
            modifier = Modifier.fillMaxWidth(),
            enabled = username.isNotBlank()
        ) {
            Text("Commencer à utiliser Wace")
        }
    }
}
