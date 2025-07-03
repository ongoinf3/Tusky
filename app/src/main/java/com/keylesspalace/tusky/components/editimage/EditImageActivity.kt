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

package com.keylesspalace.tusky.components.editimage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.MenuItem.SHOW_AS_ACTION_NEVER
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.core.view.MenuProvider
import androidx.core.view.forEach
import androidx.core.view.isVisible
import com.canhub.cropper.CropImage
import com.canhub.cropper.CropImageView
import com.canhub.cropper.CropImageView.CropResult
import com.keylesspalace.tusky.BaseActivity
import com.keylesspalace.tusky.R
import com.keylesspalace.tusky.components.search.SearchActivity
import com.keylesspalace.tusky.databinding.ActivityEditImageBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditImageActivity: BaseActivity(),
    MenuProvider,
    CropImageView.OnCropImageCompleteListener
{

    private lateinit var binding: ActivityEditImageBinding

    private lateinit var options: EditImageOptions

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        when (uri) {
            null ->  {} // setResultCancel() TODO
            else -> {
                binding.cropImageView.setImageUriAsync(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.includedToolbar.toolbar)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(false)
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        addMenuProvider(this)

        options = requireNotNull(IntentCompat.getParcelableExtra(intent, EDIT_IMAGE_EXTRA_OPTIONS, EditImageOptions::class.java))
        val input = options.input

        if (options.aspectRatioX > 0 && options.aspectRatioY > 0) {
        binding.cropImageView.setAspectRatio(options.aspectRatioX, options.aspectRatioY)
            }

        if (savedInstanceState == null) {
            if (input == null || input == Uri.EMPTY) {
                pickImage.launch("image/*")
            } else {
                binding.cropImageView.setImageUriAsync(input)
            }
        }
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.activity_edit_image, menu)
    }

    override fun onMenuItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.editImageDone -> {
                cropImage()
                true
            }
            R.id.editImageRotate -> {
                binding.cropImageView.rotateImage(-90)
                true
            }

          /*  R.id.ic_rotate_right_24 -> {
                rotateImage(cropImageOptions.rotationDegrees)
                true
            }*/

            R.id.editImageFlipHorizontally -> {
                binding.cropImageView.flipImageHorizontally()
                true
            }

            R.id.editImageFlipVertically -> {
                binding.cropImageView.flipImageVertically()
                true
            }

            android.R.id.home -> {
                // setResultCancel()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onCropImageComplete(view: CropImageView, result: CropResult) {

        val error = result.error
        val uri = result.uriContent

        setResult(
            if (error == null) {
                RESULT_OK
            } else {
                RESULT_ERROR
            },
            Intent().apply {
                putExtra(
                    EDIT_IMAGE_EXTRA_RESULT,
                    if (error == null) {
                        EditImageResult.Success(uri!!)
                    } else {
                        EditImageResult.Error(error)

                    }
                    )

            }

        )


    }

        private fun cropImage() {
            binding.cropImageView.croppedImageAsync(
                   // saveCompressFormat = options.outputCompressFormat,
                   // saveCompressQuality = options.outputCompressQuality,
                    reqWidth = options.outputRequestWidth,
                    reqHeight = options.outputRequestHeight,
                    customOutputUri = options.outputUri,
                )
            }


    companion object {
        private const val EDIT_IMAGE_EXTRA_OPTIONS = "options"
        const val EDIT_IMAGE_EXTRA_RESULT = "result"
        const val RESULT_ERROR = 2

        fun newIntent(context: Context, options: EditImageOptions)
            = Intent(context, EditImageActivity::class.java).apply {
            putExtra(EDIT_IMAGE_EXTRA_OPTIONS, options)
        }
    }


}
