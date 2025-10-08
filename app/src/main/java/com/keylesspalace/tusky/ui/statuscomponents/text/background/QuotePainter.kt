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

package com.keylesspalace.tusky.ui.statuscomponents.text.background

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import com.keylesspalace.tusky.ui.statuscomponents.text.html.AnnotatedStringHtmlHandler.Companion.QUOTE_ANNOTATION

class QuotePainter(val color: Color, val widthPx: Float) : TextBackgroundPainter() {

    override fun drawInstructions(layoutResult: TextLayoutResult): BackgroundDrawInstructions {
        val text = layoutResult.layoutInput.text
        val annotations = text.getStringAnnotations(QUOTE_ANNOTATION, 0, text.length)

        return BackgroundDrawInstructions {
            annotations.forEach { annotation ->
                val startLine = layoutResult.getLineForOffset(annotation.start)
                val endLine = layoutResult.getLineForOffset(annotation.end - 1)

                drawRect(color, Offset(0f, layoutResult.getLineTop(startLine)), Size(widthPx, layoutResult.getLineBottom(endLine) - layoutResult.getLineTop(startLine)))
            }
        }
    }
}
