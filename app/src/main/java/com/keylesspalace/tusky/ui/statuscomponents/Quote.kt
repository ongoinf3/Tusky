package com.keylesspalace.tusky.ui.statuscomponents

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.interfaces.StatusActionListener
import com.keylesspalace.tusky.ui.preferences.LocalPreferences
import com.keylesspalace.tusky.ui.statuscomponents.text.emojify
import com.keylesspalace.tusky.ui.statuscomponents.text.toInlineContent
import com.keylesspalace.tusky.ui.tuskyColors
import com.keylesspalace.tusky.viewdata.QuoteViewData

@Composable
fun Quote(
    quote: QuoteViewData?,
    listener: StatusActionListener,
    modifier: Modifier = Modifier
) {
    quote?.quotedStatusViewData?.let { quotedStatusViewData ->

        val quotedStatus = quotedStatusViewData.status

        Column(
            modifier = modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = colorScheme.surface,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(
                    url = quotedStatus.account.avatar,
                    staticUrl = quotedStatus.account.staticAvatar,
                    isBot = quotedStatus.account.bot,
                    boostedAvatarUrl = null,
                    staticBoostedAvatarUrl = null,
                    onOpenProfile = {
                        listener.onViewAccount(quotedStatus.account.id)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clearAndSetSemantics {
                            hideFromAccessibility()
                        }
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .clickable {
                            listener.onViewAccount(quotedStatus.account.id)
                        }
                ) {
                    val username = stringResource(R.string.post_username_format, quotedStatus.account.username)

                    Text(
                        text = quotedStatus.account.name.emojify(quotedStatus.account.emojis),
                        fontWeight = FontWeight.Bold,
                        color = tuskyColors.primaryTextColor,
                        style = LocalPreferences.current.statusTextStyles.medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        inlineContent = quotedStatus.account.emojis.toInlineContent()
                    )
                    Text(
                        text = username,
                        color = tuskyColors.secondaryTextColor,
                        style = LocalPreferences.current.statusTextStyles.medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            StatusContent(
                statusViewData = quotedStatusViewData,
                listener = listener
            )
        }
    }
}
