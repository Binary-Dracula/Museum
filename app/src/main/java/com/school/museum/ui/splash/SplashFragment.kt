package com.school.museum.ui.splash

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.school.museum.core.appContainer
import com.school.museum.databinding.FragmentSplashBinding
import com.school.museum.ui.auth.LoginActivity
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {
    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SplashViewModel by viewModels {
        SplashViewModelFactory(requireContext().appContainer.startupRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.retryButton.setOnClickListener {
            viewModel.start()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect(::render)
                }
                launch {
                    viewModel.navigation.collect { destination ->
                        if (destination == SplashNavigation.LOGIN) {
                            startActivity(Intent(requireContext(), LoginActivity::class.java))
                            requireActivity().finish()
                        }
                    }
                }
            }
        }

        viewModel.start()
    }

    private fun render(state: SplashUiState) {
        when (state) {
            SplashUiState.Loading -> {
                binding.loadingIndicator.visibility = View.VISIBLE
                binding.loadingText.visibility = View.VISIBLE
                binding.errorGroup.visibility = View.GONE
            }

            SplashUiState.Ready -> {
                binding.loadingIndicator.visibility = View.VISIBLE
                binding.loadingText.visibility = View.VISIBLE
                binding.errorGroup.visibility = View.GONE
            }

            is SplashUiState.Error -> {
                binding.loadingIndicator.visibility = View.GONE
                binding.loadingText.visibility = View.GONE
                binding.errorGroup.visibility = View.VISIBLE
                binding.errorMessage.text = state.message
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
