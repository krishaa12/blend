package com.example.blend.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.blend.R
import com.example.blend.data.firebase.AuthService
import com.example.blend.data.model.Comment
import com.example.blend.databinding.FragmentPostDetailBinding
import com.example.blend.databinding.ItemCommentBinding
import com.example.blend.repository.PostRepository
import com.example.blend.repository.UserRepository
import kotlinx.coroutines.launch

class PostDetailViewModel : ViewModel() {
    val comments = MutableLiveData<List<Comment>>(emptyList())
    private val postRepository = PostRepository()
    private val userRepository = UserRepository()

    fun loadComments(postId: String) {
        viewModelScope.launch { comments.postValue(postRepository.getComments(postId)) }
    }

    fun addComment(postId: String, content: String, onDone: () -> Unit) {
        val uid = AuthService.auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val username = userRepository.getUser(uid)?.username ?: "blend_user"
            postRepository.addComment(postId, content, username)
            loadComments(postId)
            onDone()
        }
    }
}

class PostDetailFragment : Fragment(R.layout.fragment_post_detail) {
    private val vm: PostDetailViewModel by viewModels()
    private val args: PostDetailFragmentArgs by navArgs()
    override fun onViewCreated(view: android.view.View, savedInstanceState: android.os.Bundle?) {
        val b = FragmentPostDetailBinding.bind(view)
        b.rvComments.layoutManager = LinearLayoutManager(requireContext())
        val adapter = CommentAdapter()
        b.rvComments.adapter = adapter
        vm.comments.observe(viewLifecycleOwner) { adapter.submit(it) }
        b.btnSend.setOnClickListener {
            val content = b.etComment.text?.toString().orEmpty().trim()
            if (content.isNotBlank()) {
                vm.addComment(args.postId, content) { b.etComment.setText("") }
            }
        }
        vm.loadComments(args.postId)
    }
}

class CommentAdapter : RecyclerView.Adapter<CommentAdapter.VH>() {
    private val items = mutableListOf<Comment>()
    fun submit(list: List<Comment>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    inner class VH(private val b: ItemCommentBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(c: Comment) {
            b.tvUsername.text = c.username
            b.tvContent.text = c.content
        }
    }
}
