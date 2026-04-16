package edu.northeastern.a6_group6

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.database.database
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LoginViewModel : ViewModel() {

    private val database = Firebase.database.reference.child("users")
    private val _username = MutableStateFlow("")
    val username = _username.asStateFlow()

    fun onUsernameChange(newUsername: String) {
        _username.value = newUsername
    }

    fun onLoginClicked(onLoginSuccess: (username: String) -> Unit) {
        val currentUsername = _username.value.trim()
        if (currentUsername.isBlank()) {
            println("Login Error: Username is blank.")
            return
        }

        viewModelScope.launch {
            val userSnapshot = database.child(currentUsername).get().await()

            if (!userSnapshot.exists()) {
                println("User '$currentUsername' not found. Creating new user.")
                database.child(currentUsername).child("username").setValue(currentUsername).await()
            } else {
                println("User '$currentUsername' found. Logging in.")
            }

            onLoginSuccess(currentUsername)
        }
    }
}
