package com.example.blend.ui.create

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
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
import com.example.blend.data.model.Post
import com.example.blend.databinding.FragmentCreatePostBinding
import com.example.blend.databinding.ItemTrackResultBinding
import com.example.blend.mock.MockData
import com.example.blend.mock.MockTrack
import com.example.blend.repository.PostRepository
import com.example.blend.repository.UserRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class CreatePostViewModel : ViewModel() {
    val results = MutableLiveData(MockData.tracks)
    val selected = MutableLiveData<MockTrack?>(null)
    private val repo = PostRepository()
    private val userRepository = UserRepository()

    fun search(query: String) {
        results.value = MockData.tracks.filter {
            it.trackName.contains(query, true) || it.artistName.contains(query, true)
        }
    }

    fun post(caption: String, onDone: () -> Unit) {
        val uid = AuthService.auth.currentUser?.uid ?: return
        val track = selected.value ?: return
        viewModelScope.launch {
            val username = userRepository.getUser(uid)?.username ?: "blend_user"
            repo.createPost(
                Post(
                    userId = uid,
                    username = username,
                    trackId = track.id,
                    trackName = track.trackName,
                    artistName = track.artistName,
                    albumArtUrl = track.albumArtUrl,
                    caption = caption
                )
            )
            onDone()
        }
    }
}

class CreatePostFragment : Fragment(R.layout.fragment_create_post) {
    private val vm: CreatePostViewModel by viewModels()
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        val b = FragmentCreatePostBinding.bind(view)
        b.rvTracks.layoutManager = LinearLayoutManager(requireContext())
        val adapter = TrackResultAdapter { vm.selected.value = it }
        b.rvTracks.adapter = adapter
        b.etSearch.addTextChangedListener { vm.search(it?.toString().orEmpty()) }
        vm.results.observe(viewLifecycleOwner) { adapter.submit(it) }
        b.btnPost.setOnClickListener {
            if (vm.selected.value == null) {
                Snackbar.make(b.root, "Select a track first", Snackbar.LENGTH_SHORT).show()
            } else {
                vm.post(b.etCaption.text?.toString().orEmpty()) {
                    findNavController().navigate(R.id.feedFragment)
                }
            }
        }
    }
}

class TrackResultAdapter(private val onTap: (MockTrack) -> Unit) : RecyclerView.Adapter<TrackResultAdapter.VH>() {
    private val items = mutableListOf<MockTrack>()
    fun submit(list: List<MockTrack>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemTrackResultBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    inner class VH(private val b: ItemTrackResultBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(t: MockTrack) {
            b.tvTrackName.text = t.trackName
            b.tvArtist.text = t.artistName
            b.root.setOnClickListener { onTap(t) }
        }
    }
}
