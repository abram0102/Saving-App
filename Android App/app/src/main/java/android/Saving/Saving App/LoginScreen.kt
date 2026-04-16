package edu.northeastern.a6_group6

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    onNavigateToMain: (username: String) -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val username by loginViewModel.username.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Enter Your Username", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { newText -> loginViewModel.onUsernameChange(newText) },
            label = { Text("Username") },
            singleLine = true
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                loginViewModel.onLoginClicked(onLoginSuccess = { loggedInUsername ->
                    onNavigateToMain(loggedInUsername)
                })
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login / Register")
        }
    }
}