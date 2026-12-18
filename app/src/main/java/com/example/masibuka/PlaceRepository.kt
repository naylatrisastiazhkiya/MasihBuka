package com.example.masibuka

import android.location.Location
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PlaceRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getPlaces(
        userLat: Double,
        userLng: Double,
        category: String? = null,
        onResult: (List<Place>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        var query: Query = db.collection("places")
        if (category != null) {
            query = query.whereEqualTo("category", category)
        }

        query.get()
            .addOnSuccessListener { snapshot ->
                val places = snapshot.toObjects(Place::class.java)
                places.forEach { p ->
                    val result = FloatArray(1)
                    Location.distanceBetween(
                        userLat, userLng, p.latitude, p.longitude, result
                    )
                    p.distanceMeters = result[0]
                }
                onResult(places.sortedBy { it.distanceMeters })
            }
            .addOnFailureListener { onError(it) }
    }

    fun confirmOpen(placeId: String, onDone: () -> Unit = {}) {
        db.collection("places").document(placeId).update(
            "lastConfirmedAt", FieldValue.serverTimestamp(),
            "confirmCount", FieldValue.increment(1)
        ).addOnSuccessListener { onDone() }
    }
}