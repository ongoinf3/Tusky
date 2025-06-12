/* Copyright 2024 Tusky Contributors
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

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import at.connyduck.calladapter.networkresult.onFailure
import com.keylesspalace.tusky.usecase.InteractionPolicyState
import com.keylesspalace.tusky.usecase.InteractionPolicyUsecase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

@HiltViewModel
class InteractionPoliciesViewModel @Inject constructor(
    private val usecase: InteractionPolicyUsecase
) : ViewModel() {

    val state: StateFlow<InteractionPolicyState> = usecase.state

    private val _error = MutableSharedFlow<Throwable>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val error: SharedFlow<Throwable> = _error.asSharedFlow()

    init {
        loadPolicies()
    }

    fun loadPolicies() {
        viewModelScope.launch {
            usecase.getInteractionPolicies()
        }
    }

    fun resetToDefault() {
        // TODO
    }

    fun updatePolicy(
        visibilityType: String,
        interactionType: String,
        newValue: String
    ) {
        viewModelScope.launch {
            usecase.updatePolicy(
                visibilityType = visibilityType,
                interactionType = interactionType,
                newValue = newValue
            ).onFailure { error ->
                Log.w(TAG, "failed to update interaction policy", error)
                _error.emit(error)
            }
        }
    }

    companion object {
        private const val TAG = "InteractionPoliciesViewModel"
    }
}
