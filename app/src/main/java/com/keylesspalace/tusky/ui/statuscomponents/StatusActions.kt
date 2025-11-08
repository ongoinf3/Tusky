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

package com.keylesspalace.tusky.ui.statuscomponents

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.interfaces.StatusActionListener
import com.keylesspalace.tusky.ui.preferences.LocalAccount
import com.keylesspalace.tusky.viewdata.ConcreteViewData

@Composable
fun <C : ConcreteViewData> statusActions(
    viewData: C,
    listener: StatusActionListener<C>
): List<CustomAccessibilityAction> = buildList {
    val statusViewData = viewData.viewData
    val status = statusViewData.actionable

    if (status.spoilerText.isNotEmpty()) {
        addAction(
            label = if (statusViewData.isExpanded) {
                stringResource(R.string.post_content_warning_show_less)
            } else {
                stringResource(R.string.post_content_warning_show_more)
            },
            action = {
                listener.onExpandedChange(viewData, !statusViewData.isExpanded)
            }
        )
    }

    addAction(
        label = stringResource(R.string.action_reply),
        action = {
            listener.onReply(viewData)
        }
    )

    if (status.isRebloggingAllowed) {
        addAction(
            label = if (status.reblogged) {
                stringResource(R.string.action_unreblog)
            } else {
                stringResource(R.string.action_reblog)
            },
            action = {
                listener.onReblog(viewData, !status.reblogged, null, null, null)
            }
        )
    }

    addAction(
        label = if (status.favourited) {
            stringResource(R.string.action_unfavourite)
        } else {
            stringResource(R.string.action_favourite)
        },
        action = {
            listener.onFavourite(viewData, !status.favourited, null, null)
        }
    )

    addAction(
        label = if (status.bookmarked) {
            stringResource(R.string.action_unbookmark)
        } else {
            stringResource(R.string.action_bookmark)
        },
        action = {
            listener.onBookmark(viewData, !status.bookmarked)
        }
    )

    status.attachments.indices.forEach { index ->
        addAction(
            label = stringResource(R.string.action_open_media_n, index + 1),
            action = {
                listener.onViewMedia(viewData, index, null)
            }
        )
    }

    addAction(
        label = stringResource(R.string.action_view_profile),
        action = {
            listener.onViewAccount(status.account.id)
        }
    )

    if (status.reblog?.account != null) {
        addAction(
            label = stringResource(R.string.action_open_reblogger),
            action = {
                listener.onViewAccount(status.reblog.account.id)
            }
        )
    }

    if (status.reblogsCount > 0) {
        addAction(
            label = stringResource(R.string.action_open_reblogged_by),
            action = {
                listener.onShowReblogs(viewData)
            }
        )
    }

    if (status.favouritesCount > 0) {
        addAction(
            label = stringResource(R.string.action_open_faved_by),
            action = {
                listener.onShowFavs(viewData)
            }
        )
    }

    if (status.account.id == LocalAccount.current?.accountId) {
        addAction(
            label = stringResource(R.string.action_edit),
            action = {
                listener.onEdit(status)
            }
        )
        addAction(
            label = stringResource(R.string.action_delete),
            action = {
                listener.onDelete(viewData)
            }
        )
        addAction(
            label = stringResource(R.string.action_delete_and_redraft),
            action = {
                listener.onRedraft(viewData)
            }
        )
    }
}

private fun MutableList<CustomAccessibilityAction>.addAction(
    label: String,
    action: () -> Unit
) {
    add(
        CustomAccessibilityAction(
            label = label,
            action = {
                action()
                true
            }
        )
    )
}
