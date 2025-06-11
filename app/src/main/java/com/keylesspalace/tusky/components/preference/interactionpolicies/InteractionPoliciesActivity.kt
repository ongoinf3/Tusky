package com.keylesspalace.tusky.components.preference.interactionpolicies

import android.content.Context
import android.content.Intent
import com.keylesspalace.tusky.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InteractionPoliciesActivity : BaseActivity() {
    // TODO

    companion object {
        fun newIntent(context: Context) = Intent(context, InteractionPoliciesActivity::class.java)
    }
}
