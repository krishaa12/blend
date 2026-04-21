package com.example.blend.ui.explore

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.blend.R
import com.example.blend.data.firebase.AuthService
import com.example.blend.data.model.User
import com.example.blend.databinding.FragmentExploreBinding
import com.example.blend.databinding.ItemUserCardBinding
import com.example.blend.repository.UserRepository
import com.example.blend.util.BlendScoreCalculator
import kotlinx.coroutines.launch

class ExploreViewModel : ViewModel() {
    val users = MutableLiveData<List<User>>(emptyList())
    private val userRepository = UserRepository()

    fun loadUsers() {
        val currentUid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val me = userRepository.getUser(currentUid) ?: return@launch
            val sorted = userRepository.getAllUsersExcluding(currentUid)
                .sortedByDescending { BlendScoreCalculator.calculate(me, it) ?: -1 }
            users.postValue(sorted)
        }
    }
}

class ExploreFragment : Fragment(R.layout.fragment_explore) {
    private val vm: ExploreViewModel by viewModels()
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        val binding = FragmentExploreBinding.bind(view)
        binding.rvUsers.layoutManager = LinearLayoutManager(requireContext())
        val adapter = UserCardAdapter { user ->
            findNavController().navigate(ExploreFragmentDirections.actionExploreToOtherProfile(user.id))
        }
        binding.rvUsers.adapter = adapter
        vm.users.observe(viewLifecycleOwner) { adapter.submit(it) }
        vm.loadUsers()
    }
}

class UserCardAdapter(private val onTap: (User) -> Unit) : RecyclerView.Adapter<UserCardAdapter.VH>() {
    private val items = mutableListOf<User>()
    fun submit(list: List<User>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemUserCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    inner class VH(private val b: ItemUserCardBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(u: User) {
            b.tvUsername.text = u.username
            b.tvBio.text = u.bio
            b.btnViewProfile.setOnClickListener { onTap(u) }
        }
    }
}
