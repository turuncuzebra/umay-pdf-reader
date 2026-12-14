package com.umay.pdfreader

import android.app.Activity
import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import org.json.JSONArray

/**
 * v48 — ANA SAYFA KART YÖNETİMİ
 *
 *  1) Kartları gizle/göster. Gizli kart yalnız görünmez olur; arka plan
 *     servisleri (namaz vakti bildirimi, hava, TV kaydı) çalışmaya devam eder.
 *  2) Kartları uzun basıp yukarı/aşağı taşı. Titreşim + ipucu gösterilir.
 *
 * Sabit kartlar: Profil, Derslerim, Kitaplık. Gizlenemez ve taşınamaz;
 * böylece ana ekran hiçbir zaman boş kalmaz.
 */
object HomeCards {

    const val KEY_HIDDEN = "home_hidden_cards"
    const val KEY_ORDER = "home_card_order"
    const val KEY_HINT_SEEN = "home_drag_hint"

    data class Card(val key: String, val id: Int, val label: Int, val hideable: Boolean)

    /** Taşınabilir kartlar. */
    val MOVABLE = listOf(
        Card("prayer", R.id.prayerCard, R.string.home_card_prayer, true),
        Card("weather", R.id.weatherCard, R.string.home_card_weather, true),
        Card("tv", R.id.tvCard, R.string.home_card_tv, true),
        Card("comp", R.id.competitionWindow, R.string.home_card_comp, true),
        Card("tools", R.id.toolsPanel, R.string.home_card_tools, true),
        Card("vault", R.id.vaultCard, R.string.home_card_vault, true)
    )

    /** Gizlenebilir tüm kartlar (sabitler de listede, hideable=false). */
    val HIDEABLE = MOVABLE + listOf(
        Card("profile", R.id.greetingCard, R.string.home_card_profile, false),
        Card("courses", R.id.coursesLabel, R.string.home_card_courses, false),
        Card("library", R.id.libraryLabel, R.string.home_card_library, false)
    )

    private fun prefs(c: Context) = c.getSharedPreferences("umay_home", Context.MODE_PRIVATE)

    fun hidden(c: Context): Set<String> {
        val raw = prefs(c).getString(KEY_HIDDEN, "") ?: ""
        return raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun setHidden(c: Context, keys: Set<String>) {
        prefs(c).edit().putString(KEY_HIDDEN, keys.joinToString(",")).apply()
    }

    fun order(c: Context): List<String> {
        val raw = prefs(c).getString(KEY_ORDER, "") ?: ""
        val saved = raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        val known = MOVABLE.map { it.key }
        return saved.filter { it in known }.distinct() + known.filter { it !in saved }
    }

    fun setOrder(c: Context, keys: List<String>) {
        prefs(c).edit().putString(KEY_ORDER, keys.joinToString(",")).apply()
    }

    fun reset(c: Context) {
        prefs(c).edit().remove(KEY_HIDDEN).remove(KEY_ORDER).apply()
    }

    /** Görünürlük. Gizli kart GONE olur, boşluk kalmaz. */
    fun applyVisibility(activity: Activity) {
        val hidden = hidden(activity)
        for (card in HIDEABLE) {
            val v = activity.findViewById<View>(card.id) ?: continue
            if (card.key == "tv" && BuildConfig.PLAY_BUILD) {
                v.visibility = View.GONE
                continue
            }
            if (!card.hideable) {
                v.visibility = View.VISIBLE
                continue
            }
            v.visibility = if (card.key in hidden) View.GONE else View.VISIBLE
        }
    }

    /** Kayıtlı sırayı uygular: her taşınabilir yuva sıradaki kartı alır. */
    fun applyOrder(activity: Activity, parent: ViewGroup) {
        val current = (0 until parent.childCount).map { parent.getChildAt(it) }
        val movables = current.filter { isMovable(it) }
        if (movables.size < 2) return
        val byKey = MOVABLE.associateBy { it.key }
        val ordered = order(activity).mapNotNull { byKey[it] }
            .mapNotNull { activity.findViewById<View>(it.id) }
        val pool = (ordered + movables.filter { it !in ordered }).toMutableList()
        if (pool.size != movables.size) return
        val rebuilt = current.map { if (isMovable(it)) pool.removeAt(0) else it }
        parent.removeAllViews()
        rebuilt.forEach { parent.addView(it) }
    }

    /**
     * Uzun basınca kartı taşıma seçenekleri. İlk kullanımda titreşim + ipucu.
     */
    fun enableReorder(activity: Activity, parent: ViewGroup) {
        for (card in MOVABLE) {
            val v = activity.findViewById<View>(card.id) ?: continue
            v.setOnLongClickListener {
                try {
                    v.performHapticFeedback(
                        if (android.os.Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.LONG_PRESS
                        else HapticFeedbackConstants.VIRTUAL_KEY
                    )
                } catch (_: Throwable) {
                }
                if (!prefs(activity).getBoolean(KEY_HINT_SEEN, false)) {
                    prefs(activity).edit().putBoolean(KEY_HINT_SEEN, true).apply()
                    Toast.makeText(activity, R.string.home_drag_hint, Toast.LENGTH_LONG).show()
                }
                showMoveSheet(activity, parent, card)
                true
            }
        }
    }

    private fun showMoveSheet(activity: Activity, parent: ViewGroup, card: Card) {
        val items = arrayOf(
            activity.getString(R.string.home_move_up),
            activity.getString(R.string.home_move_down)
        )
        androidx.appcompat.app.AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.home_move_title) + " · " + activity.getString(card.label))
            .setItems(items) { _, which ->
                val ok = move(parent, activity.findViewById(card.id), which == 0)
                if (ok) {
                    saveCurrentOrder(activity, parent)
                    Toast.makeText(activity, R.string.home_move_done, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    /** dir=true yukarı, false aşağı. En yakın taşınabilir kartla yer değiştirir. */
    private fun move(parent: ViewGroup, view: View?, up: Boolean): Boolean {
        if (view == null) return false
        val idx = parent.indexOfChild(view)
        if (idx < 0) return false
        val neighbour = if (up) {
            (idx - 1 downTo 0).map { parent.getChildAt(it) }.firstOrNull { isMovable(it) }
        } else {
            (idx + 1 until parent.childCount).map { parent.getChildAt(it) }.firstOrNull { isMovable(it) }
        }
        if (neighbour == null) return false
        parent.removeView(view)
        val ni = parent.indexOfChild(neighbour)
        parent.addView(view, if (up) ni else ni + 1)
        return true
    }

    private fun isMovable(v: View): Boolean = MOVABLE.any { it.id == v.id }

    private fun saveCurrentOrder(activity: Activity, parent: ViewGroup) {
        val keys = (0 until parent.childCount)
            .map { parent.getChildAt(it) }
            .mapNotNull { child -> MOVABLE.firstOrNull { it.id == child.id }?.key }
        if (keys.size == MOVABLE.size) setOrder(activity, keys)
    }

    /** Teşhis için: kayıtlı sıra JSON. */
    fun orderJson(c: Context): String = JSONArray(order(c)).toString()
}
