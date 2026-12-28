package ru.netology.nmedia.fragment

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ru.netology.nmedia.databinding.FragmentFeedBinding
import ru.netology.nmedia.databinding.FragmentNewPostBinding
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.util.AndroidUtils
import ru.netology.nmedia.util.StringArg
import ru.netology.nmedia.viewmodel.PostViewModel

class NewPostFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val binding = FragmentNewPostBinding.inflate(inflater, container, false)
        AndroidUtils.showKeyboard(binding.edit)

        val viewModel: PostViewModel by viewModels(::requireParentFragment)

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            val text = binding.edit.text?.toString().orEmpty()
            val isCreatingNew = (viewModel.edited.value?.id ?: 0L) == 0L
            if (isCreatingNew) {
                viewModel.setDraftPost(text)
            }
            findNavController().navigateUp()
        }

        Log.d("------1Flow", "-----")
        arguments?.textArg?.let { binding.edit.setText(it) }
        //arguments?.textArg?.let(binding.edit::setText)
        //arguments?.postId?.let { val postId = it }
        Log.d("------2Flow", "-----")
        val postId = requireArguments().getLong("postId", -1L)
        if (postId != -1L) {
            val post = viewModel.data.value?.find { it.id == postId }
            binding.edit.setText(post?.content)
            Log.d("postIdFlow", "save id=$postId")
        } else {
            val draftText = viewModel.draftPost.value.orEmpty()
            val initialText =
                requireActivity().intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            val textToShow = when {
                draftText.isNotBlank() -> draftText
                initialText.isNotBlank() -> initialText
                else -> ""
            }
            if (textToShow.isNotBlank()) {
                binding.edit.setText(textToShow)
                binding.edit.setSelection(binding.edit.text?.length ?: 0)
                requireActivity().intent.removeExtra(Intent.EXTRA_TEXT)
            } else {
                binding.edit.setText("")
            }
        }

        binding.ok.setOnClickListener {
            Log.d("OkFlow", "save id=${binding.edit.id}")
            if (!binding.edit.text.isNullOrBlank()) {
                viewModel.save(id = postId, text = binding.edit.text.toString())
            }
            findNavController().navigateUp()
        }
        return binding.root
    }

    companion object {
        var Bundle.textArg by StringArg
    }
}