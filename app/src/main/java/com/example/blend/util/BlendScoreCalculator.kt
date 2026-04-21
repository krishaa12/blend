package com.example.blend.util

import com.example.blend.data.model.User
import kotlin.math.roundToInt

object BlendScoreCalculator {
    fun calculate(current: User, other: User): Int? {
        if (!current.isSpotifyConnected || !other.isSpotifyConnected) return null
        val aArtists = current.topArtists.map { it.lowercase() }.toSet()
        val bArtists = other.topArtists.map { it.lowercase() }.toSet()
        val aGenres = current.topGenres.map { it.lowercase() }.toSet()
        val bGenres = other.topGenres.map { it.lowercase() }.toSet()
        val sharedArtists = aArtists.intersect(bArtists)
        val sharedGenres = aGenres.intersect(bGenres)
        val totalUnique = aArtists.union(bArtists).size + aGenres.union(bGenres).size
        if (totalUnique == 0) return 0
        val raw = ((sharedArtists.size * 2.0 + sharedGenres.size) / (totalUnique * 1.5)) * 100.0
        return raw.coerceIn(0.0, 100.0).roundToInt()
    }
}
