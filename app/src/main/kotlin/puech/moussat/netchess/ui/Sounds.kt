package puech.moussat.netchess.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import puech.moussat.netchess.EventKind
import puech.moussat.netchess.R

/** Plays the short move, capture, check and end-of-game sounds. */
class SoundPlayer(ctx: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
        ).build()
    private val ids = mapOf(
        EventKind.MOVE to pool.load(ctx, R.raw.move, 1),
        EventKind.CAPTURE to pool.load(ctx, R.raw.capture, 1),
        EventKind.CASTLE to pool.load(ctx, R.raw.castle, 1),
        EventKind.CHECK to pool.load(ctx, R.raw.check, 1),
        EventKind.END to pool.load(ctx, R.raw.end, 1),
        EventKind.WRONG to pool.load(ctx, R.raw.wrong, 1),
    )

    fun play(kind: EventKind) {
        ids[kind]?.let { pool.play(it, 1f, 1f, 1, 0, 1f) }
    }

    fun release() = pool.release()
}
