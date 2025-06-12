package com.keylesspalace.tusky.components.preference.interactionpolicies

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceFragmentCompat
import com.keylesspalace.tusky.entity.InteractionPolicies
import com.keylesspalace.tusky.settings.makePreferenceScreen
import com.keylesspalace.tusky.usecase.InteractionPolicyState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class InteractionPoliciesTabFragment : PreferenceFragmentCompat() {

    val viewModel: InteractionPoliciesViewModel by activityViewModels()

    private var visibilityType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        visibilityType = arguments?.getString(ARG_VISIBILITY_TYPE)
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        makePreferenceScreen {
            // TODO
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                if (state is InteractionPolicyState.Loaded) {
                    updatePreferences(state.policies)
                }
            }
        }
    }

    private fun updatePreferences(policies: InteractionPolicies) {
        // TODO
    }

    companion object {
        private const val ARG_VISIBILITY_TYPE = "visibility_type"

        fun newInstance(visibilityType: String): InteractionPoliciesTabFragment {
            val args = Bundle().apply {
                putString(ARG_VISIBILITY_TYPE, visibilityType)
            }
            return InteractionPoliciesTabFragment().apply { arguments = args }
        }
    }
}
