package com.example.blend.ui.feed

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
import com.bumptech.glide.Glide
import com.example.blend.R
import com.example.blend.data.firebase.AuthService
import com.example.blend.data.model.Post
import com.example.blend.databinding.FragmentFeedBinding
import com.example.blend.databinding.ItemPostBinding
import com.example.blend.repository.FollowRepository
import com.example.blend.repository.PostRepository
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {
    val posts = MutableLiveData<List<Post>>(emptyList())
    private val postRepository = PostRepository()
    private val followRepository = FollowRepository()

    fun loadFeed() {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val ids = followRepository.getFollowingIds(uid)
            posts.postValue(postRepository.getFeedPosts(ids))
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            postRepository.toggleLike(postId)
            loadFeed()
        }
    }
}

class FeedFragment : Fragment(R.layout.fragment_feed) {
    private val vm: FeedViewModel by viewModels()
    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        _binding = FragmentFeedBinding.bind(view)
        binding.rvPosts.layoutManager = LinearLayoutManager(requireContext())
        val adapter = PostAdapter(
            onPostTap = { findNavController().navigate(FeedFragmentDirections.actionFeedToPostDetail(it.id)) },
            onLikeTap = { vm.toggleLike(it.id) }
        )
        binding.rvPosts.adapter = adapter
        vm.posts.observe(viewLifecycleOwner) { adapter.submit(it) }
        vm.loadFeed()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

class PostAdapter(
    private val onPostTap: (Post) -> Unit,
    private val onLikeTap: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.VH>() {
    private val items = mutableListOf<Post>()
    fun submit(list: List<Post>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    inner class VH(private val b: ItemPostBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(p: Post) {
            b.tvUsername.text = p.username
            b.tvCaption.text = p.caption
            b.tvTrack.text = "♪ ${p.trackName} - ${p.artistName}"
            b.tvLikes.text = p.likesCount.toString()
            b.tvComments.text = p.commentsCount.toString()
            Glide.with(b.ivAlbum).load(p.albumArtUrl).into(b.ivAlbum)
            b.root.setOnClickListener { onPostTap(p) }
            b.btnLike.setOnClickListener { onLikeTap(p) }
        }
    }
}
