package com.example.masibuka

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

data class Place(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val lastConfirmedAt: Timestamp? = null,
    val confirmCount: Long = 0
) {
    @get:Exclude
    var distanceMeters: Float = 0f

    fun isVerified(): Boolean {
        val t = lastConfirmedAt ?: return false
        return System.currentTimeMillis() - t.toDate().time < 30 * 60 * 1000
    }
}