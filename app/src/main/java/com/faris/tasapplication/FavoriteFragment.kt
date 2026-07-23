package com.faris.tasapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.faris.tasapplication.databinding.FragmentFavoriteBinding

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: FavoriteAdapter
    private val firebaseRepo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = FavoriteAdapter(
            onDeleteClick = { id -> 
                firebaseRepo.removeFromFavorites(id) { success ->
                    if (success) Toast.makeText(context, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.recyclerView.adapter = adapter

        firebaseRepo.getAllFavorites { list ->
            _binding?.let { b ->
                if (list.isEmpty()) {
                    b.tvEmpty.visibility = View.VISIBLE
                    b.recyclerView.visibility = View.GONE
                } else {
                    b.tvEmpty.visibility = View.GONE
                    b.recyclerView.visibility = View.VISIBLE
                    adapter.submitList(list)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}