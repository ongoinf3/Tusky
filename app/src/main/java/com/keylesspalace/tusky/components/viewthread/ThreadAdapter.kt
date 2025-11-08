/* Copyright 2021 Tusky Contributors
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

package com.keylesspalace.tusky.components.viewthread

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.keylesspalace.tusky.adapter.FilteredStatusViewHolder
import com.keylesspalace.tusky.adapter.StatusBaseViewHolder
import com.keylesspalace.tusky.components.instanceinfo.InstanceInfoRepository
import com.keylesspalace.tusky.databinding.ItemStatusFilteredBinding
import com.keylesspalace.tusky.db.AccountManager
import com.keylesspalace.tusky.interfaces.StatusActionListener
import com.keylesspalace.tusky.ui.TuskyTheme
import com.keylesspalace.tusky.ui.statuscomponents.DetailedStatus
import com.keylesspalace.tusky.ui.statuscomponents.Status
import com.keylesspalace.tusky.ui.tuskyColors
import com.keylesspalace.tusky.util.StatusDisplayOptions
import com.keylesspalace.tusky.viewdata.StatusViewData

class ThreadAdapter(
    private val statusDisplayOptions: StatusDisplayOptions,
    private val statusActionListener: StatusActionListener<StatusViewData.Concrete>,
    private val instanceInfoRepository: InstanceInfoRepository,
    private val accountManager: AccountManager
) : ListAdapter<StatusViewData.Concrete, RecyclerView.ViewHolder>(ThreadDifferCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_STATUS ->
                ComposeViewHolder(ComposeView(parent.context))
            VIEW_TYPE_STATUS_FILTERED ->
                FilteredStatusViewHolder(
                    ItemStatusFilteredBinding.inflate(inflater, parent, false),
                    statusActionListener
                )
            else -> error("Unknown item type: $viewType")
        }
    }

    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, position: Int) {
        onBindViewHolder(viewHolder, position, emptyList())
    }

    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, position: Int, payloads: List<Any>) {
        val viewData = getItem(position)
        if (viewData.isFilterWarn) {
            (viewHolder as FilteredStatusViewHolder<StatusViewData.Concrete>).bind(viewData)
        } else if (viewData.isDetailed) {
            val holder = viewHolder as ComposeViewHolder
            holder.composeView.setContent {
                TuskyTheme {
                    val lineColor = tuskyColors.backgroundAccent
                    val avatarMargin = with(LocalDensity.current) { 14.dp.toPx() }
                    val lineThickness = with(LocalDensity.current) { 4.dp.toPx() }
                    val avatarSize = with(LocalDensity.current) { 48.dp.toPx() }
                    DetailedStatus(
                        statusViewData = viewData,
                        listener = statusActionListener,
                        translationEnabled = instanceInfoRepository.cachedInstanceInfoOrFallback.translationEnabled == true,
                        accounts = accountManager.accounts,
                        modifier = Modifier.drawBehind {
                            val itemAbove = if (position == 0) null else getItem(position - 1)
                            if (itemAbove != null && viewData.status.inReplyToId == itemAbove.id) {
                                drawLine(
                                    color = lineColor,
                                    start = Offset(avatarMargin + avatarSize / 2, 0f),
                                    end = Offset(avatarMargin + avatarSize / 2, avatarMargin),
                                    strokeWidth = lineThickness
                                )
                            }
                        }
                    )
                }
            }
        } else {
            val holder = viewHolder as ComposeViewHolder
            holder.composeView.setContent {
                TuskyTheme {
                    val lineColor = tuskyColors.backgroundAccent
                    val avatarMargin = with(LocalDensity.current) { 14.dp.toPx() }
                    val lineThickness = with(LocalDensity.current) { 4.dp.toPx() }
                    val avatarSize = with(LocalDensity.current) { 48.dp.toPx() }
                    Status(
                        viewData = viewData,
                        listener = statusActionListener,
                        showStatusInfo = false,
                        translationEnabled = instanceInfoRepository.cachedInstanceInfoOrFallback.translationEnabled == true,
                        accounts = accountManager.accounts,
                        modifier = Modifier.drawBehind {
                            val itemAbove = if (position == 0) null else getItem(position - 1)
                            val itemBelow = if (position >= itemCount - 1) null else getItem(position + 1)
                            if (itemAbove != null && viewData.status.inReplyToId == itemAbove.id) {
                                drawLine(
                                    color = lineColor,
                                    start = Offset(avatarMargin + avatarSize / 2, 0f),
                                    end = Offset(avatarMargin + avatarSize / 2, avatarMargin),
                                    strokeWidth = lineThickness
                                )
                            }
                            if (itemBelow != null && itemBelow.status.inReplyToId == viewData.id) {
                                drawLine(
                                    color = lineColor,
                                    start = Offset(avatarMargin + avatarSize / 2, avatarMargin + avatarSize),
                                    end = Offset(avatarMargin + avatarSize / 2, size.height),
                                    strokeWidth = lineThickness
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        val viewData = getItem(position)
        return if (viewData.isFilterWarn) {
            VIEW_TYPE_STATUS_FILTERED
        } else {
            VIEW_TYPE_STATUS
        }
    }

    companion object {
        private const val VIEW_TYPE_STATUS = 0
        private const val VIEW_TYPE_STATUS_FILTERED = 1

        val ThreadDifferCallback = object : DiffUtil.ItemCallback<StatusViewData.Concrete>() {
            override fun areItemsTheSame(
                oldItem: StatusViewData.Concrete,
                newItem: StatusViewData.Concrete
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: StatusViewData.Concrete,
                newItem: StatusViewData.Concrete
            ): Boolean {
                return false // Items are different always. It allows to refresh timestamp on every view holder update
            }

            override fun getChangePayload(
                oldItem: StatusViewData.Concrete,
                newItem: StatusViewData.Concrete
            ): Any? {
                return if (oldItem == newItem) {
                    // If items are equal - update timestamp only
                    StatusBaseViewHolder.Key.KEY_CREATED
                } else {
                    // If items are different - update the whole view holder
                    null
                }
            }
        }
    }
    class ComposeViewHolder(
        val composeView: ComposeView
    ) : RecyclerView.ViewHolder(composeView)
}
