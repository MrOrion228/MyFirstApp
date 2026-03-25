package ru.alifanov.myfirstapp.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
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

    private val avatar: ImageView = itemView.findViewById(R.id.avatar)
    private val author: TextView = itemView.findViewById(R.id.author)
    private val published: TextView = itemView.findViewById(R.id.published)
    private val content: TextView = itemView.findViewById(R.id.content)
    private val menu: ImageView = itemView.findViewById(R.id.menu)
    private val videoContainer: ViewGroup = itemView.findViewById(R.id.videoContainer)

    // Кнопка лайка — ImageButton (в разметке так)
    private val like: ImageButton = itemView.findViewById(R.id.like)
    private val likeCount: TextView = itemView.findViewById(R.id.like_count)
    private val share: View = itemView.findViewById(R.id.share)
    private val shareCount: TextView = itemView.findViewById(R.id.share_count)
    private val viewsCount: TextView = itemView.findViewById(R.id.views_count)

    fun bind(post: Post) {
        author.text = post.author
        published.text = post.published
        content.text = post.content

        likeCount.text = formatCount(post.likes)
        shareCount.text = formatCount(post.shares)
        viewsCount.text = formatCount(post.views)

        // Устанавливаем иконку лайка (ImageButton)
        like.apply {
            setImageResource(
                if (post.likedByMe) R.drawable.ic_like_filled else R.drawable.favorite
            )
            setColorFilter(ContextCompat.getColor(itemView.context, R.color.purple_500))
        }

        // Видео-блок
        if (post.video.isNullOrBlank()) {
            videoContainer.visibility = View.GONE
            videoContainer.removeAllViews()
        } else {
            videoContainer.visibility = View.VISIBLE
            videoContainer.removeAllViews()
            val videoBinding = ItemVideoBinding.inflate(
                LayoutInflater.from(itemView.context),
                videoContainer,
                true
            )
            videoBinding.videoUrl.text = post.video
            videoContainer.setOnClickListener {
                openVideo(post.video!!)
            }
        }

        // Клик на всю карточку
        itemView.setOnClickListener {
            listener.onPostClick(post)
        }

        // Обработчики с остановкой всплытия
        like.setOnClickListener { view ->
            listener.onLike(post)
            view.stopPropagation()
        }

        share.setOnClickListener { view ->
            listener.onShare(post)
            view.stopPropagation()
        }

        avatar.setOnClickListener { view ->
            listener.onAvatarClick(post)
            view.stopPropagation()
        }

        menu.setOnClickListener { view ->
            showPopupMenu(view, post)
            view.stopPropagation()
        }
    }

    private fun openVideo(videoUrl: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))
            if (intent.resolveActivity(itemView.context.packageManager) != null) {
                itemView.context.startActivity(intent)
            } else {
                Toast.makeText(itemView.context, "Нет приложения для открытия видео", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(itemView.context, "Не удалось открыть видео", Toast.LENGTH_SHORT).show()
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
                if (millions % 1.0 == 0.0) "${millions.toInt()}M"
                else DecimalFormat("#.#").format(millions) + "M"
            }
            count >= 1_000 -> {
                val thousands = count / 1000.0
                if (thousands % 1.0 == 0.0) "${thousands.toInt()}K"
                else DecimalFormat("#.#").format(thousands) + "K"
            }
            else -> count.toString()
        }
    }

    private fun View.stopPropagation() {
        isClickable = true
        setOnClickListener { }
    }
}