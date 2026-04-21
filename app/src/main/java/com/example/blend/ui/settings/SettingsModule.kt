package com.example.blend.ui.settings

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.example.blend.R
import com.example.blend.data.firebase.AuthService
import com.example.blend.data.model.User
import com.example.blend.databinding.FragmentSettingsBinding
import com.example.blend.mock.MockData
import com.example.blend.repository.SettingsRepository
import com.example.blend.repository.UserRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    val done = MutableLiveData(false)
    val user = MutableLiveData<User?>(null)
    private val repo = SettingsRepository()
    private val userRepository = UserRepository()

    fun loadProfile() {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch { user.postValue(userRepository.getUser(uid)) }
    }

    fun saveProfile(username: String, bio: String) {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userRepository.updateProfile(uid, username, bio)
            done.postValue(true)
        }
    }

    fun connectMockSpotify() {
        val uid = AuthService.auth.currentUser?.uid ?: return
        val pick = MockData.tracks.shuffled().take(5)
        viewModelScope.launch {
            repo.connectMockSpotify(uid, pick)
            done.postValue(true)
        }
    }

    fun disconnectSpotify() {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repo.disconnectMockSpotify(uid)
            done.postValue(true)
        }
    }
}

class SettingsFragment : Fragment(R.layout.fragment_settings) {
    private val vm: SettingsViewModel by viewModels()
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        val b = FragmentSettingsBinding.bind(view)
        vm.user.observe(viewLifecycleOwner) {
            b.etUsername.setText(it?.username.orEmpty())
            b.etBio.setText(it?.bio.orEmpty())
        }
        vm.done.observe(viewLifecycleOwner) {
            if (it) Snackbar.make(b.root, "Updated", Snackbar.LENGTH_SHORT).show()
        }
        b.btnSave.setOnClickListener {
            vm.saveProfile(
                b.etUsername.text?.toString().orEmpty().trim(),
                b.etBio.text?.toString().orEmpty().trim()
            )
        }
        b.btnConnectSpotify.setOnClickListener { vm.connectMockSpotify() }
        b.btnDisconnectSpotify.setOnClickListener { vm.disconnectSpotify() }
        b.btnLogout.setOnClickListener {
            AuthService.auth.signOut()
            findNavController().navigate(R.id.loginFragment)
        }
        vm.loadProfile()
    }
}
