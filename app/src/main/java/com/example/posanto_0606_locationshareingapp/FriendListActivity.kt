package com.example.posanto_0606_locationshareingapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.posanto_0606_locationshareingapp.Adapter.UserAdapter
import com.example.posanto_0606_locationshareingapp.Model.AppUsers
import com.example.posanto_0606_locationshareingapp.ViewModel.FriendListViewModel
import com.example.posanto_0606_locationshareingapp.databinding.ActivityFriendListBinding
import com.example.posanto_0606_locationshareingapp.repo.UserRepository



class FriendListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendListBinding
    private val viewModel by viewModels<FriendListViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FriendListViewModel(UserRepository()) as T
            }
        }
    }

    private val userList = ArrayList<AppUsers>()
    private var isMenuOpen = false

    // Permission request code
    private val LOCATION_PERMISSION_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFriendListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check location permission after login/register
        checkLocationPermission()

        binding.userRecycler.layoutManager = LinearLayoutManager(this)

        viewModel.fetchUsers()
        setupMenu()

        viewModel.usersList.observe(this) { list ->
            userList.clear()
            userList.addAll(list)
            binding.userRecycler.adapter = UserAdapter(userList) { selectedUser ->
                val intent = Intent(this, MapsActivity::class.java)
                intent.putExtra("uid", selectedUser.userId)
                startActivity(intent)
            }
        }
    }

    private fun setupMenu() {
        binding.fabMain.setOnClickListener { if (isMenuOpen) closeMenu() else openMenu() }

        binding.fabProfile.setOnClickListener {
            val uid = UserRepository().getCurrentUserId() ?: return@setOnClickListener
            val email = UserRepository().getCurrentUserEmail() ?: ""
            startActivity(Intent(this, MyProfileActivity::class.java).apply {
                putExtra("uid", uid)
                putExtra("email", email)
            })
            closeMenu()
        }

        binding.fabShowMap.setOnClickListener {
            startActivity(Intent(this, MapsActivity::class.java).apply { putExtra("showAll", true) })
            closeMenu()
        }

        binding.fabLogout.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(this, AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    private fun openMenu() {
        binding.fabProfile.visibility = View.VISIBLE
        binding.fabShowMap.visibility = View.VISIBLE
        binding.fabLogout.visibility = View.VISIBLE
        isMenuOpen = true
    }

    private fun closeMenu() {
        binding.fabProfile.visibility = View.GONE
        binding.fabShowMap.visibility = View.GONE
        binding.fabLogout.visibility = View.GONE
        isMenuOpen = false
    }

    //Location Permission

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            onLocationPermissionGranted()
        }
    }

    private fun onLocationPermissionGranted() {
        Toast.makeText(this, "Location permission granted!", Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onLocationPermissionGranted()
            } else {
                Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
