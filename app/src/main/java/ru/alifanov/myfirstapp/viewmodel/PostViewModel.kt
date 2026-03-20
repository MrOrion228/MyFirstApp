package ru.alifanov.myfirstapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ru.alifanov.myfirstapp.dto.Post
import ru.alifanov.myfirstapp.repository.PostRepository
import ru.alifanov.myfirstapp.repository.PostRepositoryInMemoryImpl

class PostViewModel : ViewModel() {

    private val repository: PostRepository = PostRepositoryInMemoryImpl()

    // Пустой пост для создания нового
    private val empty = Post(
        id = 0,
        author = "",
        authorId = 0,
        content = "",
        published = "",
        likedByMe = false,
        likes = 0,
        shares = 0,
        views = 0
    )

    // Список всех постов
    val data: LiveData<List<Post>> = repository.getAll()

    // Редактируемый пост
    private val _edited = MutableLiveData(empty)
    val edited: LiveData<Post> = _edited

    // Флаг, показываем ли панель отмены
    private val _editingMode = MutableLiveData(false)
    val editingMode: LiveData<Boolean> = _editingMode

    fun likeById(id: Long) = repository.likeById(id)

    fun shareById(id: Long) = repository.shareById(id)

    fun increaseViews(id: Long) = repository.increaseViews(id)

    fun removeById(id: Long) = repository.removeById(id)
    fun saveEditedPost(postId: Long, newContent: String) {
        val currentPosts = data.value ?: return
        val existingPost = currentPosts.find { it.id == postId } ?: return

        val updatedPost = existingPost.copy(content = newContent)
        repository.save(updatedPost)
        _edited.value = empty
        _editingMode.value = false
    }


    fun save() {
        _edited.value?.let { post ->
            if (post.content.isNotBlank()) {
                repository.save(post)
            }
        }
        // Сбрасываем режим редактирования
        _edited.value = empty
        _editingMode.value = false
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
