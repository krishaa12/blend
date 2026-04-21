package com.example.blend.data.firebase

import com.google.firebase.firestore.FirebaseFirestore

object FirestoreService {
    val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
}
