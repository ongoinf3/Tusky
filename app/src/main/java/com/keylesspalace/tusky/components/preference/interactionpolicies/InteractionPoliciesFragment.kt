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

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.databinding.FragmentInteractionPoliciesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InteractionPoliciesFragment :
    Fragment(),
    MenuProvider {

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
            when (position) {
                0 -> {
                    tab.setIcon(R.drawable.ic_public_24dp)
                    tab.contentDescription = getString(R.string.post_privacy_public)
                }
                1 -> {
                    tab.setIcon(R.drawable.ic_lock_open_24dp)
                    tab.contentDescription = getString(R.string.post_privacy_unlisted)
                }
                2 -> {
                    tab.setIcon(R.drawable.ic_lock_24dp)
                    tab.contentDescription = getString(R.string.post_privacy_followers_only)
                }
                3 -> {
                    tab.setIcon(R.drawable.ic_reblog_direct_24dp)
                    tab.contentDescription = getString(R.string.post_privacy_direct)
                }
            }
        }.attach()

        requireActivity().addMenuProvider(this, viewLifecycleOwner)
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

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.fragment_interaction_policies, menu)
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        return when (menuItem.itemId) {
            R.id.action_reset -> {
                confirmResetToDefault()
                true
            }
            else -> false
        }
    }

    private fun confirmResetToDefault() {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(R.string.interaction_policies_reset_text)
            .setPositiveButton(android.R.string.ok) { _: DialogInterface?, _: Int -> resetToDefault() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun resetToDefault() {
        viewModel.resetToDefault()
    }
}

class InteractionPoliciesPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> InteractionPoliciesTabFragment.newInstance("public")
            1 -> InteractionPoliciesTabFragment.newInstance("unlisted")
            2 -> InteractionPoliciesTabFragment.newInstance("private")
            3 -> InteractionPoliciesTabFragment.newInstance("direct")
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}
