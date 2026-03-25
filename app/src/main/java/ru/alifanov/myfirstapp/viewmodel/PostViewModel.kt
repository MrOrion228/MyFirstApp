package ru.alifanov.myfirstapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import ru.alifanov.myfirstapp.dto.Post
import ru.alifanov.myfirstapp.repository.PostRepository
import ru.alifanov.myfirstapp.repository.PostRepositoryFileImpl

class PostViewModel(application: Application) : AndroidViewModel(application) {

    // Используем файловую реализацию с передачей контекста приложения
    private val repository: PostRepository = PostRepositoryFileImpl(application)

    // Данные из репозитория
    val data: LiveData<List<Post>> = repository.getAll()

    private val empty = Post(
        id = 0,
        author = "",
        authorId = 0,
        content = "",
        published = "",
        likedByMe = false,
        likes = 0,
        shares = 0,
        views = 0,
        video = null
    )

    private val _edited = MutableLiveData(empty)
    val edited: LiveData<Post> = _edited

    private val _editingMode = MutableLiveData(false)
    val editingMode: LiveData<Boolean> = _editingMode

    fun likeById(id: Long) = repository.likeById(id)
    fun shareById(id: Long) = repository.shareById(id)
    fun increaseViews(id: Long) = repository.increaseViews(id)
    fun removeById(id: Long) = repository.removeById(id)

    fun save() {
        _edited.value?.let { post ->
            if (post.content.isNotBlank()) {
                repository.save(post)
            }
        }
        _edited.value = empty
        _editingMode.value = false
    }

    fun saveEditedPost(postId: Long, newContent: String) {
        // Получаем текущий список постов из репозитория
        val currentPosts = data.value
        val updatedPost = currentPosts?.find { it.id == postId }?.copy(content = newContent)
        if (updatedPost != null) {
            repository.save(updatedPost)
        }
    }

    fun edit(post: Post) {
        _edited.value = post
        _editingMode.value = true
    }

    fun changeContent(content: String) {
        val text = content.trim()
        _edited.value?.let { post ->
            if (post.content != text) {
                _edited.value = post.copy(content = text)
            }
        }
    }

    fun cancelEdit() {
        _edited.value = empty
        _editingMode.value = false
    }
}