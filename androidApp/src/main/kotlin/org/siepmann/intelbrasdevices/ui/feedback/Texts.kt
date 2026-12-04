package org.siepmann.intelbrasdevices.ui.feedback

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/** Acesso aos textos do `strings.xml` para quem não tem `Context` (view models e feedbacks). */
interface Texts {
    fun get(
        @StringRes id: Int,
        vararg args: Any,
    ): String

    fun plural(
        @PluralsRes id: Int,
        count: Int,
    ): String
}

class ContextTexts(
    private val context: Context,
) : Texts {
    override fun get(
        id: Int,
        vararg args: Any,
    ): String = context.getString(id, *args)

    override fun plural(
        id: Int,
        count: Int,
    ): String = context.resources.getQuantityString(id, count, count)
}
