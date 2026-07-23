package com.faris.tasapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.core.content.ContextCompat
import com.faris.tasapplication.databinding.FragmentExploreBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class ExploreFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    private lateinit var mMap: GoogleMap
    private val viewModel: WisataViewModel by viewModels()
    private val firebaseRepo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        
        viewModel.fetchWisataResmi()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true

        val salatiga = LatLng(-7.3305, 110.5084)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(salatiga, 13f))

        enableMyLocation()

        // 1. Load data dari API Resmi (marker BIRU)
        viewModel.wisataResmi.observe(viewLifecycleOwner) { list ->
            list.forEach { wisata ->
                val marker = MarkerOptions()
                    .position(LatLng(wisata.latitude, wisata.longitude))
                    .title(wisata.nama)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                mMap.addMarker(marker)?.tag = wisata
            }
        }

        // 2. Load data dari Firebase Warga (marker HIJAU)
        firebaseRepo.getAllSpots { spots ->
            if (_binding != null) {
                spots.forEach { spot ->
                    val marker = MarkerOptions()
                        .position(LatLng(spot.latitude, spot.longitude))
                        .title(spot.nama_spot)
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                    mMap.addMarker(marker)?.tag = spot
                }
            }
        }

        // 4. Klik marker → tampilkan Bottom Sheet Detail
        mMap.setOnMarkerClickListener { marker ->
            val data = marker.tag
            showBottomSheetDetail(data)
            true
        }

        // 5. Long press → navigasi ke AddSpotFragment dengan koordinat
        mMap.setOnMapLongClickListener { latLng ->
            (activity as? MainActivity)?.navigateToAddSpot(latLng.latitude, latLng.longitude)
        }

        mMap.setOnMapClickListener {
            _binding?.bottomSheetDetail?.visibility = View.GONE
        }
    }

    private fun enableMyLocation() {
        if (!isAdded) return
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mMap.isMyLocationEnabled = true
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1001
            )
        }
    }

    private fun showBottomSheetDetail(data: Any?) {
        val b = _binding ?: return
        b.bottomSheetDetail.visibility = View.VISIBLE
        val context = context ?: return

        when (data) {
            is WisataResmi -> {
                b.tvBadge.text = "WISATA RESMI"
                b.tvBadge.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_blue_light))
                b.tvNama.text = data.nama
                b.tvAlamat.text = data.alamat
                b.tvRating.text = String.format(Locale.getDefault(), "Rating: %.1f", data.rating)
                
                b.btnSimpanFavorit.setOnClickListener {
                    val rawId = data.id.ifEmpty { "api_${data.latitude}_${data.longitude}" }
                    val idFavorit = rawId.replace(Regex("[.#$\\[\\]/]"), "_")

                    val fav = WisataFavorit(
                        id = idFavorit,
                        nama = data.nama,
                        kategori = data.kategori,
                        alamat = data.alamat,
                        rating = data.rating,
                        latitude = data.latitude,
                        longitude = data.longitude,
                        sumber = "API Resmi"
                    )
                    firebaseRepo.addToFavorites(fav) { success ->
                        if (isAdded && success) {
                            Toast.makeText(requireContext(), "Berhasil simpan favorit", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            is WisataWarga -> {
                b.tvBadge.text = "SPOT WARGA"
                b.tvBadge.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_green_light))
                b.tvNama.text = data.nama_spot
                b.tvAlamat.text = data.deskripsi
                b.tvRating.text = String.format(Locale.getDefault(), "Kategori: %s", data.kategori)

                b.btnSimpanFavorit.setOnClickListener {
                    val rawId = data.id.ifEmpty { "warga_${data.latitude}_${data.longitude}" }
                    val idFavorit = rawId.replace(Regex("[.#$\\[\\]/]"), "_")

                    val fav = WisataFavorit(
                        id = idFavorit,
                        nama = data.nama_spot,
                        kategori = data.kategori,
                        alamat = data.deskripsi,
                        latitude = data.latitude,
                        longitude = data.longitude,
                        sumber = "Warga"
                    )
                    firebaseRepo.addToFavorites(fav) { success ->
                        if (isAdded && success) {
                            Toast.makeText(requireContext(), "Berhasil simpan favorit", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}