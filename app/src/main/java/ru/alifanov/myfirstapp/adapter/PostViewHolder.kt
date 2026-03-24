package ru.alifanov.myfirstapp.adapter

import android.content.Context
import android.util.Log
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ru.alifanov.myfirstapp.R
import ru.alifanov.myfirstapp.databinding.ItemVideoBinding
import ru.alifanov.myfirstapp.dto.Post
import java.text.DecimalFormat

class PostViewHolder(
    itemView: View,
    private val listener: OnPostInteractionListener
) : RecyclerView.ViewHolder(itemView) {

    // Инициализация всех View
    private val avatar: ImageView = itemView.findViewById(R.id.avatar)
    private val author: TextView = itemView.findViewById(R.id.author)
    private val published: TextView = itemView.findViewById(R.id.published)
    private val content: TextView = itemView.findViewById(R.id.content)
    private val menu: ImageView = itemView.findViewById(R.id.menu)
    private val videoContainer: ViewGroup = itemView.findViewById(R.id.videoContainer)

    // Кнопки и счётчики
    private val likeContainer: View = itemView.findViewById(R.id.like)
    private val likeIcon: ImageView = itemView.findViewById(R.id.like)
    private val likeCount: TextView = itemView.findViewById(R.id.like_count)

    private val shareContainer: View = itemView.findViewById(R.id.share)
    private val shareCount: TextView = itemView.findViewById(R.id.share_count)

    private val viewsCount: TextView = itemView.findViewById(R.id.views_count)

    fun bind(post: Post) {
        author.text = post.author
        published.text = post.published
        content.text = post.content

        // Устанавливаем счётчики
        likeCount.text = formatCount(post.likes)
        shareCount.text = formatCount(post.shares)
        viewsCount.text = formatCount(post.views)

        // Устанавливаем иконку лайка
        if (post.likedByMe) {
            likeIcon.setImageResource(R.drawable.ic_like_filled)
            likeIcon.setColorFilter(ContextCompat.getColor(itemView.context, R.color.purple_500))
        } else {
            likeIcon.setImageResource(R.drawable.favorite)
            likeIcon.setColorFilter(ContextCompat.getColor(itemView.context, R.color.purple_500))
        }

        // Обработка видео
        if (post.video.isNullOrBlank()) {
            // Если видео нет, скрываем контейнер
            videoContainer.visibility = View.GONE
        } else {
            // Если видео есть, показываем контейнер
            videoContainer.visibility = View.VISIBLE
            videoContainer.removeAllViews()

            // Инфлейтим layout видео
            val videoBinding = ItemVideoBinding.inflate(
                LayoutInflater.from(itemView.context),
                videoContainer,
                true
            )

            // Устанавливаем текст видео (можно показать короткую ссылку)
            videoBinding.videoUrl.text = post.video

            // Обработка клика на весь блок видео
            videoContainer.setOnClickListener {
                openVideo(post.video!!)
            }
        }

        // Обработчики кликов
        likeContainer.setOnClickListener { listener.onLike(post) }
        shareContainer.setOnClickListener { listener.onShare(post) }
        avatar.setOnClickListener { listener.onAvatarClick(post) }

        // Кнопка меню
        menu.setOnClickListener { view ->
            showPopupMenu(view, post)
        }
    }

    private fun openVideo(videoUrl: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))
        val packageManager = itemView.context.packageManager
        val activities = packageManager.queryIntentActivities(intent, 0)

        Log.d("VideoIntent", "queryIntentActivities: $activities")

        val resolveInfo = intent.resolveActivity(packageManager)
        Log.d("VideoIntent", "resolveActivity: $resolveInfo")

    }


    private fun showPopupMenu(anchor: View, post: Post) {
        PopupMenu(anchor.context, anchor).apply {
            inflate(R.menu.post_menu)
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.edit -> {
                        listener.onEdit(post)
                        true
                    }
                    R.id.remove -> {
                        listener.onRemove(post)
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }

    private fun formatCount(count: Int): String {
        return when {
            count >= 1_000_000 -> {
                val millions = count / 1_000_000.0
                if (millions % 1.0 == 0.0) {
                    "${millions.toInt()}M"
                } else {
                    DecimalFormat("#.#").format(millions) + "M"
                }
            }
            count >= 1_000 -> {
                val thousands = count / 1000.0
                if (thousands % 1.0 == 0.0) {
                    "${thousands.toInt()}K"
                } else {
                    DecimalFormat("#.#").format(thousands) + "K"
                }
            }
            else -> count.toString()
        }
    }
}