package com.example.blend.ui.profile

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.blend.R
import com.example.blend.data.firebase.AuthService
import com.example.blend.data.model.Post
import com.example.blend.data.model.User
import com.example.blend.databinding.FragmentMyProfileBinding
import com.example.blend.databinding.FragmentOtherProfileBinding
import com.example.blend.repository.FollowRepository
import com.example.blend.repository.PostRepository
import com.example.blend.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    val user = MutableLiveData(User())
    val posts = MutableLiveData<List<Post>>(emptyList())
    val following = MutableLiveData(false)
    private val userRepository = UserRepository()
    private val postRepository = PostRepository()
    private val followRepository = FollowRepository()

    fun loadMyProfile() {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userRepository.getUser(uid)?.let { user.postValue(it) }
            posts.postValue(postRepository.getPostsByUser(uid))
        }
    }

    fun loadOtherProfile(targetUid: String) {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            userRepository.getUser(targetUid)?.let { user.postValue(it) }
            posts.postValue(postRepository.getPostsByUser(targetUid))
            following.postValue(followRepository.isFollowing(uid, targetUid))
        }
    }

    fun toggleFollow(targetUid: String) {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            followRepository.toggleFollow(uid, targetUid)
            following.postValue(followRepository.isFollowing(uid, targetUid))
        }
    }
}

class MyProfileFragment : Fragment(R.layout.fragment_my_profile) {
    private val vm: ProfileViewModel by viewModels()
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        val b = FragmentMyProfileBinding.bind(view)
        vm.user.observe(viewLifecycleOwner) {
            b.tvUsername.text = it.username
            b.tvBio.text = it.bio
        }
        vm.loadMyProfile()
    }
}

class OtherProfileFragment : Fragment(R.layout.fragment_other_profile) {
    private val vm: ProfileViewModel by viewModels()
    private val args: OtherProfileFragmentArgs by navArgs()
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        val b = FragmentOtherProfileBinding.bind(view)
        vm.user.observe(viewLifecycleOwner) {
            b.tvUsername.text = it.username
            b.tvBio.text = it.bio
        }
        vm.following.observe(viewLifecycleOwner) {
            b.btnFollow.text = if (it) "Following" else "Follow"
        }
        b.btnFollow.setOnClickListener { vm.toggleFollow(args.targetUserId) }
        b.btnBack.setOnClickListener { findNavController().navigateUp() }
        vm.loadOtherProfile(args.targetUserId)
    }
}
