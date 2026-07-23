package com.faris.tasapplication

import com.google.firebase.database.Exclude

data class WisataFavorit(
    @get:Exclude val id: String = "",
    val nama: String = "",
    val kategori: String = "",
    val alamat: String = "",
    val rating: Double = 0.0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val sumber: String = "" // "API Resmi" or "Warga"
)
