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

package com.keylesspalace.tusky.ui.statuscomponents.text

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.entity.Emoji
import com.keylesspalace.tusky.entity.HashTag
import com.keylesspalace.tusky.ui.TuskyTextButton
import com.keylesspalace.tusky.ui.TuskyTheme
import com.keylesspalace.tusky.ui.preferences.LocalPreferences
import com.keylesspalace.tusky.ui.statuscomponents.text.background.QuotePainter
import com.keylesspalace.tusky.ui.statuscomponents.text.background.TextBackgroundPainters
import com.keylesspalace.tusky.ui.statuscomponents.text.background.drawBehind
import com.keylesspalace.tusky.ui.statuscomponents.text.html.AnnotatedStringHtmlHandler
import com.keylesspalace.tusky.ui.statuscomponents.text.html.AnnotatedStringHtmlHandler.Companion.LINK_ICON_ID
import com.keylesspalace.tusky.ui.statuscomponents.text.html.KtXmlParser
import com.keylesspalace.tusky.ui.tuskyColors
import com.keylesspalace.tusky.util.HASHTAG_EXPRESSION
import com.keylesspalace.tusky.viewdata.ConcreteViewData
import com.keylesspalace.tusky.viewdata.StatusViewData
import java.util.regex.Pattern
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onCompletion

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
                        if ((status.actionable.content.isNotEmpty() && (status.isExpanded || status.actionable.spoilerText.isEmpty())) || status.actionable.mentions.isNotEmpty()) {
                            var isCollapsed by remember(status.isCollapsed) { mutableStateOf(status.isCollapsed) }
                            Box {
                                MastodonHtmlText(
                                    status = status,
                                    isCollapsed = isCollapsed,
                                    onMentionClick = onMentionClick,
                                    onHashtagClick = onHashtagClick,
                                    onUrlClick = onUrlClick
                                )

                                if (status.isCollapsible && isCollapsed && !status.isDetailed) {
                                    // Fading Edge overlay
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                verticalGradient(
                                                    colors = listOf(Color.Transparent, colorScheme.background)
                                                )
                                            )
                                    )
                                }
                            }
                            if (status.isCollapsible && !status.isDetailed) {
                                TuskyTextButton(
                                    text = if (isCollapsed) {
                                        stringResource(R.string.post_content_show_more)
                                    } else {
                                        stringResource(R.string.post_content_show_less)
                                    },
                                    onClick = {
                                        isCollapsed = !isCollapsed
                                        onContentCollapsedChange(data!!, isCollapsed)
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                            }

                        }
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

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MastodonHtmlText(
    status: StatusViewData.Concrete,
    isCollapsed: Boolean,
    onMentionClick: (userid: String) -> Unit,
    onHashtagClick: (tag: String) -> Unit,
    onUrlClick: (url: String) -> Unit,
    modifier: Modifier = Modifier,
    animateCustomEmojis: Boolean = true
) {
    val actionable = status.actionable
    val primaryColor = colorScheme.primary
    val quoteColor = tuskyColors.tertiaryTextColor
    val activeLinkStyle = SpanStyle(color = primaryColor, background = primaryColor.copy(alpha = 0.25f))
    val linkStyles = TextLinkStyles(
        style = SpanStyle(color = primaryColor),
        focusedStyle = activeLinkStyle,
        hoveredStyle = activeLinkStyle,
        pressedStyle = activeLinkStyle
    )
    val statusContent = remember(actionable.content, primaryColor, status.isExpanded, actionable.mentions) {
        if (actionable.spoilerText.isEmpty() || status.isExpanded) {
            val html = htmlToAnnotatedString(
                html = actionable.content,
                linkStyles = linkStyles,
                quoteColor = quoteColor,
                linkInteractionListener = { link ->
                    if (link is LinkAnnotation.Url) {
                        onUrlClick(link.url)
                    }
                },
                emojis = actionable.emojis
            )

            val mappedHtml = html.mapAnnotations { annotationRange ->
                val annotation = annotationRange.item
                if (annotation is LinkAnnotation.Url) {
                    val linkText = html.text.substring(annotationRange.start, annotationRange.end).trim()
                    if (linkText.startsWith("@")) {
                        val mention = actionable.mentions.find { mention -> mention.url == annotation.url }
                        if (mention != null) {
                            return@mapAnnotations AnnotatedString.Range(
                                item = LinkAnnotation.Clickable(
                                    tag = mention.username,
                                    styles = linkStyles,
                                    linkInteractionListener = {
                                        onMentionClick(mention.id)
                                    }
                                ),
                                start = annotationRange.start,
                                end = annotationRange.end
                            )
                        }
                    } else if (linkText.startsWith("#")) {
                        return@mapAnnotations AnnotatedString.Range(
                            item = LinkAnnotation.Clickable(
                                tag = linkText,
                                styles = linkStyles,
                                linkInteractionListener = {
                                    onHashtagClick(linkText.substring(1, linkText.length))
                                }
                            ),
                            start = annotationRange.start,
                            end = annotationRange.end
                        )
                    }
                }

                annotationRange
            }

            val trailingHashtagInfo = getTrailingHashtags(mappedHtml)
            mappedHtml.subSequence(0, trailingHashtagInfo.first)
        } else {
            // display mentions only
            buildAnnotatedString {
                actionable.mentions.forEach { mention ->
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = mention.url,
                            styles = linkStyles,
                            linkInteractionListener = {
                                onMentionClick(mention.id)
                            }
                        )
                    ) {
                        append("@")
                        append(mention.username)
                    }
                    append(" ")
                }
            }
        }
    }

    val density = LocalDensity.current
    val backgroundPainters = remember {
        TextBackgroundPainters(
            QuotePainter(quoteColor, with(density) { 3.sp.toPx() })
        )
    }

    val textStyle = if (status.isDetailed) {
        LocalPreferences.current.statusTextStyles.large
    } else {
        LocalPreferences.current.statusTextStyles.medium
    }

    Text(
        modifier = modifier.drawBehind(backgroundPainters),
        text = statusContent,
        color = tuskyColors.primaryTextColor,
        maxLines = if (!status.isCollapsible || !isCollapsed || status.isDetailed) Int.MAX_VALUE else 10,
        onTextLayout = { result ->
            backgroundPainters.onTextLayout(result)
        },
        style = textStyle,
        inlineContent = actionable.emojis.associate { emoji ->
            emoji.shortcode to InlineTextContent(
                placeholder = Placeholder(
                    width = 22.sp,
                    height = 22.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                ),
                children = {
                    GlideImage(
                        modifier = Modifier.fillMaxSize(),
                        model = if (animateCustomEmojis) emoji.url else emoji.staticUrl,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds
                    )
                }
            )
        }.plus(
            LINK_ICON_ID to InlineTextContent(
                placeholder = Placeholder(
                    width = 18.sp,
                    height = 18.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                ),
                children = {
                    Icon(
                        painter = painterResource(R.drawable.ic_open_in_new_24dp),
                        tint = colorScheme.primary,
                        contentDescription = null
                    )
                }
            )
        )
    )
}

