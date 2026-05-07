package com.example.job3locatitonapp
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.job3locatitonapp.Repo.UserRepository
import com.example.job3locatitonapp.ViewModel.MyProfileViewModel
import com.example.job3locatitonapp.databinding.ActivityMyProfileBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority


class MyProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyProfileBinding
    private val repo = UserRepository()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val viewModel by viewModels<MyProfileViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyProfileViewModel(repo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val uid = intent.getStringExtra("uid") ?: return
        val email = intent.getStringExtra("email") ?: ""

        binding.email.text = email

        // Initial fetch
        fetchCurrentLocation(uid)

        binding.btnUpdateUsername.setOnClickListener {
            val newName = binding.edtUsername.text.toString().trim()
            if (newName.isEmpty()) {
                Toast.makeText(this, "Enter username", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.updateUsername(uid, newName) { success ->
                if (success) {
                    fetchCurrentLocation(uid) // Refresh location on save
                    Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.loadUser(uid)

        viewModel.user.observe(this) { user ->
            user?.let {
                binding.edtUsername.setText(it.username)
                // Correctly mapping the Lat/Lng to the TextViews
                binding.tvMyProfileLat.text = "Lat: ${it.latitude ?: 0.0}"
                binding.tvMyProfileLng.text = "Lng: ${it.longitude ?: 0.0}"
            }
        }
    }

    private fun fetchCurrentLocation(uid: String) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1001
            )
            return
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    Log.d("LOCATION_FIX", "Found: ${location.latitude}, ${location.longitude}")
                    viewModel.updateLocation(uid, location.latitude, location.longitude)
                } else {
                    Log.e("LOCATION_FIX", "Location is null - check Emulator GPS settings")
                }
            }
    }

    // Handles the result after the user clicks "Allow" on the permission dialog
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            val uid = intent.getStringExtra("uid") ?: return
            fetchCurrentLocation(uid)
        }
    }
}
