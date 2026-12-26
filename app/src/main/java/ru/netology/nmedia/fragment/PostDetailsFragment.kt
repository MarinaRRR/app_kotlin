package ru.netology.nmedia.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ru.netology.nmedia.R
import ru.netology.nmedia.adapter.OnInteractionListener
import ru.netology.nmedia.adapter.PostsAdapter
import ru.netology.nmedia.databinding.FragmentFeedBinding
import ru.netology.nmedia.databinding.FragmentPostDetailsBinding
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.viewmodel.PostViewModel
import kotlin.math.floor

class PostDetailsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val binding = FragmentPostDetailsBinding.inflate(inflater, container, false)

        val viewModel: PostViewModel by viewModels(::requireParentFragment)

        val postId = requireArguments().getLong("postId", -1L)

        viewModel.data.observe(viewLifecycleOwner) { posts ->
            val post = posts.find { it.id == postId }
            if (post == null) {
                findNavController().navigateUp()
                return@observe
            }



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
                    viewModel.likeById(post.id)
                }
                share.setOnClickListener {
                    viewModel.shareById(post.id)
                    val intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, post.content)
                    }
                    val chooser = Intent.createChooser(intent, getString(R.string.chooser_share_post))
                    startActivity(chooser)
                }
                menu.setOnClickListener {
                    PopupMenu(it.context, it).apply {
                        inflate(R.menu.menu_post)
                        setOnMenuItemClickListener { item ->
                            when (item.itemId) {
                                R.id.edit -> {
                                    findNavController().navigate(R.id.action_postDetailsFragment_to_newPostFragment,
                                        Bundle().apply {
                                            putLong("postId", post.id)
                                        })
                                    true
                                }
                                R.id.remove -> {
                                    viewModel.removeById(post.id)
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
            }
        }

        return binding.root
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