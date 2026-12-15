package com.umay.pdfreader

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.umay.pdfreader.core.EdgeToEdge
import com.umay.pdfreader.databinding.ActivityManualBinding
import com.umay.pdfreader.tts.TtsManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Uygulama içi detaylı kullanım kılavuzu (PDF).
 *
 * - PDF, `assets/legal/kullanim-kilavuzu.pdf` içinden önbelleğe kopyalanır ve
 *   Android [PdfRenderer] ile sayfa sayfa çizilir; internet gerekmez.
 * - Sayfa iki parmakla büyütülebilir, sürükleyerek kaydırılabilir; +/- ve
 *   "Sığdır" düğmeleri de vardır.
 * - Arama, PDF ile birlikte üretilen `legal/kullanim-kilavugu-index.json`
 *   dizini üzerinde çalışır. Türkçe karakterler sadeleştirilerek aranır.
 * - Eşleşen her sayfa bir sonuçtur: sayfa numarası çipleri gösterilir,
 *   "Önceki / İleri" ile sonuçlar arasında geçilir ve ilgili sayfaya atlanır.
 * - Sesli okuma: Oku/Duraklat/Devam/Durdur. Okuma cümle parçaları hâlinde
 *   yapılır; duraklatınca kalınan parçadan devam eder. Arama sonucu seçilince
 *   o sayfa/sonuç otomatik okunur.
 */
class ManualActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManualBinding
    private val exec = Executors.newSingleThreadExecutor()
    private var renderer: PdfRenderer? = null
    private var pfd: ParcelFileDescriptor? = null
    private var pageCount = 0
    private var currentPage = 0
    private val cache = android.util.LruCache<Int, Bitmap>(4)

    private data class IndexPage(
        val page: Int,
        val section: String,
        val title: String,
        val text: String
    )

    private data class Match(val page: Int, val hits: Int, val snippet: String)

    private val index = ArrayList<IndexPage>()
    private val fullTexts = ArrayList<String>()
    private val foldedTexts = ArrayList<String>()
    private val matches = ArrayList<Match>()
    private val chips = ArrayList<TextView>()
    private var matchIdx = -1

    // ── Sesli okuma durumu ─────────────────────────────────────────────
    private var tts: TtsManager? = null
    private var ttsReady = false
    private var speechState = STATE_STOPPED
    private var speechChunks: List<String> = emptyList()
    private var speechChunkIdx = 0
    private var speechGen = 0
    private var speechPage = 0
    private var speechFromMatch = false
    private var pendingSpeak = false

    companion object {
        private const val STATE_STOPPED = 0
        private const val STATE_PLAYING = 1
        private const val STATE_PAUSED = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManualBinding.inflate(layoutInflater)
        setContentView(binding.root)
        EdgeToEdge.apply(this, binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSearch.setOnClickListener { runSearch() }
        binding.btnNextMatch.setOnClickListener { stepMatch(+1) }
        binding.btnPrevMatch.setOnClickListener { stepMatch(-1) }
        binding.btnPrevPage.setOnClickListener {
            stopSpeech(silent = true)
            showPage(currentPage - 1)
        }
        binding.btnNextPage.setOnClickListener {
            stopSpeech(silent = true)
            showPage(currentPage + 1)
        }

        // TTS: Oku / Duraklat / Devam / Durdur
        binding.btnTtsPlay.setOnClickListener { toggleSpeech() }
        binding.btnTtsStop.setOnClickListener { stopSpeech(silent = false) }

        // Yakınlaştırma düğmeleri
        binding.pageImage.onZoomChanged = { pct ->
            binding.zoomLabel.text = getString(R.string.manual_zoom_percent, pct)
        }
        binding.btnZoomIn.setOnClickListener { binding.pageImage.zoomIn() }
        binding.btnZoomOut.setOnClickListener { binding.pageImage.zoomOut() }
        binding.btnZoomReset.setOnClickListener { binding.pageImage.resetZoom() }

        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                runSearch()
                true
            } else false
        }
        // Metin değişince eski sonuçların sayfa numaraları yanıltmasın.
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (matches.isNotEmpty() && s.isNullOrBlank()) clearMatches()
            }
        })

        binding.searchStatus.text = getString(R.string.manual_loading)
        binding.btnPrevMatch.alpha = 0.45f
        binding.btnNextMatch.alpha = 0.45f
        binding.zoomLabel.text = getString(R.string.manual_zoom_percent, 100)

        initTts()
        loadIndex()
        exec.execute { openManual() }
    }

    // ── Sesli okuma ────────────────────────────────────────────────────

    private fun initTts() {
        try {
            tts = TtsManager(
                this,
                { ok -> runOnUiThread {
                    ttsReady = ok
                    if (ok && pendingSpeak && speechState == STATE_PLAYING) {
                        pendingSpeak = false
                        speakChunk()
                    } else updateSpeechUi()
                } },
                { id -> runOnUiThread { onChunkFinished(id) } },
                { id -> runOnUiThread { onChunkFinished(id) } }
            )
        } catch (t: Throwable) {
            tts = null
            ttsReady = false
        }
        updateSpeechUi()
    }

    /** Metni cümle sınırlarına göre ~240 karakterlik parçalara ayırır. */
    private fun splitForSpeech(text: String): List<String> {
        val clean = text.replace('\n', ' ').replace(Regex("\\s+"), " ").trim()
        if (clean.isEmpty()) return emptyList()
        val sentences = ArrayList<String>()
        var start = 0
        var i = 0
        while (i < clean.length) {
            val ch = clean[i]
            if (ch == '.' || ch == '!' || ch == '?' || ch == ':' || ch == ';') {
                var j = i + 1
                while (j < clean.length && clean[j] == ' ') j++
                if (i + 1 - start >= 20) {
                    sentences.add(clean.substring(start, i + 1).trim())
                    start = j
                }
                i = j
            } else i++
        }
        if (start < clean.length) sentences.add(clean.substring(start).trim())
        if (sentences.isEmpty()) sentences.add(clean)

        val chunks = ArrayList<String>()
        val sb = StringBuilder()
        fun flush() {
            val t = sb.toString().trim()
            if (t.isNotEmpty()) chunks.add(t)
            sb.setLength(0)
        }
        for (s in sentences) {
            if (s.isEmpty()) continue
            if (s.length > 240) {
                flush()
                var p = 0
                while (p < s.length) {
                    var end = minOf(p + 220, s.length)
                    if (end < s.length) {
                        val cut = s.lastIndexOf(' ', end)
                        if (cut > p + 60) end = cut
                    }
                    chunks.add(s.substring(p, end).trim())
                    p = end
                }
                continue
            }
            if (sb.isNotEmpty() && sb.length + s.length + 1 > 240) flush()
            if (sb.isNotEmpty()) sb.append(' ')
            sb.append(s)
        }
        flush()
        return chunks
    }

    private fun pageSpeechText(pageIdx: Int): String {
        val raw = fullTexts.getOrNull(pageIdx) ?: ""
        return raw.replace(" · ", ". ")
    }

    private fun speakPage(pageIdx: Int, match: Match?) {
        if (pageIdx !in 0 until pageCount) return
        speechGen++
        // v5.26 — Önceki sayfanın/sonucun sesi TTS kuyruğunda kalmasın;
        // aksi hâlde yeni açılan sayfa yerine eski metin okunuyordu.
        pendingSpeak = false
        try { tts?.stop() } catch (_: Throwable) {}
        speechPage = pageIdx
        speechFromMatch = match != null
        val body = pageSpeechText(pageIdx)
        val text = if (match != null) {
            getString(R.string.manual_search_hit, match.page) + ". " +
                match.snippet.replace("…", " ").trim() + ". " + body
        } else body
        val list = splitForSpeech(text)
        if (list.isEmpty()) {
            Toast.makeText(this, R.string.manual_tts_wait, Toast.LENGTH_SHORT).show()
            return
        }
        speechChunks = list
        speechChunkIdx = 0
        speechState = STATE_PLAYING
        pendingSpeak = !ttsReady
        updateSpeechUi()
        if (ttsReady) speakChunk()
    }

    private fun speakChunk() {
        if (speechState != STATE_PLAYING) return
        if (speechChunkIdx !in speechChunks.indices) {
            speechState = STATE_STOPPED
            speechChunks = emptyList()
            speechChunkIdx = 0
            updateSpeechUi()
            return
        }
        val manager = tts
        if (manager == null || !ttsReady) {
            pendingSpeak = true
            updateSpeechUi()
            return
        }
        pendingSpeak = false
        manager.speak(speechChunks[speechChunkIdx], "manual-$speechGen-$speechChunkIdx")
    }

    private fun onChunkFinished(utteranceId: String?) {
        if (utteranceId == null || !utteranceId.startsWith("manual-")) return
        val gen = utteranceId.removePrefix("manual-").substringBefore('-').toIntOrNull() ?: return
        if (gen != speechGen || speechState != STATE_PLAYING) return
        speechChunkIdx++
        if (speechChunkIdx >= speechChunks.size) {
            speechState = STATE_STOPPED
            speechChunks = emptyList()
            speechChunkIdx = 0
            updateSpeechUi()
            return
        }
        speakChunk()
    }

    private fun toggleSpeech() {
        when (speechState) {
            STATE_PLAYING -> {
                // Duraklat: kalınan cümle parçası korunur (devam edince oradan başlar).
                speechState = STATE_PAUSED
                pendingSpeak = false
                try { tts?.stop() } catch (_: Throwable) {}
                updateSpeechUi()
            }
            STATE_PAUSED -> {
                if (speechChunks.isEmpty() || speechChunkIdx !in speechChunks.indices) {
                    speechState = STATE_STOPPED
                    toggleSpeech()
                    return
                }
                speechState = STATE_PLAYING
                pendingSpeak = !ttsReady
                updateSpeechUi()
                if (ttsReady) speakChunk()
            }
            else -> {
                val pg = currentPage
                val activeMatch = if (
                    matches.isNotEmpty() && matchIdx in matches.indices &&
                    matches[matchIdx].page == pg + 1
                ) matches[matchIdx] else null
                speakPage(pg, activeMatch)
            }
        }
    }

    private fun stopSpeech(silent: Boolean) {
        speechGen++
        speechState = STATE_STOPPED
        pendingSpeak = false
        speechChunks = emptyList()
        speechChunkIdx = 0
        speechFromMatch = false
        try { tts?.stop() } catch (_: Throwable) {}
        updateSpeechUi()
        if (!silent) binding.ttsStatus.text = getString(R.string.manual_tts_stopped)
    }

    private fun updateSpeechUi() {
        binding.btnTtsPlay.text = when (speechState) {
            STATE_PLAYING -> getString(R.string.manual_tts_pause)
            STATE_PAUSED -> getString(R.string.manual_tts_resume)
            else -> getString(R.string.manual_tts_play)
        }
        binding.btnTtsStop.alpha = if (speechState == STATE_STOPPED) 0.45f else 1f
        binding.ttsStatus.text = when {
            speechState != STATE_STOPPED -> getString(
                if (speechFromMatch) R.string.manual_tts_result else R.string.manual_tts_page,
                speechPage + 1
            )
            tts == null -> ""
            !ttsReady -> getString(R.string.manual_tts_wait)
            else -> getString(R.string.manual_tts_ready)
        }
    }

    // ── PDF ────────────────────────────────────────────────────────────

    private fun openManual() {
        try {
            val file = File(cacheDir, "manual/kullanim-kilavuzu.pdf")
            file.parentFile?.mkdirs()
            copyManualPdf(file)
            if (file.length() < 1024L) throw java.io.FileNotFoundException("kullanim-kilavuzu.pdf")
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            pfd = descriptor
            val r = PdfRenderer(descriptor)
            renderer = r
            pageCount = r.pageCount
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                binding.searchStatus.text = ""
                showPage(0)
            }
        } catch (t: Throwable) {
            android.util.Log.e("UmayManual", "openManual failed: " + t.javaClass.name + ": " + t.message, t)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                binding.searchStatus.text = ""
                Toast.makeText(this, R.string.manual_open_error, Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    /**
     * PDF'yi APK'dan önbelleğe kopyalar. Önce AssetManager denenir; bazı cihazlarda
     * AssetManager büyük varlığı bulamazsa APK zip girdileri taranarak kopyalanır.
     */
    private fun copyManualPdf(dest: File) {
        try {
            assets.open("legal/kullanim-kilavuzu.pdf").use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            if (dest.length() > 1024L) return
        } catch (_: Throwable) {
        }
        if (dest.exists()) dest.delete()
        if (extractManualPdf(dest)) return
        throw java.io.FileNotFoundException("legal/kullanim-kilavuzu.pdf")
    }

    /** APK içindeki kılavuz PDF girdisini adıyla eşleştirip önbelleğe kopyalar. */
    private fun extractManualPdf(dest: File): Boolean {
        val apks = ArrayList<String>()
        applicationInfo.sourceDir?.let { apks.add(it) }
        applicationInfo.splitSourceDirs?.let { for (p in it) apks.add(p) }
        for (apk in apks) {
            try {
                java.util.zip.ZipFile(apk).use { zip ->
                    val en = zip.entries()
                    while (en.hasMoreElements()) {
                        val e = en.nextElement()
                        if (e.name.endsWith("/kullanim-kilavugu.pdf")) {
                            zip.getInputStream(e).use { input ->
                                dest.outputStream().use { output -> input.copyTo(output) }
                            }
                            if (dest.length() > 1024L) return true
                        }
                    }
                }
            } catch (_: Throwable) {
            }
        }
        return false
    }

    /** Arama dizinini okur; AssetManager başarısız olursa APK girdisinden okur. */
    private fun readIndexJson(): String {
        val rel = "legal/kullanim-kilavugu-index.json"
        try {
            val txt = assets.open(rel).use { it.readBytes().toString(Charsets.UTF_8) }
            if (txt.isNotEmpty()) return txt
        } catch (_: Throwable) {
        }
        val apks = ArrayList<String>()
        applicationInfo.sourceDir?.let { apks.add(it) }
        applicationInfo.splitSourceDirs?.let { for (p in it) apks.add(p) }
        for (apk in apks) {
            try {
                java.util.zip.ZipFile(apk).use { zip ->
                    val en = zip.entries()
                    while (en.hasMoreElements()) {
                        val e = en.nextElement()
                        if (e.name.endsWith("/kullanim-kilavugu-index.json")) {
                            zip.getInputStream(e).use { return it.readBytes().toString(Charsets.UTF_8) }
                        }
                    }
                }
            } catch (_: Throwable) {
            }
        }
        return ""
    }

    private fun renderPage(idx: Int): Bitmap? {
        val r = renderer ?: return null
        var page: PdfRenderer.Page? = null
        return try {
            page = r.openPage(idx)
            val pg = page
            // Yakınlaştırmada yazılar seçilsin diye ekran genişliğinin ~1.25 katı çözünürlük
            val targetW = (resources.displayMetrics.widthPixels * 1.25f).toInt().coerceAtLeast(720)
            val targetH = (targetW * pg.height / pg.width.toFloat()).toInt().coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(Color.WHITE)
            pg.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bmp
        } catch (t: Throwable) {
            null
        } finally {
            try { page?.close() } catch (_: Throwable) {}
        }
    }

    private fun showPage(index: Int) {
        if (pageCount <= 0) return
        val p = index.coerceIn(0, pageCount - 1)
        currentPage = p
        val info = getString(R.string.manual_page_info, p + 1, pageCount)
        binding.pageInfo.text = info
        binding.pageInfoBottom.text = info
        binding.btnPrevPage.isEnabled = p > 0
        binding.btnNextPage.isEnabled = p < pageCount - 1
        binding.btnPrevPage.alpha = if (p > 0) 1f else 0.4f
        binding.btnNextPage.alpha = if (p < pageCount - 1) 1f else 0.4f

        val cached = cache.get(p)
        if (cached != null) {
            binding.pageImage.resetZoom()
            binding.pageImage.setImageBitmap(cached)
            return
        }
        binding.pageImage.setImageBitmap(null)
        val generation = p
        exec.execute {
            val bmp = renderPage(generation)
            if (bmp != null) {
                cache.put(generation, bmp)
                runOnUiThread {
                    if (!isFinishing && !isDestroyed && currentPage == generation) {
                        binding.pageImage.resetZoom()
                        binding.pageImage.setImageBitmap(bmp)
                    }
                }
            }
        }
    }

    // ── Dizin + arama ──────────────────────────────────────────────────

    private fun loadIndex() {
        try {
            val raw = readIndexJson()
            val arr = JSONObject(raw).optJSONArray("pages") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val pg = IndexPage(
                    page = o.optInt("page", i + 1),
                    section = o.optString("section", ""),
                    title = o.optString("title", ""),
                    text = o.optString("text", "")
                )
                index.add(pg)
                val full = listOf(pg.section, pg.title, pg.text)
                    .filter { it.isNotBlank() }.joinToString(" · ")
                fullTexts.add(full)
                foldedTexts.add(fold(full))
            }
        } catch (t: Throwable) {
            android.util.Log.e("UmayManual", "loadIndex failed", t)
            // Dizin yoksa arama sessizce sonuçsuz kalır; PDF yine açılır.
        }
    }

    private fun fold(s: String): String {
        val lower = s.lowercase(Locale("tr"))
        val sb = StringBuilder(lower.length)
        for (ch in lower) {
            sb.append(
                when (ch) {
                    'ı', 'î', 'i' -> 'i'
                    'ş' -> 's'
                    'ğ' -> 'g'
                    'ü', 'û' -> 'u'
                    'ö' -> 'o'
                    'ç' -> 'c'
                    'â' -> 'a'
                    'é' -> 'e'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    private fun countOccurrences(hay: String, needle: String): Int {
        if (needle.isEmpty()) return 0
        var count = 0
        var from = 0
        while (true) {
            val pos = hay.indexOf(needle, from)
            if (pos < 0) break
            count++
            from = pos + needle.length
        }
        return count
    }

    private fun collect(phrase: String, tokens: List<String>, requireAll: Boolean): ArrayList<Match> {
        val found = ArrayList<Match>()
        for (i in index.indices) {
            val hay = foldedTexts[i]
            val tokenHits = tokens.sumOf { countOccurrences(hay, it) }
            val phraseHits = countOccurrences(hay, phrase)
            val ok = if (requireAll) tokens.all { hay.contains(it) } else tokenHits > 0
            if (!ok) continue
            var pos = hay.indexOf(phrase)
            if (pos < 0) pos = tokens.firstNotNullOfOrNull { t -> hay.indexOf(t).takeIf { it >= 0 } } ?: 0
            val original = fullTexts[i]
            val start = (pos - 34).coerceAtLeast(0)
            val end = (pos + phrase.length + 70).coerceAtMost(original.length)
            val raw = original.substring(start, end).replace('\n', ' ').replace(Regex("\\s+"), " ").trim()
            val snippet = (if (start > 0) "…" else "") + raw + (if (end < original.length) "…" else "")
            val hits = if (phraseHits > 0) phraseHits else tokenHits.coerceAtLeast(1)
            found.add(Match(index[i].page, hits, snippet))
        }
        return found
    }

    private fun runSearch() {
        hideKeyboard()
        val q = binding.searchInput.text.toString().trim()
        if (q.length < 2) {
            clearMatches()
            binding.searchStatus.text = getString(R.string.manual_search_empty)
            return
        }
        val phrase = fold(q).trim()
        val tokens = phrase.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) {
            clearMatches()
            binding.searchStatus.text = getString(R.string.manual_search_empty)
            return
        }
        var found = collect(phrase, tokens, requireAll = true)
        if (found.isEmpty() && tokens.size > 1) found = collect(phrase, tokens, requireAll = false)
        matches.clear()
        matches.addAll(found)
        matchIdx = if (matches.isEmpty()) -1 else 0
        rebuildChips()
        if (matches.isEmpty()) {
            stopSpeech(silent = true)
            binding.searchStatus.text = getString(R.string.manual_search_none, q)
            binding.searchSnippet.visibility = View.GONE
            return
        }
        updateMatchUi(jump = true)
    }

    private fun clearMatches() {
        matches.clear()
        matchIdx = -1
        chips.clear()
        binding.matchChips.removeAllViews()
        binding.searchSnippet.visibility = View.GONE
        binding.searchStatus.text = ""
        binding.btnPrevMatch.alpha = 0.45f
        binding.btnNextMatch.alpha = 0.45f
    }

    private fun stepMatch(delta: Int) {
        if (matches.isEmpty()) return
        matchIdx = (matchIdx + delta + matches.size) % matches.size
        updateMatchUi(jump = true)
    }

    private fun updateMatchUi(jump: Boolean) {
        val m = matches[matchIdx]
        binding.searchStatus.text = getString(
            R.string.manual_search_status, matches.size, matchIdx + 1, matches.size
        )
        binding.searchSnippet.text =
            getString(R.string.manual_search_hit, m.page) + " — " + m.snippet
        binding.searchSnippet.visibility = View.VISIBLE
        binding.btnPrevMatch.alpha = 1f
        binding.btnNextMatch.alpha = 1f
        highlightChips()
        if (jump) {
            showPage(m.page - 1)
            // Arama sonucu: eşleşen sayfa/sonuç otomatik okunur (Duraklat/Durdur ile kontrol edilir).
            speakPage(m.page - 1, m)
        }
    }

    private fun dp(v: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics
    ).toInt()

    private fun chipBackground(selected: Boolean): GradientDrawable {
        val d = GradientDrawable()
        d.cornerRadius = dp(18).toFloat()
        if (selected) {
            d.setColor(ContextCompat.getColor(this, R.color.umay_orange))
            d.setStroke(dp(1), ContextCompat.getColor(this, R.color.umay_orange))
        } else {
            d.setColor(ContextCompat.getColor(this, R.color.umay_panel2))
            d.setStroke(dp(1), ContextCompat.getColor(this, R.color.umay_border))
        }
        return d
    }

    private fun rebuildChips() {
        chips.clear()
        binding.matchChips.removeAllViews()
        for (i in matches.indices) {
            val tv = TextView(this)
            tv.text = getString(R.string.manual_search_hit, matches[i].page)
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            tv.setPadding(dp(14), dp(8), dp(14), dp(8))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.marginEnd = dp(6)
            tv.layoutParams = lp
            tv.isClickable = true
            tv.setOnClickListener {
                if (i in matches.indices) {
                    matchIdx = i
                    updateMatchUi(jump = true)
                }
            }
            binding.matchChips.addView(tv)
            chips.add(tv)
        }
        highlightChips()
    }

    private fun highlightChips() {
        for (i in chips.indices) {
            val selected = i == matchIdx
            val tv = chips[i]
            tv.background = chipBackground(selected)
            tv.setTextColor(
                ContextCompat.getColor(
                    this, if (selected) R.color.umay_on_accent else R.color.umay_text
                )
            )
        }
    }

    private fun hideKeyboard() {
        try {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(binding.searchInput.windowToken, 0)
        } catch (_: Throwable) {
        }
        binding.searchInput.clearFocus()
    }

    override fun onDestroy() {
        try {
            speechGen++
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {}
        tts = null
        try {
            exec.execute {
                try { renderer?.close() } catch (_: Throwable) {}
                try { pfd?.close() } catch (_: Throwable) {}
            }
        } catch (_: Throwable) {
        }
        try { exec.shutdown() } catch (_: Throwable) {}
        cache.evictAll()
        super.onDestroy()
    }
}
