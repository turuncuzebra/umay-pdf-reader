package com.umay.pdfreader.core

import com.umay.pdfreader.*
import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*
import android.app.Activity
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * v49 — ANA SAYFA KART YÖNETİMİ
 *
 *  1) Göster / gizle. Gizli kart yalnız görünmez olur; arka plan işleri
 *     (namaz bildirimi, hava yenileme, TV kaydı) çalışmaya devam eder.
 *  2) Karta uzun bas → kartın hemen altında küçük bir şerit açılır:
 *     ▲ yukarı, ▼ aşağı, "Gizle", "×" kapat. Seçilen kart hızlı bir
 *     parıltı (nabız) ile belli olur.
 *
 * Profil kartı sabittir: taşınamaz, gizlenemez. Ekran hiçbir zaman boş kalmaz.
 */
object HomeCards {

    const val KEY_HIDDEN = "home_hidden_cards"
    const val KEY_ORDER = "home_card_order"
    private const val KEY_LABELS = "home_card_labels"
    private const val KEY_HINT_SEEN = "home_drag_hint"
    private const val TAG_BAR = "home_card_bar"

    data class Card(val key: String, val id: Int, val label: Int, val hideable: Boolean)

    /**
     * v5.27 — Profil (greetingCard) dışındaki TÜM ana sayfa kartları taşınabilir.
     * "Şu an dinlenen" ve "En son okunan" kartları da sıraya dahildir; bu ikisi
     * içerik durumuna göre otomatik gizlenir, kullanıcı gizleme listesinde yer almaz.
     */
    val MOVABLE = listOf(
        Card("prayer", R.id.prayerCard, R.string.home_card_prayer, true),
        Card("weather", R.id.weatherCard, R.string.home_card_weather, true),
        Card("courses", R.id.cardCourses, R.string.home_card_courses, true),
        Card("np", R.id.npInclude, R.string.home_card_nowplaying, false),
        Card("hero", R.id.heroWrap, R.string.en_son_okunan, false),
        Card("library", R.id.cardLibrary, R.string.home_card_library, true),
        Card("tv", R.id.tvCard, R.string.home_card_tv, true),
        Card("comp", R.id.competitionWindow, R.string.home_card_comp, true),
        Card("tools", R.id.toolsPanel, R.string.home_card_tools, true),
        Card("vault", R.id.vaultCard, R.string.home_card_vault, true)
    )

    /** Ayarlar penceresinde listelenen gizlenebilir kartlar. */
    val HIDEABLE = MOVABLE.filter { it.hideable }

    private fun prefs(c: Context) = c.getSharedPreferences("umay_home", Context.MODE_PRIVATE)

