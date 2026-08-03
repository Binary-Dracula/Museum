package com.school.museum

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.school.museum.data.local.ChatMessageEntity
import com.school.museum.data.local.ChatMessageRole
import com.school.museum.data.local.ChatMessageType
import java.io.File

sealed interface ChatTimelineItem {
    val stableId: Long

    data class Message(val value: ChatMessageEntity) : ChatTimelineItem {
        override val stableId: Long = value.id
    }

    data class Typing(override val stableId: Long, val text: String) : ChatTimelineItem
}

class ChatMessageAdapter(
    private val onListen: (ChatMessageEntity) -> Unit,
    private val onWatchVideo: (String) -> Unit,
    private val onRetryVideo: () -> Unit
) : ListAdapter<ChatTimelineItem, RecyclerView.ViewHolder>(DiffCallback) {

    private var speakingMessageId: Long? = null

    init {
        setHasStableIds(true)
    }

    fun setSpeakingMessage(messageId: Long?) {
        val oldId = speakingMessageId
        speakingMessageId = messageId
        currentList.forEachIndexed { index, item ->
            if (item.stableId == oldId || item.stableId == messageId) notifyItemChanged(index)
        }
    }

    override fun getItemId(position: Int): Long = getItem(position).stableId

    override fun getItemViewType(position: Int): Int = when (val item = getItem(position)) {
        is ChatTimelineItem.Typing -> VIEW_TYPING
        is ChatTimelineItem.Message -> when {
            item.value.type == ChatMessageType.IMAGE -> VIEW_IMAGE
            item.value.type == ChatMessageType.VIDEO -> VIEW_VIDEO
            item.value.type == ChatMessageType.ERROR -> VIEW_ERROR
            item.value.role == ChatMessageRole.USER -> VIEW_USER_TEXT
            else -> VIEW_ASSISTANT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layout = when (viewType) {
            VIEW_IMAGE -> R.layout.item_chat_image
            VIEW_VIDEO -> R.layout.item_chat_video
            VIEW_ERROR -> R.layout.item_chat_error
            VIEW_USER_TEXT -> R.layout.item_chat_user_text
            VIEW_TYPING -> R.layout.item_chat_typing
            else -> R.layout.item_chat_assistant
        }
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return when (viewType) {
            VIEW_IMAGE -> ImageHolder(view)
            VIEW_VIDEO -> VideoHolder(view)
            VIEW_ERROR -> ErrorHolder(view)
            VIEW_USER_TEXT -> UserTextHolder(view)
            VIEW_TYPING -> TypingHolder(view)
            else -> AssistantHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is ChatTimelineItem.Typing -> (holder as TypingHolder).bind(item)
            is ChatTimelineItem.Message -> when (holder) {
                is ImageHolder -> holder.bind(item.value)
                is VideoHolder -> holder.bind(item.value)
                is ErrorHolder -> holder.bind(item.value)
                is UserTextHolder -> holder.bind(item.value)
                is AssistantHolder -> holder.bind(item.value, speakingMessageId == item.value.id)
            }
        }
    }

    private inner class AssistantHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val label: TextView = view.findViewById(R.id.chat_message_label)
        private val bubble: LinearLayout = view.findViewById(R.id.chat_assistant_bubble)
        private val text: TextView = view.findViewById(R.id.chat_message_text)
        private val listen: Button = view.findViewById(R.id.chat_listen_button)

        fun bind(message: ChatMessageEntity, isSpeaking: Boolean) {
            label.setText(
                when (message.type) {
                    ChatMessageType.RECOGNITION -> R.string.chat_ai_identification
                    ChatMessageType.SOURCE -> R.string.chat_ai_sources
                    ChatMessageType.RECOMMENDATION -> R.string.chat_ai_recommendation
                    else -> R.string.chat_ai_guide
                }
            )
            bubble.setBackgroundResource(
                if (message.type == ChatMessageType.SOURCE) {
                    R.drawable.chat_source_background
                } else {
                    R.drawable.chat_assistant_background
                }
            )
            text.text = message.content
            val canListen = message.type == ChatMessageType.GUIDE ||
                message.type == ChatMessageType.TEXT ||
                message.type == ChatMessageType.RECOGNITION ||
                message.type == ChatMessageType.RECOMMENDATION
            listen.visibility = if (canListen) View.VISIBLE else View.GONE
            listen.setText(if (isSpeaking) R.string.chat_stop else R.string.chat_listen)
            listen.setOnClickListener { onListen(message) }
        }
    }

    private class UserTextHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val text: TextView = view.findViewById(R.id.chat_user_text)
        fun bind(message: ChatMessageEntity) {
            text.text = message.content
        }
    }

    private class ImageHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image: ImageView = view.findViewById(R.id.chat_image)
        private val caption: TextView = view.findViewById(R.id.chat_image_caption)
        fun bind(message: ChatMessageEntity) {
            caption.text = message.content
            Glide.with(itemView)
                .load(message.mediaUri?.let(Uri::parse))
                .fitCenter()
                .into(image)
        }
    }

    private inner class VideoHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val thumbnail: ImageView = view.findViewById(R.id.chat_video_thumbnail)
        private val text: TextView = view.findViewById(R.id.chat_video_text)
        private val watch: Button = view.findViewById(R.id.chat_watch_video_button)
        fun bind(message: ChatMessageEntity) {
            val path = message.mediaUri.orEmpty()
            text.text = message.content
            Glide.with(itemView).load(File(path)).centerCrop().into(thumbnail)
            val click = View.OnClickListener { if (path.isNotBlank()) onWatchVideo(path) }
            thumbnail.setOnClickListener(click)
            watch.setOnClickListener(click)
        }
    }

    private inner class ErrorHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val text: TextView = view.findViewById(R.id.chat_error_text)
        private val retry: Button = view.findViewById(R.id.chat_retry_video_button)
        fun bind(message: ChatMessageEntity) {
            text.text = message.content
            val isVideoFailure = message.content.startsWith("Video generation failed", ignoreCase = true)
            retry.visibility = if (isVideoFailure) View.VISIBLE else View.GONE
            retry.setOnClickListener { onRetryVideo() }
        }
    }

    private class TypingHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val text: TextView = view.findViewById(R.id.chat_typing_text)
        fun bind(item: ChatTimelineItem.Typing) {
            text.text = item.text
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<ChatTimelineItem>() {
        override fun areItemsTheSame(oldItem: ChatTimelineItem, newItem: ChatTimelineItem): Boolean =
            oldItem.stableId == newItem.stableId

        override fun areContentsTheSame(oldItem: ChatTimelineItem, newItem: ChatTimelineItem): Boolean =
            oldItem == newItem
    }

    private companion object {
        const val VIEW_ASSISTANT = 1
        const val VIEW_USER_TEXT = 2
        const val VIEW_IMAGE = 3
        const val VIEW_VIDEO = 4
        const val VIEW_TYPING = 5
        const val VIEW_ERROR = 6
    }
}
