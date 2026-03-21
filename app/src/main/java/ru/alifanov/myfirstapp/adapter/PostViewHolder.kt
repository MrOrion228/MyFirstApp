package ru.alifanov.myfirstapp.adapter

import android.view.View
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ru.alifanov.myfirstapp.R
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

    private val likeContainer: View = itemView.findViewById(R.id.like_container)
    private val likeIcon: ImageView = itemView.findViewById(R.id.like_icon)
    private val likeCount: TextView = itemView.findViewById(R.id.like_count)

    private val shareContainer: View = itemView.findViewById(R.id.share_container)
    private val shareCount: TextView = itemView.findViewById(R.id.share_count)

    private val viewsCount: TextView = itemView.findViewById(R.id.views_count)

    fun bind(post: Post) {
        // Установка текста
        author.text = post.author
        published.text = post.published
        content.text = post.content

        // Установка счетчиков
        likeCount.text = formatCount(post.likes)
        shareCount.text = formatCount(post.shares)
        viewsCount.text = formatCount(post.views)

        // Настройка цвета лайка (иконка и текст)
        val likeColor = if (post.likedByMe) {
            ContextCompat.getColor(itemView.context, R.color.purple_500)
        } else {
            ContextCompat.getColor(itemView.context, R.color.gray_600)
        }
        likeIcon.setColorFilter(likeColor)
        likeCount.setTextColor(likeColor)

        // Обработчики кликов
        likeContainer.setOnClickListener {
            listener.onLike(post)
        }

        shareContainer.setOnClickListener {
            listener.onShare(post)
        }

        avatar.setOnClickListener {
            listener.onAvatarClick(post)
        }

        menu.setOnClickListener { view ->
            showPopupMenu(view, post)
        }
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