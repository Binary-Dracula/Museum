package com.school.museum

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DraftsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_drafts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.draftsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        loadHistory(recyclerView)
    }

    override fun onResume() {
        super.onResume()
        view?.findViewById<RecyclerView>(R.id.draftsRecyclerView)?.let { loadHistory(it) }
    }

    private fun loadHistory(recyclerView: RecyclerView) {
        viewLifecycleOwner.lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                val database = (requireActivity().application as App).database
                database.recognitionHistoryDao().getAll().map { record ->
                    val messages = database.chatMessageDao().getByHistoryId(record.id)
                    ConversationHistoryItem(
                        record = record,
                        messageCount = messages.size,
                        preview = messages.lastOrNull()?.content ?: record.guideText,
                        lastActivityAt = messages.lastOrNull()?.createdAt ?: record.createdAt
                    )
                }.sortedByDescending { it.lastActivityAt }
            }
            recyclerView.adapter = DraftsAdapter(items)
        }
    }
}
