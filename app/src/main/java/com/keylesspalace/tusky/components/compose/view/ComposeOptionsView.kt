/* Copyright 2018 Conny Duck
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

package com.keylesspalace.tusky.components.compose.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.RadioGroup
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.entity.Status
import com.keylesspalace.tusky.util.setDrawableTint
import com.keylesspalace.tusky.util.visible

class ComposeOptionsView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : LinearLayout(
    context,
    attrs
) {

    var listener: ComposeOptionsListener? = null
    val binding: View
    val visibilityGroup: RadioGroup
    val localOnlyCheckBox: CheckBox

    init {
        binding = inflate(context, R.layout.view_compose_options, this)
        visibilityGroup = binding.findViewById(R.id.visibilityRadioGroup)!!
        localOnlyCheckBox = binding.findViewById(R.id.localOnlyCheckBox)!!

        visibilityGroup.setOnCheckedChangeListener { _, checkedId ->
            val visibility = when (checkedId) {
                R.id.publicRadioButton ->
                    Status.Visibility.PUBLIC
                R.id.unlistedRadioButton ->
                    Status.Visibility.UNLISTED
                R.id.privateRadioButton ->
                    Status.Visibility.PRIVATE
                R.id.directRadioButton ->
                    Status.Visibility.DIRECT
                else ->
                    Status.Visibility.PUBLIC
            }
            listener?.onVisibilityChanged(visibility)
        }
        localOnlyCheckBox.setOnCheckedChangeListener { _, checked ->
            listener?.onLocalOnlyChanged(checked)
        }
    }

    fun setStatusVisibility(visibility: Status.Visibility) {
        val selectedButton = when (visibility) {
            Status.Visibility.PUBLIC ->
                R.id.publicRadioButton
            Status.Visibility.UNLISTED ->
                R.id.unlistedRadioButton
            Status.Visibility.PRIVATE ->
                R.id.privateRadioButton
            Status.Visibility.DIRECT ->
                R.id.directRadioButton
            else ->
                R.id.directRadioButton
        }

        visibilityGroup.check(selectedButton)
    }

    fun setLocalOnlySupported(supported: Boolean) {
        localOnlyCheckBox.visible(supported)
    }

    @SuppressLint("ResourceType")
    fun setLocalOnlyRequired(required: Boolean) {
        localOnlyCheckBox.isClickable = !required
        if (required) {
            // Use the color to indicate that it's active but disabled
            localOnlyCheckBox.buttonDrawable?.let {
                setDrawableTint(context, it, R.color.transparent_tusky_blue)
            }
        }
    }

    fun setLocalOnly(localOnly: Boolean) {
        localOnlyCheckBox.isChecked = localOnly
    }
}

interface ComposeOptionsListener {
    fun onVisibilityChanged(visibility: Status.Visibility)
    fun onLocalOnlyChanged(localOnly: Boolean)
}
