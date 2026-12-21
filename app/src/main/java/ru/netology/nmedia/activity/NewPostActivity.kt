package ru.netology.nmedia.activity

import android.R.attr.text
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContract
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.ActivityNewPostBinding
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.util.AndroidUtils

class NewPostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityNewPostBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        val currentText = intent.getStringExtra(KEY_CURRENT_TEXT).orEmpty()
        val editingId = intent.getLongExtra(EXTRA_ID, -1L)
        binding.edit.setText(currentText)

        AndroidUtils.showKeyboard(binding.edit)
        binding.ok.setOnClickListener {
            val text = binding.edit.text.toString()

            if (text.isBlank()) {
                setResult(Activity.RESULT_CANCELED)
            } else {
                setResult(RESULT_OK, Intent().apply {
                    putExtra(KEY_POST_TEXT, text)
                    putExtra(EXTRA_ID, editingId)
                })
            }
            finish()
        }
    }

    companion object {
        val KEY_POST_TEXT = "post_text"
        val KEY_CURRENT_TEXT = "current_text"
        val EXTRA_ID = "extra_id"
    }


    data class PostResult(val id: Long, val text: String)

    object NewPostResultContract : ActivityResultContract<Post?, PostResult?>() {

        override fun createIntent(context: Context, input: Post?): Intent =
            Intent(context, NewPostActivity::class.java).apply {
                input?.let {
                    putExtra(NewPostActivity.EXTRA_ID, it.id)
                    putExtra(NewPostActivity.KEY_CURRENT_TEXT, it.content)
                }
            }

        override fun parseResult(resultCode: Int, intent: Intent?): PostResult? {
            if (resultCode != Activity.RESULT_OK) return null
            val text = intent?.getStringExtra(NewPostActivity.KEY_POST_TEXT) ?: return null
            val id = intent?.getLongExtra(NewPostActivity.EXTRA_ID, -1L) ?: -1L
            return PostResult(id, text)
        }
    }
}