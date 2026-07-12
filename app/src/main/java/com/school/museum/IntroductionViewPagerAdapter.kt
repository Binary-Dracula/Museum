package com.school.museum

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

import android.os.Bundle

class IntroductionViewPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val titles: List<String>,
    private val topic: String,
    private val imageUriString: String?
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return titles.size
    }

    override fun createFragment(position: Int): Fragment {
        val bundle = Bundle().apply {
            putString("IMAGE_URI", imageUriString)
            putString("TOPIC", topic)
        }

        return when (position) {
            0 -> AISummaryFragment().apply { arguments = bundle }
            1 -> RouteGuideFragment()
            2 -> DraftsFragment()
            3 -> OtherFragment().apply { arguments = bundle }
            else -> IntroductionPageFragment.newInstance(titles[position])
        }
    }
}
