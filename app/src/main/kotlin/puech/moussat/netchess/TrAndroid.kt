package puech.moussat.netchess

import android.content.Context
import chess.engine.Tr

/** Connects the engine's text lookup to Android string resources (resource name = key). Call again after the language changes. */
object TrAndroid {
    fun install(context: Context) {
        Str.init(context)
        val res = context.applicationContext.resources
        val pkg = context.packageName
        val ids = HashMap<String, Int>()
        Tr.install { key ->
            val id = ids.getOrPut(key) { res.getIdentifier(key, "string", pkg) }
            if (id == 0) null else res.getString(id)
        }
    }
}
