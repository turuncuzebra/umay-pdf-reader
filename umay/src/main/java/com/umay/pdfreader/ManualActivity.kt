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
 * - Arama, PDF ile birlikte üretilen `legal/kullanim-kilavugu-index.json`
 *   dizini üzerinde çalışır. Türkçe karakterler sadeleştirilerek aranır.
 * - Eşleşen her sayfa bir sonuçtur: sayfa numarası çipleri gösterilir,
 *   "Önceki / İleri" ile sonuçlar arasında geçilir ve ilgili sayfaya atlanır.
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManualBinding.inflate(layoutInflater)
        setContentView(binding.root)
        EdgeToEdge.apply(this, binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSearch.setOnClickListener { runSearch() }
        binding.btnNextMatch.setOnClickListener { stepMatch(+1) }
        binding.btnPrevMatch.setOnClickListener { stepMatch(-1) }
        binding.btnPrevPage.setOnClickListener { showPage(currentPage - 1) }
        binding.btnNextPage.setOnClickListener { showPage(currentPage + 1) }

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

        loadIndex()
        exec.execute { openManual() }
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
            val targetW = (resources.displayMetrics.widthPixels * 1.15f).toInt().coerceAtLeast(720)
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
        binding.scrollPage.scrollTo(0, 0)

        val cached = cache.get(p)
        if (cached != null) {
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
                        binding.pageImage.setImageBitmap(bmp)
                        binding.scrollPage.scrollTo(0, 0)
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
        if (jump) showPage(m.page - 1)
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
