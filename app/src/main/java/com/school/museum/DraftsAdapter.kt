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

class DraftsAdapter(
    private val items: List<RecognitionHistoryEntity>,
    private val onItemClick: (RecognitionHistoryEntity) -> Unit = {}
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

        fun bind(item: RecognitionHistoryEntity) {
            title.text = item.artworkName
            subtitle.text = item.guideText
            val date = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(item.createdAt))
            val status = when (item.pipelineStatus) {
                "COMPLETED" -> "Video ready"
                "VIDEO_FAILED" -> "Video retry needed"
                else -> "Guide ready"
            }
            meta.text = "$date · ${item.expertRole} · ${item.guideStyle} · $status"
        }
    }
}
