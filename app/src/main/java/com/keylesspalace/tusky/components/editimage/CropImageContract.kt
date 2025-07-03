package com.keylesspalace.tusky.components.editimage

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Parcelable
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.content.IntentCompat
import com.canhub.cropper.CropImage
import kotlinx.parcelize.Parcelize

/**
 * An ActivityResultContract to start an activity that allows the user to crop an image.
 *
 * The activity can be heavily customized by the input CropImageContractOptions.
 *
 * If you do not provide an uri in the input the user will be asked to pick an image before cropping.
 */

class EditImageContract :
    ActivityResultContract<EditImageOptions, EditImageResult>() {

    override fun createIntent(context: Context, input: EditImageOptions): Intent {
        return EditImageActivity.newIntent(context, input)
    }

    override fun parseResult(
        resultCode: Int,
        intent: Intent?
    ): EditImageResult {
        val result = intent?.let {
            IntentCompat.getParcelableExtra(it, EditImageActivity.CROP_IMAGE_EXTRA_RESULT,EditImageResult::class.java )
        }

        return if (result == null || resultCode == Activity.RESULT_CANCELED)
            EditImageResult.Cancelled
        else result
    }
}

sealed class EditImageResult: Parcelable {

    @Parcelize
    class Success(
        val outputUri: Uri
    ): EditImageResult()

    @Parcelize
    class Error(
        val exception: Exception
    ): EditImageResult()

    @Parcelize
    data object Cancelled: EditImageResult()

}

@Parcelize
class EditImageOptions(
    val input: Uri? = null,
    val outputUri: Uri? = null,
    val aspectRatioX: Int = 0,
    val aspectRatioY: Int = 0,
    val outputRequestWidth: Int = 0,
    val outputRequestHeight: Int = 0,
    //val outputCompressFormat: Bitmap.CompressFormat TODO
    ) : Parcelable