private fun htmlToAnnotatedString(
    html: String,
    linkStyles: TextLinkStyles,
    quoteColor: Color,
    linkInteractionListener: LinkInteractionListener? = null,
    emojis: List<Emoji>
): AnnotatedString {
    val builder = AnnotatedString.Builder()
    KtXmlParser(html.iterator()).parse(
        AnnotatedStringHtmlHandler(builder, linkStyles, quoteColor, linkInteractionListener, emojis)
    )

    return builder.toAnnotatedString()
}

private val hashtagWithHashPattern = Pattern.compile("^#$HASHTAG_EXPRESSION$")
private val whitespacePattern = Regex("""\s+""")

private fun getTrailingHashtags(content: AnnotatedString): Pair<Int, List<HashTag>> {
    // split() instead of lines() because we need to be able to account for the length of the removed delimiter
    val trailingContentLength = content.split('\r', '\n').asReversed().takeWhile { line ->
        line.splitToSequence(whitespacePattern).all { it.isBlank() || hashtagWithHashPattern.matcher(it).matches() }
    }.sumOf { it.length + 1 } // length + 1 to include the stripped line ending character

    return when (trailingContentLength) {
        0 -> Pair(content.length, emptyList())
        else -> {
            val trailingContentOffset = (content.length - trailingContentLength).coerceAtLeast(0)
            Pair(
                trailingContentOffset,
                content.getLinkAnnotations(trailingContentOffset, content.length)
                    .filter { content[it.start] == '#' } // just in case
                    .map { annotationToHashtag(content, it) }
            )
        }
    }
}

private fun annotationToHashtag(content: AnnotatedString, annotation: AnnotatedString.Range<LinkAnnotation>) = HashTag(
    content.subSequence(annotation.start + 1, annotation.end).toString(),
    "(annotation.item as LinkAnnotation.Url).url",
)
