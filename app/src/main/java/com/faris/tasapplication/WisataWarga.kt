package com.faris.tasapplication

import com.google.firebase.database.Exclude

data class WisataWarga(
    @get:Exclude val id: String = "",
    val nama_spot: String = "",
    val kategori: String = "",
    val deskripsi: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val ditambahkan_pada: String = ""
)
