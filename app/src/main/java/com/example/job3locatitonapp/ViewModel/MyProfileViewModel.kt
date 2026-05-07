package com.example.job3locatitonapp.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.job3locatitonapp.AppUsers
import com.example.job3locatitonapp.Repo.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
class MyProfileViewModel(private val repo: UserRepository) : ViewModel() {

    private val _user = MutableLiveData<AppUsers?>()
    val user: LiveData<AppUsers?> get() = _user

    // Access Firestore instance directly or via repo
    private val db = FirebaseFirestore.getInstance()

    fun loadUser(userId: String) {
        repo.getUserById(userId) {
            _user.postValue(it)
        }
    }

    fun updateUsername(userId: String, newName: String, onResult: (Boolean) -> Unit) {
        repo.updateUsername(userId, newName) {
            onResult(it)
        }
    }

    fun updateLocation(uid: String, lat: Double, lng: Double) {
        val updates = hashMapOf<String, Any>(
            "latitude" to lat,
            "longitude" to lng
        )

        db.collection("users").document(uid)
            .update(updates)
            .addOnSuccessListener {
                Log.d("LOCATION_UPDATE", "Success: $lat, $lng")
                loadUser(uid) // Refresh the liveData so the UI updates from 0.0 to real values
            }
            .addOnFailureListener { e ->
                Log.e("LOCATION_UPDATE", "Failed to update Firestore", e)
            }
    }
}