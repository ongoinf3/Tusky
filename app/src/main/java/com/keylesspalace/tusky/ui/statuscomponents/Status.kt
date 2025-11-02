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

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.db.entity.AccountEntity
import com.keylesspalace.tusky.entity.Emoji
import com.keylesspalace.tusky.interfaces.StatusActionListener
import com.keylesspalace.tusky.ui.TuskyButtonSize
import com.keylesspalace.tusky.ui.TuskyOutlinedButton
import com.keylesspalace.tusky.ui.TuskyPreviewTheme
import com.keylesspalace.tusky.ui.TuskyTextButton
import com.keylesspalace.tusky.ui.preferences.LocalAccount
import com.keylesspalace.tusky.ui.preferences.LocalPreferences
import com.keylesspalace.tusky.ui.statuscomponents.fake.fakeStatusViewData
import com.keylesspalace.tusky.ui.statuscomponents.fake.noopListener
import com.keylesspalace.tusky.ui.statuscomponents.text.emojify
import com.keylesspalace.tusky.ui.statuscomponents.text.mastodonHtmlText
import com.keylesspalace.tusky.ui.statuscomponents.text.toAnnotatedString
import com.keylesspalace.tusky.ui.statuscomponents.text.toInlineContent
import com.keylesspalace.tusky.ui.tuskyColors
import com.keylesspalace.tusky.util.localeNameForUntrustedISO639LangCode
import com.keylesspalace.tusky.util.unicodeWrap
import com.keylesspalace.tusky.viewdata.ConcreteViewData
import com.keylesspalace.tusky.viewdata.TranslationViewData

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun <C : ConcreteViewData> Status(
    viewData: C,
    listener: StatusActionListener<C>,
    showStatusInfo: Boolean,
    translationEnabled: Boolean,
    accounts: List<AccountEntity>,
    modifier: Modifier = Modifier
) {
    val statusViewData = viewData.viewData
    val status = statusViewData.actionable

    var isExpanded by remember(statusViewData.isExpanded) { mutableStateOf(statusViewData.isExpanded) }

    val (content, trailingHashTags) = if (isExpanded || status.spoilerText.isEmpty()) {
        mastodonHtmlText(
            status = statusViewData,
            onMentionClick = { accountId -> listener.onViewAccount(accountId) },
            onHashtagClick = { tag -> listener.onViewTag(tag) },
            onUrlClick = { url -> listener.onViewUrl(url) },
            splitOffTrailingHashtags = false
        )
    } else {
        status.mentions.toAnnotatedString(
            onMentionClick = { accountId -> listener.onViewAccount(accountId) }
        ) to emptyList()
    }

    val actions = statusActions(
        viewData = viewData,
        listener = listener,
        isExpanded = isExpanded
    )

    Column(
        modifier
            .clickable {
                listener.onViewThread(viewData)
            }
            .semantics(mergeDescendants = true) {
                customActions = actions
            }
            .padding(top = 8.dp)
    ) {
        if (showStatusInfo) {
            var onClick: (() -> Unit)? = null

            @DrawableRes var icon: Int = -1

            var text: AnnotatedString? = null
            var emojis: List<Emoji> = emptyList()

            val rebloggingStatus = statusViewData.rebloggingStatus

            if (rebloggingStatus != null) {
                onClick = { listener.onViewAccount(rebloggingStatus.account.id) }
                icon = R.drawable.ic_repeat_18dp
                text = stringResource(R.string.post_boosted_format, statusViewData.rebloggingStatus?.account?.name.orEmpty().unicodeWrap())
                    .emojify(statusViewData.rebloggingStatus?.account?.emojis.orEmpty())
                emojis = rebloggingStatus.account.emojis
            } else if (status.isReply) {
                if (statusViewData.repliedToAccount != null && statusViewData.repliedToAccount.id != status.account.id) {
                    onClick = {
                        listener.onViewAccount(statusViewData.repliedToAccount.id)
                    }
                }
                icon = R.drawable.ic_reply_18dp
                text = if (status.account.id == status.inReplyToAccountId) {
                    AnnotatedString(stringResource(R.string.post_replied_self))
                } else if (statusViewData.repliedToAccount != null) {
                    stringResource(R.string.post_replied_format, statusViewData.repliedToAccount.name.unicodeWrap())
                        .emojify(statusViewData.repliedToAccount.emojis)
                } else {
                    AnnotatedString(stringResource(R.string.post_replied))
                }
                emojis = statusViewData.repliedToAccount?.emojis.orEmpty()
            }

            if (text != null && icon != -1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(start = 52.dp)
                        .clearAndSetSemantics {
                            contentDescription = text.toString()
                        }
                        .run {
                            if (onClick != null) {
                                clickable {
                                    onClick()
                                }
                            } else {
                                this
                            }
                        }
                ) {
                    Icon(
                        painter = painterResource(icon),
                        tint = tuskyColors.tertiaryTextColor,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = text,
                        color = tuskyColors.tertiaryTextColor,
                        style = LocalPreferences.current.statusTextStyles.medium,
                        inlineContent = emojis.toInlineContent()
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 6.dp, end = 14.dp)
        ) {
            Avatar(
                url = status.account.avatar,
                staticUrl = status.account.staticAvatar,
                isBot = status.account.bot,
                boostedAvatarUrl = statusViewData.rebloggedAvatar,
                staticBoostedAvatarUrl = statusViewData.staticRebloggedAvatar,
                onOpenProfile = {
                    listener.onViewAccount(status.account.id)
                },
                modifier = Modifier.clearAndSetSemantics {
                    hideFromAccessibility()
                }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val username = stringResource(R.string.post_username_format, status.account.username)

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clearAndSetSemantics {
                                contentDescription = "${status.account.name} $username"
                            }
                            .clickable { },
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = status.account.name.emojify(status.account.emojis),
                            fontWeight = FontWeight.Bold,
                            color = tuskyColors.primaryTextColor,
                            style = LocalPreferences.current.statusTextStyles.medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            inlineContent = status.account.emojis.toInlineContent()
                        )
                        Text(
                            text = username,
                            color = tuskyColors.secondaryTextColor,
                            style = LocalPreferences.current.statusTextStyles.medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Timestamp(
                        date = status.createdAt,
                        isEdited = status.editedAt != null,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                statusViewData.translation?.let { translation ->
                    when (translation) {
                        TranslationViewData.Loading -> {
                            Text(
                                text = stringResource(R.string.label_translating),
                                style = LocalPreferences.current.statusTextStyles.small,
                                color = tuskyColors.tertiaryTextColor,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        is TranslationViewData.Loaded -> {
                            val langName = localeNameForUntrustedISO639LangCode(translation.data.detectedSourceLanguage)

                            Text(
                                text = stringResource(R.string.label_translated, langName, translation.data.provider),
                                style = LocalPreferences.current.statusTextStyles.small,
                                color = tuskyColors.tertiaryTextColor,
                                modifier = Modifier.padding(top = 6.dp)
                            )

                            TuskyTextButton(
                                text = stringResource(R.string.action_show_original),
                                size = TuskyButtonSize.Small,
                                onClick = {
                                    listener.onUntranslate(viewData)
                                }
                            )
                        }
                    }
                }

                if (status.spoilerText.isNotEmpty()) {
                    Text(
                        text = statusViewData.translation?.data?.spoilerText ?: status.spoilerText,
                        color = tuskyColors.primaryTextColor,
                        style = LocalPreferences.current.statusTextStyles.medium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    TuskyOutlinedButton(
                        text = if (isExpanded) {
                            stringResource(R.string.post_content_show_less)
                        } else {
                            stringResource(R.string.post_content_show_more)
                        },
                        onClick = {
                            isExpanded = !isExpanded
                            listener.onExpandedChange(viewData, isExpanded)
                        },
                        size = TuskyButtonSize.Small,
                        modifier = Modifier
                            .widthIn(min = 150.dp)
                            .padding(top = 6.dp)

                    )
                }

                var isCollapsed by remember(statusViewData.isCollapsed) { mutableStateOf(statusViewData.isCollapsed) }

                StatusContent(
                    content = content,
                    status = statusViewData,
                    isCollapsed = isCollapsed,
                    isExpanded = isExpanded,
                    onContentCollapsedChange = {
                        isCollapsed = !isCollapsed
                        listener.onContentCollapsedChange(viewData, isCollapsed)
                    },
                    modifier = Modifier.padding(top = 6.dp)
                )

                if (isExpanded || status.spoilerText.isEmpty()) {
                    MediaAttachments(
                        attachments = statusViewData.attachments,
                        translatedDescriptions = statusViewData.translation?.data?.mediaAttachments,
                        onOpenAttachment = { index -> listener.onViewMedia(viewData, index, null) },
                        onMediaHiddenChanged = { listener.onContentHiddenChange(viewData, !statusViewData.isShowingContent) },
                        sensitive = status.sensitive,
                        showMedia = statusViewData.isShowingContent,
                        downloadPreviews = LocalAccount.current?.mediaPreviewEnabled ?: true,
                        showBlurhash = LocalPreferences.current.useBlurhash,
                        filter = statusViewData.filter,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Poll(
                    viewData = viewData,
                    isExpanded = isExpanded,
                    listener = listener
                )

                LinkPreviewCard(
                    viewData = viewData,
                    isExpanded = isExpanded,
                    listener = listener
                )

                if (trailingHashTags.isNotEmpty()) {
                    Hashtags(
                        hashtags = trailingHashTags,
                        singleLine = true,
                        listener = listener,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
        StatusButtons(
            viewData = viewData,
            listener = listener,
            translationEnabled = translationEnabled,
            accounts = accounts,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 72.dp, end = 8.dp, top = 2.dp)
        )
    }
}

@PreviewLightDark
@Composable
fun StatusPreview() {
    TuskyPreviewTheme {
        Status(
            viewData = fakeStatusViewData(),
            listener = noopListener,
            showStatusInfo = true,
            translationEnabled = false,
            accounts = emptyList(),
            modifier = Modifier.background(colorScheme.background)
        )
    }
}
