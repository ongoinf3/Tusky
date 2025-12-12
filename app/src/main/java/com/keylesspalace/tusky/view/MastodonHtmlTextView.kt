/* Copyright 2025 Tusky Contributors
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

package com.keylesspalace.tusky.view

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import com.keylesspalace.tusky.ui.TuskyTheme
import com.keylesspalace.tusky.ui.statuscomponents.StatusText
import com.keylesspalace.tusky.ui.statuscomponents.text.mastodonHtmlText
import com.keylesspalace.tusky.ui.tuskyColors
import com.keylesspalace.tusky.viewdata.ConcreteViewData
import kotlinx.coroutines.flow.MutableStateFlow

class MastodonHtmlTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val data = MutableStateFlow<ConcreteViewData?>(null)

    private var onMentionClick: (userid: String) -> Unit = {}
    private var onHashtagClick: (tag: String) -> Unit = {}
    private var onUrlClick: (url: String) -> Unit = {}
    private var onContentCollapsedChange: (ConcreteViewData, Boolean) -> Unit = { _, _ -> }

    init {
        val composeView = ComposeView(context)
        addView(composeView)

        composeView.setContent {
            val data by data.collectAsState()
            TuskyTheme {
                Column {
                    data?.viewData?.let { status ->
                        var isCollapsed by remember(status.isCollapsed) { mutableStateOf(status.isCollapsed) }

                        StatusText(
                            content = mastodonHtmlText(
                                status = status,
                                onMentionClick = onMentionClick,
                                onHashtagClick = onHashtagClick,
                                onUrlClick = onUrlClick,
                                splitOffTrailingHashtags = false
                            ).first,
                            status = status,
                            isCollapsed = isCollapsed,
                            isExpanded = status.isExpanded,
                            textColor = tuskyColors.primaryTextColor,
                            onContentCollapsedChange = {
                                isCollapsed = !isCollapsed
                                onContentCollapsedChange(data!!, isCollapsed)
                            },
                        )
                    }
                }
            }
        }
    }

    fun setup(
        status: ConcreteViewData,
        onMentionClick: (userid: String) -> Unit,
        onHashtagClick: (tag: String) -> Unit,
        onUrlClick: (url: String) -> Unit,
        onContentCollapsedChange: (ConcreteViewData, Boolean) -> Unit
    ) {
        this.data.value = status.viewData
        this.onMentionClick = onMentionClick
        this.onHashtagClick = onHashtagClick
        this.onUrlClick = onUrlClick
        this.onContentCollapsedChange = onContentCollapsedChange
    }
}