    fun hidden(c: Context): Set<String> {
        val raw = prefs(c).getString(KEY_HIDDEN, "") ?: ""
        return raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun setHidden(c: Context, keys: Set<String>) {
        prefs(c).edit().putString(KEY_HIDDEN, keys.joinToString(",")).apply()
    }

    fun hide(c: Context, key: String, hide: Boolean) {
        val set = hidden(c).toMutableSet()
        if (hide) set.add(key) else set.remove(key)
        setHidden(c, set)
    }

    fun order(c: Context): List<String> {
        val raw = prefs(c).getString(KEY_ORDER, "") ?: ""
        val saved = raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        val known = MOVABLE.map { it.key }
        val base = saved.filter { it in known }.distinct()
        if (base.isEmpty()) return known
        // Eski 8 kartlık kayıt: np/hero sabit yuvalardaydı (3. taşınabilir karttan sonra).
        // Görünüm değişmesin diye onları aynı yere ekleyip 10 kartlık sıraya yükselt.
        if ("np" !in base && "hero" !in base) {
            val cut = minOf(3, base.size)
            val merged = (base.take(cut) + listOf("np", "hero") + base.drop(cut)).toMutableList()
            for (k in known) if (k !in merged) merged.add(k)
            return merged
        }
        return base + known.filter { it !in base }
    }

    fun setOrder(c: Context, keys: List<String>) {
        prefs(c).edit().putString(KEY_ORDER, keys.joinToString(",")).apply()
    }

    fun reset(c: Context) {
        prefs(c).edit().remove(KEY_HIDDEN).remove(KEY_ORDER).apply()
    }

    // ── Kart adları (öğrenci olmayan kullanıcı da kartı yeniden adlandırabilsin) ──

    fun labelViewId(key: String): Int? = when (key) {
        "prayer" -> R.id.prayerCardTitle
        "weather" -> R.id.weatherCardTitle
        "courses" -> R.id.coursesLabel
        "library" -> R.id.libraryLabel
        "comp" -> R.id.compLabel
        "tools" -> R.id.toolsLabel
        "vault" -> R.id.vaultLabel
        else -> null
    }

    private fun labels(c: Context): org.json.JSONObject = try {
        org.json.JSONObject(prefs(c).getString(KEY_LABELS, "{}") ?: "{}")
    } catch (_: Throwable) { org.json.JSONObject() }

    /** Kartın görünen adı: kullanıcı özel ad verdiyse o, yoksa varsayılan metin. */
    fun label(c: Context, key: String, defaultRes: Int): String {
        val custom = labels(c).optString(key, "").trim()
        return custom.ifEmpty { c.getString(defaultRes) }
    }

    fun setLabel(c: Context, key: String, name: String) {
        val obj = labels(c)
        val clean = name.trim()
        if (clean.isEmpty()) obj.remove(key) else obj.put(key, clean)
        prefs(c).edit().putString(KEY_LABELS, obj.toString()).apply()
    }

    fun resetLabel(c: Context, key: String) {
        val obj = labels(c)
        obj.remove(key)
        prefs(c).edit().putString(KEY_LABELS, obj.toString()).apply()
    }

    /** Tüm kart başlıklarına özel adları uygular (varsayılan metinler korunur). */
    fun applyLabels(activity: Activity) {
        for (card in MOVABLE) {
            val id = labelViewId(card.key) ?: continue
            val tv = activity.findViewById<TextView>(id) ?: continue
            tv.text = label(activity, card.key, card.label)
        }
    }

    /**
     * v5.28 — TÜM ana kartların üst boşluğu tek bir değerden gelir.
     * Kart listesi elle sayılmaz: homeContent'in başlık çubuğu dışındaki
     * bütün doğrudan çocukları 14dp üst boşluk alır. Böylece sıralama,
     * gizleme/gösterme, içerikle otomatik açılan kartlar ve ileride eklenecek
     * yeni bir kart da aralığı bozamaz. GONE kartın boşluğu zaten yer kaplamaz.
     */
    fun applySpacing(activity: Activity, parent: ViewGroup) {
        val gap = dp(activity, 14)
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            val lp = child.layoutParams as? ViewGroup.MarginLayoutParams ?: continue
            val isHeader = child.findViewById<View>(R.id.titleText) != null
            val targetTop = if (isHeader) 0 else gap
            if (lp.topMargin != targetTop || lp.bottomMargin != 0) {
                lp.topMargin = targetTop
                lp.bottomMargin = 0
                child.layoutParams = lp
            }
        }
        // Ders/Kitaplık sarmalayıcıları 14dp dış boşluğu taşır; iç panelde
        // ikinci bir üst boşluk olmasın.
        for (id in intArrayOf(R.id.coursePanel, R.id.libraryPanel)) {
            val v = parent.findViewById<View>(id) ?: continue
            val lp = v.layoutParams as? ViewGroup.MarginLayoutParams ?: continue
            if (lp.topMargin != 0) {
                lp.topMargin = 0
                v.layoutParams = lp
            }
        }
    }

