package com.example.homepageproject.util

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.homepageproject.R

object UiUtils {

    fun toast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /** Underlines + colors [link] inside [full] (used for the "Register here!" / "Log in here" texts). */
    fun linkText(context: Context, full: String, link: String): SpannableString {
        val spannable = SpannableString(full)
        val start = full.indexOf(link)
        if (start >= 0) {
            val end = start + link.length
            spannable.setSpan(UnderlineSpan(), start, end, 0)
            spannable.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(context, R.color.kf_maroon)),
                start, end, 0
            )
        }
        return spannable
    }

    /** Eye icon that shows / hides the password. */
    fun bindPasswordToggle(editText: EditText, toggle: ImageView) {
        var visible = false
        editText.typeface = Typeface.DEFAULT
        toggle.setOnClickListener {
            visible = !visible
            val cursor = editText.selectionEnd
            editText.transformationMethod =
                if (visible) HideReturnsTransformationMethod.getInstance()
                else PasswordTransformationMethod.getInstance()
            toggle.setImageResource(if (visible) R.drawable.ic_kf_eye_off else R.drawable.ic_kf_eye)
            editText.setSelection(cursor.coerceAtLeast(0))
        }
    }

    fun hideKeyboard(context: Context, view: android.view.View) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
