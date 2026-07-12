package com.school.museum

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class IntroductionPageFragment : Fragment() {

    private var pageTitle: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            pageTitle = it.getString(ARG_PAGE_TITLE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_introduction_page, container, false)
        val textView: TextView = view.findViewById(R.id.page_content_text)
        textView.text = pageTitle
        return view
    }

    companion object {
        private const val ARG_PAGE_TITLE = "page_title"

        @JvmStatic
        fun newInstance(pageTitle: String) =
            IntroductionPageFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PAGE_TITLE, pageTitle)
                }
            }
    }
}
