package com.example.blend.repository

import com.example.blend.data.firebase.AuthService
import com.example.blend.data.firebase.FirestoreService
import com.example.blend.data.model.Comment
import com.example.blend.data.model.Post
import com.example.blend.data.model.User
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val db = FirestoreService.db

    suspend fun getUser(uid: String): User? =
        db.collection("users").document(uid).get().await().toObject(User::class.java)?.copy(id = uid)

    suspend fun isUsernameTaken(username: String): Boolean =
        !db.collection("users").whereEqualTo("username", username).get().await().isEmpty

    suspend fun createUser(uid: String, username: String, email: String, bio: String) {
        val user = mapOf(
            "username" to username,
            "email" to email,
            "bio" to bio.ifBlank { "New to Blend" },
            "profilePicUrl" to null,
            "topArtists" to emptyList<String>(),
            "topTracks" to emptyList<String>(),
            "topGenres" to emptyList<String>(),
            "followersCount" to 0,
            "followingCount" to 0,
            "isSpotifyConnected" to false,
            "createdAt" to Timestamp.now()
        )
        db.collection("users").document(uid).set(user).await()
    }

    suspend fun getAllUsersExcluding(currentUid: String): List<User> =
        db.collection("users").get().await().documents
            .filter { it.id != currentUid }
            .mapNotNull { it.toObject(User::class.java)?.copy(id = it.id) }

    suspend fun updateProfile(uid: String, username: String, bio: String) {
        db.collection("users").document(uid).update(
            mapOf("username" to username, "bio" to bio)
        ).await()
    }
}

class PostRepository {
    private val db = FirestoreService.db
    private val auth get() = AuthService.auth

    suspend fun createPost(post: Post) {
        db.collection("posts").add(
            mapOf(
                "userId" to post.userId,
                "username" to post.username,
                "trackId" to post.trackId,
                "trackName" to post.trackName,
                "artistName" to post.artistName,
                "albumArtUrl" to post.albumArtUrl,
                "caption" to post.caption,
                "likesCount" to 0,
                "commentsCount" to 0,
                "createdAt" to Timestamp.now()
            )
        ).await()
    }

    suspend fun getFeedPosts(userIds: List<String>): List<Post> {
        if (userIds.isEmpty()) return emptyList()
        return db.collection("posts")
            .whereIn("userId", userIds.take(10))
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await().documents.map {
                it.toObject(Post::class.java)!!.copy(id = it.id)
            }
    }

    suspend fun toggleLike(postId: String) {
        val uid = auth.currentUser?.uid ?: return
        val likeId = "${uid}_$postId"
        val likeRef = db.collection("likes").document(likeId)
        val postRef = db.collection("posts").document(postId)
        val exists = likeRef.get().await().exists()
        val batch = db.batch()
        if (exists) {
            batch.delete(likeRef)
            batch.update(postRef, "likesCount", FieldValue.increment(-1))
        } else {
            batch.set(likeRef, mapOf("userId" to uid, "postId" to postId, "createdAt" to Timestamp.now()))
            batch.update(postRef, "likesCount", FieldValue.increment(1))
        }
        batch.commit().await()
    }

    suspend fun addComment(postId: String, content: String, username: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("comments").add(
            mapOf(
                "postId" to postId,
                "userId" to uid,
                "username" to username,
                "content" to content,
                "createdAt" to Timestamp.now()
            )
        ).await()
        db.collection("posts").document(postId).update("commentsCount", FieldValue.increment(1)).await()
    }

    suspend fun getComments(postId: String): List<Comment> =
        db.collection("comments").whereEqualTo("postId", postId).orderBy("createdAt").get().await()
            .documents.map { it.toObject(Comment::class.java)!!.copy(id = it.id) }

    suspend fun getPost(postId: String): Post? =
        db.collection("posts").document(postId).get().await().toObject(Post::class.java)?.copy(id = postId)

    suspend fun getPostsByUser(userId: String): List<Post> =
        db.collection("posts").whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get().await().documents.mapNotNull { it.toObject(Post::class.java)?.copy(id = it.id) }
}

class FollowRepository {
    private val db = FirestoreService.db
    suspend fun getFollowingIds(uid: String): List<String> =
        db.collection("follows").whereEqualTo("followerId", uid).get().await()
            .documents.mapNotNull { it.getString("followingId") }

    suspend fun isFollowing(currentUid: String, targetUid: String): Boolean =
        db.collection("follows").document("${currentUid}_$targetUid").get().await().exists()

    suspend fun toggleFollow(currentUid: String, targetUid: String) {
        val doc = db.collection("follows").document("${currentUid}_$targetUid")
        val currentRef = db.collection("users").document(currentUid)
        val targetRef = db.collection("users").document(targetUid)
        val batch = db.batch()
        if (doc.get().await().exists()) {
            batch.delete(doc)
            batch.update(currentRef, "followingCount", FieldValue.increment(-1))
            batch.update(targetRef, "followersCount", FieldValue.increment(-1))
        } else {
            batch.set(doc, mapOf("followerId" to currentUid, "followingId" to targetUid, "createdAt" to Timestamp.now()))
            batch.update(currentRef, "followingCount", FieldValue.increment(1))
            batch.update(targetRef, "followersCount", FieldValue.increment(1))
        }
        batch.commit().await()
    }
}

class SettingsRepository {
    private val db = FirestoreService.db
    suspend fun connectMockSpotify(uid: String, tracks: List<com.example.blend.mock.MockTrack>) {
        db.collection("users").document(uid).update(
            mapOf(
                "isSpotifyConnected" to true,
                "topTracks" to tracks.map { it.trackName },
                "topArtists" to tracks.map { it.artistName }.distinct(),
                "topGenres" to tracks.map { it.genre }.distinct()
            )
        ).await()
    }

    suspend fun disconnectMockSpotify(uid: String) {
        db.collection("users").document(uid).update(
            mapOf(
                "isSpotifyConnected" to false,
                "topTracks" to emptyList<String>(),
                "topArtists" to emptyList<String>(),
                "topGenres" to emptyList<String>()
            )
        ).await()
    }
}
