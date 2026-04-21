package com.example.blend.data.firebase

import com.google.firebase.auth.FirebaseAuth

object AuthService {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
}
