package com.keylesspalace.tusky.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.util.getErrorString
import java.io.IOException
import retrofit2.HttpException

enum class MessageViewMode {
    EMPTY,
    ERROR_NETWORK,
    ERROR_OTHER
}

@Composable
fun TuskyMessageView(
    onRetry: (() -> Unit),
    error: Throwable,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mode = when (error) {
        is IOException -> MessageViewMode.ERROR_NETWORK
        is HttpException -> MessageViewMode.ERROR_NETWORK
        else -> MessageViewMode.ERROR_OTHER
    }

    TuskyMessageView(
        message = error.getErrorString(context),
        mode = mode,
        onRetry = onRetry,
        modifier = modifier
    )
}

@Composable
fun TuskyMessageView(
    message: String,
    mode: MessageViewMode,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val image = when (mode) {
        MessageViewMode.EMPTY -> R.drawable.elephant_friend_empty
        MessageViewMode.ERROR_NETWORK -> R.drawable.errorphant_offline
        MessageViewMode.ERROR_OTHER -> R.drawable.errorphant_error
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null
        )
        Text(
            text = message,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 8.dp
            )
        )
        onRetry?.let { retry ->
            OutlinedButton(
                onClick = retry,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}
