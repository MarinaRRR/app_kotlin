package ru.netology.nmedia.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.CardPostBinding
import ru.netology.nmedia.dto.Post
import kotlin.math.floor

interface OnInteractionListener {
    fun like(post: Post)
    fun edit(post: Post)
    fun share(post: Post)
    fun remove(post: Post)
    fun onOpen(post: Post) {}
}

class PostsAdapter(
    private val onInteractionListener: OnInteractionListener
) : ListAdapter<Post, PostViewHolder>(PostDiffCallback) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = CardPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding, onInteractionListener)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position)
        holder.bind(post)
    }
}

class PostViewHolder(
    private val binding: CardPostBinding,
    private val onInteractionListener: OnInteractionListener
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(post: Post) {
        binding.apply {
            avatar.setImageResource(R.drawable.ic_netology_48dp)
            author.text = post.author
            published.text = post.published
            content.text = post.content
            like?.text = toKString(post.likes)
            share?.text = toKString(post.share)
            view?.text = toKString(post.view)
            like.isChecked = post.likedByMe
            like.setOnClickListener{
                onInteractionListener.like(post)
            }
            share.setOnClickListener {
                onInteractionListener.share(post)
            }
            menu.setOnClickListener {
                PopupMenu(it.context, it).apply {
                    inflate(R.menu.menu_post)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.edit -> {
                                onInteractionListener.edit(post)
                                true
                            }
                            R.id.remove -> {
                                onInteractionListener.remove(post)
                                true
                            }
                            else -> false
                        }
                    }
                }.show()
            }
            post.video?.let { url ->
                videoGroup.visibility = View.VISIBLE
                videoContainer.setOnClickListener {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    root.context.startActivity(intent)
                }
            } ?: run {
                videoGroup.visibility = View.GONE
                videoContainer.setOnClickListener(null)
            }
            content.setOnClickListener {
                onInteractionListener.onOpen(post)
            }
            avatar.setOnClickListener {
                onInteractionListener.onOpen(post)
            }

        }
    }

    fun toKString(value: Int): String {
        val k = value / 1000.0
        if (k in 1.0..<10.0) {
            var s = (floor(k * 10) / 10).toString()
            s = s.dropLastWhile { it == '0' }.dropLastWhile { it == '.' }
            return "${s}K"
        }  else if(k >= 10) {
            return "${(value / 1000)}K"
        } else {
            return value.toString()
        }
    }
}

object PostDiffCallback : DiffUtil.ItemCallback<Post>() {

    override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem == newItem
    }

}