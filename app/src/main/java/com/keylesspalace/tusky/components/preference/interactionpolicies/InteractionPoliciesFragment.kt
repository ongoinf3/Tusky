/* Copyright 2024 Tusky contributors
 *
 * This file is a part of Tusky.
 *
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * Tusky is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Tusky; if not,
 * see <http://www.gnu.org/licenses>. */

package com.keylesspalace.tusky.components.preference.interactionpolicies

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.databinding.FragmentInteractionPoliciesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InteractionPoliciesFragment : Fragment() {

    val viewModel: InteractionPoliciesViewModel by activityViewModels()

    private var _binding: FragmentInteractionPoliciesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInteractionPoliciesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = InteractionPoliciesPagerAdapter(this)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.interaction_policies_public)
                1 -> getString(R.string.interaction_policies_unlisted)
                2 -> getString(R.string.interaction_policies_followers_only)
                else -> ""
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): InteractionPoliciesFragment {
            return InteractionPoliciesFragment()
        }
    }
}

class InteractionPoliciesPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> InteractionPoliciesTabFragment.newInstance("public")
            1 -> InteractionPoliciesTabFragment.newInstance("unlisted")
            2 -> InteractionPoliciesTabFragment.newInstance("private")
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}
