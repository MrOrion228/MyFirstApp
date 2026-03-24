package ru.alifanov.myfirstapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import ru.alifanov.myfirstapp.adapter.OnPostInteractionListener
import ru.alifanov.myfirstapp.adapter.PostsAdapter
import ru.alifanov.myfirstapp.databinding.ActivityMainBinding
import ru.alifanov.myfirstapp.dto.Post
import ru.alifanov.myfirstapp.viewmodel.PostViewModel
import ru.alifanov.myfirstapp.activity.EditPostActivity  // ДОБАВЬТЕ ЭТУ СТРОКУ

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: PostViewModel by viewModels()

    // ID поста, который редактируется (0 = новый пост)
    private var editingPostId: Long = 0L

    // Регистрируем ActivityResult для получения текста из EditPostActivity
    private val editPostLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val text = result.data?.getStringExtra(Intent.EXTRA_TEXT)
            if (!text.isNullOrBlank()) {
                if (editingPostId != 0L) {
                    // Редактирование существующего поста
                    viewModel.saveEditedPost(editingPostId, text)
                    editingPostId = 0L
                } else {
                    // Создание нового поста
                    viewModel.changeContent(text)
                    viewModel.save()
                }
                binding.content.text.clear()
                binding.cancelGroup.visibility = View.GONE
                hideKeyboard(binding.content)
            }
        }
    }

    private val interactionListener = object : OnPostInteractionListener {

        override fun onLike(post: Post) {
            viewModel.likeById(post.id)
        }

        override fun onShare(post: Post) {
            // Создаем Intent для отправки текста
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, post.content)
                type = "text/plain"
            }

            // Создаем Chooser с заголовком
            val chooserIntent = Intent.createChooser(shareIntent, getString(R.string.share_post_via))
            startActivity(chooserIntent)

            // Увеличиваем счетчик репостов
            viewModel.shareById(post.id)
        }

        override fun onEdit(post: Post) {
            editingPostId = post.id
            // Запускаем EditPostActivity с текстом для редактирования
            val intent = Intent(this@MainActivity, EditPostActivity::class.java).apply {
                putExtra(Intent.EXTRA_TEXT, post.content)
            }
            editPostLauncher.launch(intent)
        }

        override fun onRemove(post: Post) {
            viewModel.removeById(post.id)
            Toast.makeText(this@MainActivity, "Пост удален", Toast.LENGTH_SHORT).show()
        }

        override fun onAvatarClick(post: Post) {
            Toast.makeText(this@MainActivity, "Профиль: ${post.author}", Toast.LENGTH_SHORT).show()
            viewModel.increaseViews(post.id)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = PostsAdapter(interactionListener)
        binding.list.adapter = adapter

        viewModel.data.observe(this) { posts ->
            adapter.submitList(posts)
        }

        // Обработка ввода текста
        binding.content.addTextChangedListener { text ->
            viewModel.changeContent(text.toString())
        }

        // Кнопка сохранения
        binding.save.setOnClickListener {
            val text = binding.content.text.toString()
            if (text.isBlank()) {
                Toast.makeText(this, "Введите текст поста", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (editingPostId != 0L) {
                viewModel.saveEditedPost(editingPostId, text)
                editingPostId = 0L
            } else {
                viewModel.changeContent(text)
                viewModel.save()
            }

            binding.content.text.clear()
            binding.cancelGroup.visibility = View.GONE
            hideKeyboard(binding.content)
        }

        // Кнопка отмены
        binding.cancel.setOnClickListener {
            editingPostId = 0L
            binding.content.text.clear()
            binding.cancelGroup.visibility = View.GONE
            hideKeyboard(binding.content)
            viewModel.cancelEdit()
        }

        // Кнопка FAB для создания нового поста
        binding.fab.setOnClickListener {
            editingPostId = 0L
            val intent = Intent(this, EditPostActivity::class.java)
            editPostLauncher.launch(intent)  // Убрали input =
        }
    }

    private fun hideKeyboard(view: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun showKeyboard(view: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }
}