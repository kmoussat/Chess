package puech.moussat.netchess

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/**
 * One place to read translated UI text, usable from composables, view models, enums and the widget alike.
 * Resolves against the application context, so it follows the app language (per-app language on Android 13+, system language otherwise).
 * Call [init] early (MainActivity.onCreate, widget provider); the activity is recreated when the language changes.
 */
object Str {
    private var app: Context? = null

    fun init(context: Context) {
        app = context.applicationContext
    }

    private fun res() = (app ?: error("Str.init was not called")).resources

    fun t(@StringRes id: Int, vararg args: Any?): String = if (args.isEmpty()) res().getString(id) else res().getString(id, *args)

    fun plural(@PluralsRes id: Int, count: Int, vararg args: Any?): String =
        res().getQuantityString(id, count, *(if (args.isEmpty()) arrayOf<Any?>(count) else args))
}
