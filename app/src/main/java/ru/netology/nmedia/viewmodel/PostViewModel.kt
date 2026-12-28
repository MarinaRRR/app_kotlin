package ru.netology.nmedia.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ru.netology.nmedia.db.AppDb
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.repository.PostRepository
import ru.netology.nmedia.repository.PostRepositoryFileImpl
import ru.netology.nmedia.repository.PostRepositoryInMemoryImpl
import ru.netology.nmedia.repository.PostRepositorySQLiteImpl
import kotlin.math.log

private val empty = Post(
    id = 0,
    author = "",
    content = "",
    published = "",
    likes = 0,
    share = 0,
    view = 0,
    likedByMe = false
)

class PostViewModel(application: Application) : AndroidViewModel(application) {

    //private val repository: PostRepository = PostRepositoryInMemoryImpl(application)
    //private val repository: PostRepository = PostRepositoryFileImpl(application)
    private val repository: PostRepository = PostRepositorySQLiteImpl(
        AppDb.getInstance(application).postDao
    )
    val data = repository.getAll()
    val edited = MutableLiveData(empty)

    fun save(id: Long = -1L, text: String){
        Log.d("ViewModelFlow", "save id=$id")
        edited.value?.let{
            val content = text.trim()
            if((content != it.content))
                if (id == -1L || id == 0L) {
                    repository.save(it.copy(content = content)) // id = 0 → вставка
                } else {
                    repository.edit(Post(id = id, content = content)) // обновление
                }
        }
        edited.value = empty
    }

    fun edit(post: Post){
        edited.value = post
    }

    fun close(){
        edited.value = empty
    }

    fun likeById(id: Long) = repository.likeById(id)
    fun shareById(id: Long) = repository.shareById(id)
    fun removeById(id: Long) = repository.removeById(id)

    val draftPost = MutableLiveData("")
    fun setDraftPost(text: String){
        draftPost.value = text
    }
    fun clearDraftPost(){
        draftPost.value = ""
    }
}