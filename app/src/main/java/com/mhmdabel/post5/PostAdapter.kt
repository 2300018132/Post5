package com.mhmdabel.post5

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mhmdabel.post5.databinding.ItemPostBinding



class PostAdapter(

    private val onMenuClick: (post: Post) -> Unit
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    inner class PostViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {


        fun bind(post: Post) {
            binding.tvPostUsername.text = post.username
            binding.tvPostCaption.text = post.caption


            if (post.imageUri.isNotEmpty()) {
                binding.ivPostImage.setImageURI(Uri.parse(post.imageUri))
            }

            val avatar = DUMMY_AVATARS.find { it.name.equals(post.username, ignoreCase = true) }

            if (avatar != null) {
                binding.ivPostAvatar.setImageResource(avatar.imageResId)
            } else {
                binding.ivPostAvatar.setImageResource(R.mipmap.ic_launcher)
            }
            binding.ivPostMenu.setOnClickListener {
                onMenuClick(post)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
    override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem == newItem
    }
}