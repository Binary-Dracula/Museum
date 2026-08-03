package com.school.museum

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : AppCompatActivity() {

    private lateinit var backButton: ImageButton
    private lateinit var emptyTextView: TextView
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var startScanButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        backButton = findViewById(R.id.back_button)
        emptyTextView = findViewById(R.id.history_empty)
        historyRecyclerView = findViewById(R.id.history_recycler_view)
        startScanButton = findViewById(R.id.history_start_scan)

        backButton.setOnClickListener { finish() }
        startScanButton.setOnClickListener {
            startActivity(Intent(this, ScanningActivity::class.java))
        }

        historyRecyclerView.layoutManager = LinearLayoutManager(this)
        loadHistory()
    }

    override fun onResume() {
        super.onResume()
        if (::historyRecyclerView.isInitialized) loadHistory()
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                val database = (application as App).database
                database.recognitionHistoryDao().getAll().map { record ->
                    val messages = database.chatMessageDao().getByHistoryId(record.id)
                    ConversationHistoryItem(
                        record = record,
                        messageCount = messages.size,
                        preview = messages.lastOrNull { message ->
                            message.type == com.school.museum.data.local.ChatMessageType.TEXT ||
                                message.type == com.school.museum.data.local.ChatMessageType.GUIDE ||
                                message.type == com.school.museum.data.local.ChatMessageType.RECOGNITION
                        }?.content ?: record.guideText,
                        lastActivityAt = messages.lastOrNull()?.createdAt ?: record.createdAt
                    )
                }.sortedByDescending { it.lastActivityAt }
            }
            emptyTextView.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            historyRecyclerView.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
            historyRecyclerView.adapter = DraftsAdapter(items) { item ->
                startActivity(Intent(this@HistoryActivity, IntroductionActivity::class.java).apply {
                    putExtra(IntroductionActivity.EXTRA_HISTORY_ID, item.record.id)
                })
            }
        }
    }
}
