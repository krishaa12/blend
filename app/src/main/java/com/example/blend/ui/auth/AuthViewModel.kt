package com.example.blend.ui.auth

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blend.data.firebase.AuthService
import com.example.blend.repository.UserRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    val loading = MutableLiveData(false)
    val error = MutableLiveData<String?>()
    val success = MutableLiveData(false)
    private val userRepository = UserRepository()

    fun login(email: String, password: String) {
        loading.value = true
        AuthService.auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            loading.postValue(false)
            if (it.isSuccessful) success.postValue(true) else error.postValue(it.exception?.message)
        }
    }

    fun signup(username: String, email: String, password: String, bio: String) {
        viewModelScope.launch {
            if (userRepository.isUsernameTaken(username)) {
                error.postValue("Username already taken")
                return@launch
            }
            loading.postValue(true)
            AuthService.auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
                if (it.isSuccessful) {
                    val uid = AuthService.auth.currentUser?.uid ?: return@addOnCompleteListener
                    viewModelScope.launch {
                        userRepository.createUser(uid, username, email, bio)
                        loading.postValue(false)
                        success.postValue(true)
                    }
                } else {
                    loading.postValue(false)
                    error.postValue(it.exception?.message)
                }
            }
        }
    }
}
