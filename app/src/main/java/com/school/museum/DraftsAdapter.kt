package com.school.museum

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.school.museum.data.local.RecognitionHistoryEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConversationHistoryItem(
    val record: RecognitionHistoryEntity,
    val messageCount: Int,
    val preview: String,
    val lastActivityAt: Long
)

class DraftsAdapter(
    private val items: List<ConversationHistoryItem>,
    private val onItemClick: (ConversationHistoryItem) -> Unit = {}
) : RecyclerView.Adapter<DraftsAdapter.Holder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_draft, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        holder.bind(item)
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size

    class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.historyTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.historySubtitle)
        private val meta: TextView = itemView.findViewById(R.id.historyMeta)

        fun bind(item: ConversationHistoryItem) {
            val record = item.record
            title.text = record.artworkName
            subtitle.text = item.preview
            val date = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(item.lastActivityAt))
            val status = when (record.pipelineStatus) {
                "COMPLETED" -> "Video ready"
                "VIDEO_FAILED" -> "Video retry needed"
                else -> "Guide ready"
            }
            val messageLabel = when (item.messageCount) {
                0 -> "Legacy guide"
                1 -> "1 message"
                else -> "${item.messageCount} messages"
            }
            meta.text = "$date · $messageLabel · $status"
        }
    }
}
