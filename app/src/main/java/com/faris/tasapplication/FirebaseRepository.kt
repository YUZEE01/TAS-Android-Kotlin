package com.faris.tasapplication

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FirebaseRepository {
    private val database = FirebaseDatabase.getInstance("https://taswisata-default-rtdb.asia-southeast1.firebasedatabase.app/")
    private val spotsRef = database.getReference("user_spots")
    private val favoritesRef = database.getReference("user_favorites")

    fun addSpot(spot: WisataWarga, onComplete: (Boolean) -> Unit) {
        val spotId = "spot_${System.currentTimeMillis() / 1000}" // Generates something like spot_101 style
        spotsRef.child(spotId).setValue(spot)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getAllSpots(callback: (List<WisataWarga>) -> Unit) {
        spotsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val spots = mutableListOf<WisataWarga>()
                snapshot.children.forEach {
                    it.getValue(WisataWarga::class.java)?.let { spot -> 
                        spots.add(spot.copy(id = it.key ?: "")) 
                    }
                }
                callback(spots)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun addToFavorites(wisata: WisataFavorit, onComplete: (Boolean) -> Unit) {
        if (wisata.id.isEmpty()) {
            onComplete(false)
            return
        }
        favoritesRef.child(wisata.id).setValue(wisata)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun removeFromFavorites(id: String, onComplete: (Boolean) -> Unit) {
        if (id.isEmpty()) {
            onComplete(false)
            return
        }
        favoritesRef.child(id).removeValue()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getAllFavorites(callback: (List<WisataFavorit>) -> Unit) {
        favoritesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val favorites = mutableListOf<WisataFavorit>()
                snapshot.children.forEach {
                    it.getValue(WisataFavorit::class.java)?.let { fav -> 
                        favorites.add(fav.copy(id = it.key ?: "")) 
                    }
                }
                callback(favorites)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}