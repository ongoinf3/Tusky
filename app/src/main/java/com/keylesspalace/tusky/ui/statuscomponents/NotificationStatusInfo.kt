package com.keylesspalace.tusky.ui.statuscomponents

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.entity.Notification
import com.keylesspalace.tusky.entity.Status
import com.keylesspalace.tusky.entity.TimelineAccount
import com.keylesspalace.tusky.ui.preferences.LocalAccount
import com.keylesspalace.tusky.ui.preferences.LocalPreferences
import com.keylesspalace.tusky.ui.statuscomponents.text.emojify
import com.keylesspalace.tusky.ui.statuscomponents.text.toInlineContent
import com.keylesspalace.tusky.ui.tuskyColors
import com.keylesspalace.tusky.util.unicodeWrap
import com.keylesspalace.tusky.viewdata.NotificationViewData

@Composable
fun NotificationStatusInfo(
    notificationViewData: NotificationViewData.Concrete
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (notificationViewData.type) {
            Notification.Type.Mention -> {
                MentionNotificationStatusInfo(notificationViewData)
            }
            Notification.Type.Poll -> {
                PollNotificationStatusInfo(notificationViewData)
            }
            Notification.Type.Status -> {
                NotificationStatusInfo(
                    icon = R.drawable.ic_notifications_active_24dp,
                    iconColor = colorScheme.primary,
                    text = R.string.notification_subscription_format,
                    account = notificationViewData.viewData.status.account
                )
            }
            Notification.Type.Update -> {
                NotificationStatusInfo(
                    icon = R.drawable.ic_edit_24dp_filled,
                    iconColor = colorScheme.primary,
                    text = R.string.notification_update_format,
                    account = notificationViewData.viewData.status.account
                )
            }
            Notification.Type.Favourite -> {
                NotificationStatusInfo(
                    icon = R.drawable.ic_star_24dp_filled,
                    iconColor = tuskyColors.favoriteButtonActiveColor,
                    text = R.string.notification_favourite_format,
                    account = notificationViewData.viewData.status.account
                )
            }
            Notification.Type.Reblog -> {
                NotificationStatusInfo(
                    icon = R.drawable.ic_repeat_24dp,
                    iconColor = colorScheme.primary,
                    text = R.string.notification_reblog_format,
                    account = notificationViewData.viewData.status.account
                )
            }
            else -> {
                // not used for other types of notifications
            }
        }
    }
}

@Composable
private fun MentionNotificationStatusInfo(
    notificationViewData: NotificationViewData.Concrete
) {
    val activeAccount = LocalAccount.current

    Spacer(modifier = Modifier.width(52.dp))
    Icon(
        painter = if (notificationViewData.viewData.status.inReplyToAccountId == activeAccount?.accountId) {
            painterResource(R.drawable.ic_reply_18dp)
        } else {
            painterResource(R.drawable.ic_email_alternate_18dp)
        },
        tint = tuskyColors.tertiaryTextColor,
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
        text = if (notificationViewData.viewData.status.inReplyToAccountId == activeAccount?.accountId) {
            if (notificationViewData.viewData.status.visibility == Status.Visibility.DIRECT) {
                stringResource(R.string.notification_info_private_reply)
            } else {
                stringResource(R.string.notification_info_reply)
            }
        } else {
            if (notificationViewData.viewData.status.visibility == Status.Visibility.DIRECT) {
                stringResource(R.string.notification_info_private_mention)
            } else {
                stringResource(R.string.notification_info_mention)
            }
        },
        color = tuskyColors.tertiaryTextColor,
        style = LocalPreferences.current.statusTextStyles.medium
    )
}

@Composable
private fun PollNotificationStatusInfo(
    notificationViewData: NotificationViewData.Concrete
) {
    val activeAccount = LocalAccount.current

    Spacer(modifier = Modifier.width(42.dp))
    Icon(
        painter = painterResource(R.drawable.ic_insert_chart_24dp_filled),
        tint = colorScheme.primary,
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(10.dp))
    Text(
        text = if (notificationViewData.statusViewData?.status?.account?.id == activeAccount?.accountId) {
            stringResource(R.string.poll_ended_created)
        } else {
            stringResource(R.string.poll_ended_voted)
        },
        color = tuskyColors.secondaryTextColor,
        style = LocalPreferences.current.statusTextStyles.medium
    )
}

@Composable
private fun NotificationStatusInfo(
    @DrawableRes icon: Int,
    iconColor: Color,
    @StringRes text: Int,
    account: TimelineAccount
) {
    val displayName = account.name.unicodeWrap()
    val text = stringResource(text)

    Spacer(modifier = Modifier.width(42.dp))
    Icon(
        painter = painterResource(icon),
        tint = iconColor,
        contentDescription = null
    )
    Spacer(modifier = Modifier.width(10.dp))
    Text(
        text = buildAnnotatedString {
            val emojifiedText = text.format(displayName).emojify(account.emojis)
            val startIndex = text.indexOf($$"%1$s")
            append(emojifiedText)
            addStyle(
                SpanStyle(fontWeight = FontWeight.Bold),
                start = startIndex,
                end = emojifiedText.length - (text.length - startIndex) + $$"%1$s".length
            )
        },
        color = tuskyColors.secondaryTextColor,
        style = LocalPreferences.current.statusTextStyles.medium,
        inlineContent = account.emojis.toInlineContent()
    )
}
