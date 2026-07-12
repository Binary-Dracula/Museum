package com.school.museum

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.school.museum.data.local.MuseumEntity
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RouteGuideFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_route_guide, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val routeView = view.findViewById<TextView>(R.id.routeContentText)
        val visitorInfoView = view.findViewById<TextView>(R.id.visitorInfoText)
        val museumTitle = view.findViewById<TextView>(R.id.routeMuseumTitle)

        viewLifecycleOwner.lifecycleScope.launch {
            val museum = withContext(Dispatchers.IO) {
                val museumId = MMKV.defaultMMKV().decodeInt(AppConstants.KEY_CURRENT_MUSEUM_ID, 1)
                (requireActivity().application as App).database.museumDao().getMuseumById(museumId)
            }
            render(museumTitle, routeView, visitorInfoView, museum)
        }
    }

    private fun render(
        titleView: TextView,
        routeView: TextView,
        visitorInfoView: TextView,
        museum: MuseumEntity?
    ) {
        if (museum == null) {
            titleView.text = getString(R.string.home_no_museum_selected)
            routeView.text = getString(R.string.home_no_museum_hint)
            visitorInfoView.text = ""
            return
        }
        titleView.text = museum.name
        routeView.text = museum.recommendedRoute
        visitorInfoView.text = museum.visitorInfo
    }
}