    /** Görünürlük. Gizli kart GONE olur, boşluk kalmaz. */
    fun applyVisibility(activity: Activity) {
        val hidden = hidden(activity)
        for (card in HIDEABLE) {
            val v = activity.findViewById<View>(card.id) ?: continue
            v.visibility = if (card.key in hidden) View.GONE else View.VISIBLE
        }
        activity.findViewById<View>(R.id.greetingCard)?.visibility = View.VISIBLE
        applyLabels(activity)
        (activity.findViewById<View>(R.id.greetingCard)?.parent as? ViewGroup)
            ?.let { applySpacing(activity, it) }
    }

    /** Kayıtlı sırayı uygular: her taşınabilir yuva sıradaki kartı alır. */
    fun applyOrder(activity: Activity, parent: ViewGroup) {
        val current = (0 until parent.childCount).map { parent.getChildAt(it) }
        val movables = current.filter { isMovable(it) }
        if (movables.size < 2) {
            applySpacing(activity, parent)
            return
        }
        val byKey = MOVABLE.associateBy { it.key }
        val ordered = order(activity).mapNotNull { byKey[it] }
            .mapNotNull { activity.findViewById<View>(it.id) }
        val pool = (ordered + movables.filter { it !in ordered }).toMutableList()
        if (pool.size != movables.size) {
            applySpacing(activity, parent)
            return
        }
        val rebuilt = current.map { if (isMovable(it)) pool.removeAt(0) else it }
        // Sıra zaten doğruysa görünümü söküp yeniden kurma (kaydırma/odak bozulmasın).
        if (rebuilt.map { it.id } != current.map { it.id }) {
            parent.removeAllViews()
            rebuilt.forEach { parent.addView(it) }
        }
        applySpacing(activity, parent)
    }

