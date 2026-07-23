package com.faris.tasapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.faris.tasapplication.databinding.FragmentAddSpotBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddSpotFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentAddSpotBinding? = null
    private val binding get() = _binding!!

    private lateinit var mMap: GoogleMap
    private var selectedLat: Double = -7.3305
    private var selectedLng: Double = 110.5084

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddSpotBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.mini_map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        arguments?.let {
            selectedLat = it.getDouble("lat", -7.3305)
            selectedLng = it.getDouble("lng", 110.5084)
        }

        updateCoordinateText()

        binding.btnKirim.setOnClickListener {
            if (validateInput()) {
                val selectedKategoriId = binding.rgKategori.checkedRadioButtonId
                val radioButton = view.findViewById<RadioButton>(selectedKategoriId)
                val kategori = radioButton?.text.toString()

                val spot = WisataWarga(
                    nama_spot = binding.etNama.text.toString(),
                    kategori = kategori,
                    deskripsi = binding.etDeskripsi.text.toString(),
                    latitude = selectedLat,
                    longitude = selectedLng,
                    ditambahkan_pada = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                )

                FirebaseRepository().addSpot(spot) { success ->
                    if (isAdded && success) {
                        Toast.makeText(requireContext(), "Spot berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        (activity as? MainActivity)?.navigateToTab(R.id.nav_explore)
                    }
                }
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        val startLocation = LatLng(selectedLat, selectedLng)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(startLocation, 15f))

        mMap.setOnCameraMoveListener {
            val center = mMap.cameraPosition.target
            selectedLat = center.latitude
            selectedLng = center.longitude
            updateCoordinateText()
        }
    }

    private fun updateCoordinateText() {
        _binding?.tvKoordinat?.text = String.format(Locale.getDefault(), "Koordinat terpilih: %.6f, %.6f", selectedLat, selectedLng)
    }

    private fun validateInput(): Boolean {
        if (binding.etNama.text.isBlank()) {
            binding.etNama.error = "Nama spot wajib diisi"
            return false
        }
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}