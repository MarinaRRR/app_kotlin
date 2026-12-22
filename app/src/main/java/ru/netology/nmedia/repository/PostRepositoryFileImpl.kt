package ru.netology.nmedia.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.netology.nmedia.dto.Post

class PostRepositoryFileImpl(private val context: Context) : PostRepository {

    private var posts: List<Post> = getPosts()
        set(value) {
            field = value
            sync()
        }
    private var nextId = getId()

    private val data = MutableLiveData(posts)

    init {
        val file = context.filesDir.resolve(FILENAME)
        if (file.exists()) {
            // если файл есть - читаем
            context.openFileInput(FILENAME).bufferedReader().use {
                posts = gson.fromJson(it, postsType)
                nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
                data.value = posts
            }
        }
    }

    override fun getAll(): LiveData<List<Post>> = data

    override fun save(post: Post) {
        //Log.d("SaveFlow", "save id=$post.id")
        if (post.id == 0L) {
            // TODO: remove hardcoded author & published
            posts = listOf(
                post.copy(
                    id = nextId++,
                    author = "Me",
                    likedByMe = false,
                    published = "now"
                )
            ) + posts
            data.value = posts
            return
        }

        posts = posts.map {
            if (it.id != post.id) it else it.copy(content = post.content, video = post.video)
        }
        data.value = posts
    }

    override fun edit(post: Post) {
        Log.d("EditFlow", "editing id=$post.id")
        posts = posts.map {
            if (it.id != post.id) it else it.copy(content = post.content, video = post.video)
        }
        data.value = posts
    }

    override fun likeById(id: Long) {
        posts = posts.map {
            if (it.id != id) it else it.copy(
                likedByMe = !it.likedByMe,
                likes = if (it.likedByMe) it.likes - 1 else it.likes + 1
            )
        }
        data.value = posts
    }

    override fun shareById(id: Long) {
        posts = posts.map{
            if(it.id != id) it else it.copy(share = it.share + 1)
        }
        data.value = posts
    }

    override fun removeById(id: Long) {
        posts = posts.filter { it.id != id }
        data.value = posts
    }

    private fun getPosts(): List<Post> = context.filesDir.resolve(FILENAME)
        .takeIf { it.exists() }
        ?.inputStream()
        ?.bufferedReader()
        ?.use {
            gson.fromJson(it, postsType)
        } ?: emptyList()

    private fun getId() = (posts.maxByOrNull { it.id}?.id ?: 0L) + 1L

    private fun sync() {
        context.filesDir.resolve(FILENAME)
            .outputStream()
            .bufferedWriter()
            .use {
                it.write(gson.toJson(posts))
            }
    }

    companion object {
        const val FILENAME = "posts.json"

        val gson = Gson()
        val postsType = TypeToken.getParameterized(List::class.java, Post::class.java).type
    }
}