    /** Başlıktaki ▦ düğmesi: sıralama ve gizleme listesi (güvenilir yol). */
    fun showEditDialog(activity: Activity, parent: ViewGroup) {
        val byKey = MOVABLE.associateBy { it.key }
        val cards = order(activity).mapNotNull { byKey[it] }
        val hidden = hidden(activity)
        val names = cards.map { c ->
            val mark = if (c.key in hidden) "◌ " else "● "
            mark + label(activity, c.key, c.label)
        }.toTypedArray()
        androidx.appcompat.app.AlertDialog.Builder(activity)
            .setTitle(R.string.home_edit_title)
            .setItems(names) { _, which -> showCardActions(activity, parent, cards[which]) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showCardActions(activity: Activity, parent: ViewGroup, card: Card) {
        val v = activity.findViewById<View>(card.id)
        val isHidden = card.key in hidden(activity)
        val canRename = labelViewId(card.key) != null
        val canHide = card.hideable
        val items = ArrayList<String>()
        items.add(activity.getString(R.string.home_move_up))
        items.add(activity.getString(R.string.home_move_down))
        var hideIndex = -1
        if (canHide) {
            hideIndex = items.size
            items.add(activity.getString(if (isHidden) R.string.home_show_card else R.string.home_hide_card))
        }
        var renameIndex = -1
        if (canRename) {
            renameIndex = items.size
            items.add(activity.getString(R.string.home_rename_card))
        }
        androidx.appcompat.app.AlertDialog.Builder(activity)
            .setTitle(label(activity, card.key, card.label))
            .setItems(items.toTypedArray()) { _, which ->
                when (which) {
                    0 -> if (move(parent, v, true)) {
                        saveCurrentOrder(activity, parent)
                        applySpacing(activity, parent)
                    }
                    1 -> if (move(parent, v, false)) {
                        saveCurrentOrder(activity, parent)
                        applySpacing(activity, parent)
                    }
                    hideIndex -> if (hideIndex >= 0) {
                        val nowHidden = !isHidden
                        hide(activity, card.key, nowHidden)
                        v?.visibility = if (nowHidden) View.GONE else View.VISIBLE
                        applySpacing(activity, parent)
                    }
                    renameIndex -> if (renameIndex >= 0) renameCardDialog(activity, card)
                }
                // Ad değiştirme diyaloğu kendi başına açılır; düzenleme listesi üstüne binmesin.
                if (which != renameIndex) showEditDialog(activity, parent)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun renameCardDialog(activity: Activity, card: Card) {
        val input = android.widget.EditText(activity).apply {
            setText(label(activity, card.key, card.label))
            hint = activity.getString(R.string.home_rename_hint)
            setSelection(text.length)
        }
        val dlg = androidx.appcompat.app.AlertDialog.Builder(activity)
            .setTitle(R.string.home_rename_card)
            .setView(input)
            .setPositiveButton(R.string.kaydet) { _, _ ->
                setLabel(activity, card.key, input.text.toString())
                applyLabels(activity)
                Toast.makeText(activity, R.string.home_card_renamed, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.iptal, null)
        if (labels(activity).optString(card.key, "").isNotBlank()) {
            dlg.setNeutralButton(R.string.home_rename_reset) { _, _ ->
                resetLabel(activity, card.key)
                applyLabels(activity)
            }
        }
        dlg.show()
    }

    /** Uzun basma: kartın kendisi ve dokunuşu alan başlık/kutu/butonlarda da açılır. */
    fun enableReorder(activity: Activity, parent: ViewGroup) {
        for (card in MOVABLE) {
            if (activity.findViewById<View>(card.id) == null) continue
            val targets = (listOf(card.id) + touchTargets(card.key)).distinct()
            for (tid in targets) {
                val tv = activity.findViewById<View>(tid) ?: continue
                tv.setOnLongClickListener {
                    haptic(it)
                    if (!prefs(activity).getBoolean(KEY_HINT_SEEN, false)) {
                        prefs(activity).edit().putBoolean(KEY_HINT_SEEN, true).apply()
                        Toast.makeText(activity, R.string.home_drag_hint, Toast.LENGTH_LONG).show()
                    }
                    select(activity, parent, card)
                    true
                }
            }
        }
    }

    /**
     * Kart içinde tıklanabilir olduğu için dokunuşu kendisi alan başlık/kutu/butonlar.
     * (Örn. TV kartında başlık ve Canlı TV / Radyo / Kayıtlar kutuları.)
     */
    private fun touchTargets(key: String): List<Int> = when (key) {
        "courses" -> listOf(R.id.coursePanel, R.id.coursesLabel)
        "library" -> listOf(R.id.libraryPanel, R.id.libraryLabel)
        "hero" -> listOf(R.id.continueCard, R.id.continueTitle)
        "np" -> listOf(R.id.npTitle)
        "tv" -> listOf(
            R.id.tvHeader, R.id.tvCardTitle, R.id.tvCardSub,
            R.id.tvTileLive, R.id.tvTileRadio, R.id.tvTileRecords
        )
        "comp" -> listOf(R.id.competitionCard, R.id.compLabel)
        "tools" -> listOf(
            R.id.toolsLabel, R.id.btnPickPdf, R.id.btnPickImages, R.id.btnScan,
            R.id.btnDeepScan, R.id.btnShelves, R.id.btnExams, R.id.btnCampus
        )
        "vault" -> listOf(R.id.vaultLabel, R.id.vaultOpen)
        else -> emptyList()
    }

    /** Açık küçük panel (kartın hemen altında, sayfayı kaydırmaz). */
    private var popup: android.widget.PopupWindow? = null

    private fun select(activity: Activity, parent: ViewGroup, card: Card) {
        val v = activity.findViewById<View>(card.id) ?: return
        if (v.visibility != View.VISIBLE) return
        dismissPopup()
        pulse(v)

        val bar = buildBar(activity, parent, card, v)
        val pw = android.widget.PopupWindow(
            bar,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        pw.isOutsideTouchable = true
        pw.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(0x00000000))
        pw.elevation = dp(activity, 8).toFloat()
        pw.setOnDismissListener { popup = null }
        popup = pw
        try {
            pw.showAsDropDown(v, 0, dp(activity, 4))
        } catch (_: Throwable) {
        }
    }

    private fun dismissPopup() {
        try {
            popup?.dismiss()
        } catch (_: Throwable) {
        }
        popup = null
    }

    private fun refreshPopup(activity: Activity, cardView: View) {
        val pw = popup ?: return
        try {
            pw.update(cardView, 0, dp(activity, 4), -1, -1)
        } catch (_: Throwable) {
        }
    }

    /** Seçilen kartı belli eden hızlı nabız: büyü + soluklaş. */
    private fun pulse(v: View) {
        v.animate().cancel()
        v.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        v.animate()
            .scaleX(1.035f).scaleY(1.035f).alpha(0.72f).setDuration(110)
            .withEndAction {
                v.animate()
                    .scaleX(1f).scaleY(1f).alpha(1f).setDuration(140)
                    .withEndAction {
                        v.animate().alpha(0.86f).setDuration(110)
                            .withEndAction { v.animate().alpha(1f).setDuration(140).start() }
                            .start()
                    }
                    .start()
            }
            .start()
    }

    private fun buildBar(activity: Activity, parent: ViewGroup, card: Card, cardView: View): LinearLayout {
        val bar = LinearLayout(activity)
        bar.tag = TAG_BAR
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setBackgroundResource(R.drawable.bg_card_bar)
        val pad = dp(activity, 8)
        bar.setPadding(pad, pad, pad, pad)
        bar.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        bar.addView(button(activity, "▲", 44, 15f, accent = true) {
            if (move(parent, cardView, true)) {
                saveCurrentOrder(activity, parent)
                applySpacing(activity, parent)
                refreshPopup(activity, cardView)
            }
        })
        bar.addView(button(activity, "▼", 44, 15f, accent = true) {
            if (move(parent, cardView, false)) {
                saveCurrentOrder(activity, parent)
                applySpacing(activity, parent)
                refreshPopup(activity, cardView)
            }
        })

        // np/hero içerik durumuna göre otomatik gizlenir; kullanıcı gizleyemez.
        if (card.hideable) {
            val hide = TextView(activity)
            hide.text = activity.getString(R.string.home_hide_card)
            hide.setTextColor(activity.getColor(R.color.umay_on_accent))
            hide.textSize = 11f
            hide.typeface = Typeface.DEFAULT_BOLD
            hide.gravity = Gravity.CENTER
            hide.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8))
            hide.setOnClickListener {
                hide(activity, card.key, true)
                cardView.visibility = View.GONE
                applySpacing(activity, parent)
                dismissPopup()
                Toast.makeText(activity, R.string.home_hidden_toast, Toast.LENGTH_SHORT).show()
            }
            val hlp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            hlp.marginStart = dp(activity, 6)
            bar.addView(hide, hlp)
        }

        val close = button(activity, "✕", 34, 13f, accent = false) { dismissPopup() }
        bar.addView(close)

        return bar
    }

    private fun button(
        activity: Activity,
        text: String,
        sizeDp: Int,
        textSize: Float,
        accent: Boolean,
        onClick: () -> Unit
    ): TextView {
        val tv = TextView(activity)
        tv.text = text
        tv.textSize = textSize
        tv.gravity = Gravity.CENTER
        tv.typeface = Typeface.DEFAULT_BOLD
        tv.setTextColor(activity.getColor(R.color.umay_on_accent))
        tv.setOnClickListener { onClick() }
        val lp = LinearLayout.LayoutParams(dp(activity, sizeDp), dp(activity, 34))
        lp.marginEnd = dp(activity, 4)
        tv.layoutParams = lp
        return tv
    }

    /** dir=true yukarı, false aşağı. */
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

    private fun haptic(v: View) {
        try {
            v.performHapticFeedback(
                if (android.os.Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.LONG_PRESS
                else HapticFeedbackConstants.VIRTUAL_KEY
            )
        } catch (_: Throwable) {
        }
    }

    private fun dp(c: Context, value: Int): Int =
        (value * c.resources.displayMetrics.density).toInt()

    fun orderJson(c: Context): String = order(c).joinToString(",")
}
