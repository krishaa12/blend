package com.example.blend.data.model

import com.google.firebase.Timestamp

data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val bio: String = "New to Blend",
    val profilePicUrl: String? = null,
    val topArtists: List<String> = emptyList(),
    val topTracks: List<String> = emptyList(),
    val topGenres: List<String> = emptyList(),
    val followersCount: Long = 0,
    val followingCount: Long = 0,
    val isSpotifyConnected: Boolean = false,
    val createdAt: Timestamp? = null
)

data class Post(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val trackId: String = "",
    val trackName: String = "",
    val artistName: String = "",
    val albumArtUrl: String = "",
    val caption: String = "",
    val likesCount: Long = 0,
    val commentsCount: Long = 0,
    val createdAt: Timestamp? = null
)

data class Comment(
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val content: String = "",
    val createdAt: Timestamp? = null
)
