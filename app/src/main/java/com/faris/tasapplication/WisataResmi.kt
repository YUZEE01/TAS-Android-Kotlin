package com.faris.tasapplication

import com.google.gson.annotations.SerializedName

data class ApiResponse(
    val status: String,
    @SerializedName("data_wisata")
    val dataWisata: List<WisataResmi>
)

data class WisataResmi(
    @SerializedName("id_wisata")
    val id: String,
    val nama: String,
    val alamat: String,
    val kategori: String,
    val rating: Double,
    val latitude: Double,
    val longitude: Double,
    val deskripsi: String = "" // Deskripsi might be missing in API but required in UI
)