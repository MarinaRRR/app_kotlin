package ru.netology.nmedia.dao

import androidx.lifecycle.LiveData
import ru.netology.nmedia.dto.Post

interface PostDao {
    //fun getAll(): LiveData<List<Post>>
    fun getAll(): List<Post>
    fun likeById(id: Long)
    fun shareById(id: Long)
    fun removeById(id: Long)
    //fun save(post: Post)
    fun save(post: Post): Post
    //fun edit(post: Post)
}
