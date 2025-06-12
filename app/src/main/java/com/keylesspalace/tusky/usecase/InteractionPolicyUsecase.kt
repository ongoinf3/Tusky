package com.keylesspalace.tusky.usecase

import at.connyduck.calladapter.networkresult.NetworkResult
import at.connyduck.calladapter.networkresult.fold
import com.keylesspalace.tusky.entity.InteractionPolicies
import com.keylesspalace.tusky.network.MastodonApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import retrofit2.HttpException

class InteractionPolicyUsecase @Inject constructor(
    private val api: MastodonApi
) {
    private val _state: MutableStateFlow<InteractionPolicyState> = MutableStateFlow(InteractionPolicyState.Loading)
    val state: StateFlow<InteractionPolicyState> = _state.asStateFlow()

    suspend fun getInteractionPolicies() {
        _state.value.let { state ->
            if (state is InteractionPolicyState.Loaded) {
                _state.value = state.copy(refreshing = true)
            } else {
                _state.value = InteractionPolicyState.Loading
            }
        }

        api.interactionPolicies().fold(
            { policies ->
                _state.value = InteractionPolicyState.Loaded(refreshing = false, policies = policies)
            },
            { t ->
                if (t is HttpException && t.code() == 404) {
                    _state.value = InteractionPolicyState.Unsupported
                } else {
                    _state.value = InteractionPolicyState.Error(t)
                }
            }
        )
    }

    suspend fun updatePolicy(
        visibilityType: String,
        interactionType: String,
        newValue: String
    ): NetworkResult<InteractionPolicies> {
        // TODO
        return NetworkResult.failure(IllegalStateException("Stub"))
    }
}

sealed interface InteractionPolicyState {
    data object Loading : InteractionPolicyState
    data object Unsupported : InteractionPolicyState
    data class Error(val throwable: Throwable) : InteractionPolicyState
    data class Loaded(
        val refreshing: Boolean,
        val policies: InteractionPolicies
    ) : InteractionPolicyState
}
