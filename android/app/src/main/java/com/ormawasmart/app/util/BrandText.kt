package com.ormawasmart.app.util

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.ormawasmart.app.R

/** Teks merek "ORMAWA" (navy) + "SMART" (cyan), konsisten di seluruh aplikasi. */
class BrandText @JvmOverloads constructor(ctx: Context, attrs: AttributeSet? = null) : AppCompatTextView(ctx, attrs) {
    init {
        val t = SpannableString("ORMAWASMART")
        t.setSpan(ForegroundColorSpan(ContextCompat.getColor(ctx, R.color.brand_navy)), 0, 6, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        t.setSpan(ForegroundColorSpan(ContextCompat.getColor(ctx, R.color.brand_cyan_text)), 6, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text = t
        typeface = ResourcesCompat.getFont(ctx, R.font.inter_bold) ?: Typeface.DEFAULT_BOLD
    }
}
