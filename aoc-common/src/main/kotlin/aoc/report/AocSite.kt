package aoc.report

import aoc.input.ROOT_FOLDER
import aoc.input.SESSION_ID
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Tools for downloading content from the AOC site. */
object AocSite {
    private const val MIN_LEADERBOARD_REFRESH_MILLIS = 1000 * 60 * 1
    /** Identifies this tool to the AOC site, as its automation guidelines ask. */
    private const val USER_AGENT = "github.com/triathematician/advent-of-code"

    /** The site says its global stats update every few minutes. */
    private const val MIN_STATS_REFRESH_MILLIS = 1000 * 60 * 5

    /**
     * Get private leaderboards, personal times (`personaltimes.txt`) and global stats (`stats.txt`).
     * Failures are reported but don't stop the caller.
     */
    fun getLeaderboards(year: Int) {
        tryDownload("leaderboards") {
            download(year, "leaderboard/private/view/917872.json", "site/stats/leaderboard.json", MIN_LEADERBOARD_REFRESH_MILLIS)
            download(year, "leaderboard/private/view/3240090.json", "site/stats/leaderboard2.json", MIN_LEADERBOARD_REFRESH_MILLIS)
        }
        tryDownload("personal times") {
            download(year, "leaderboard/self", "site/stats/personaltimes.txt", MIN_LEADERBOARD_REFRESH_MILLIS) {
                pageText(it, expect = "personal leaderboard times")
            }
        }
        tryDownload("global stats") {
            download(year, "stats", "site/stats/stats.txt", MIN_STATS_REFRESH_MILLIS) {
                pageText(it, expect = "completion statistics")
            }
        }
    }

    private fun tryDownload(what: String, op: () -> Unit) {
        try {
            op()
        } catch (x: AocSiteException) {
            println("Could not get $what: ${x.message}")
        }
    }

    /**
     * Get text from the AOC site, cached in a local resource file and downloaded again only when older than [refreshTime].
     * The [convert] function turns the downloaded text into what is saved, and may throw [AocSiteException] to reject it.
     * If the download fails, falls back to the cached copy, or throws [AocSiteException] when there is none.
     */
    fun download(year: Int, aocPath: String, locPath: String, refreshTime: Int, convert: (String) -> String = { it }): String {
        val ts = System.currentTimeMillis()
        val file = resourceFile(year, locPath)
        if (!file.exists() || ts - file.lastModified() > refreshTime) {
            try {
                val text = convert(readAocText(year, aocPath))
                file.parentFile.mkdirs()
                file.writeText(text)
                println("Successfully downloaded $locPath from $aocPath - ${file.absolutePath}.")
                return text
            } catch (x: AocSiteException) {
                if (!file.exists()) throw x
                println("${x.message} Using cached copy of $locPath.")
            }
        }
        return file.readText()
    }

    //region HTTP calls

    /** Read a page from the AOC site, e.g. `day/3` or `day/3/input`. Throws [AocSiteException] on any non-200 response. */
    fun readAocText(year: Int, path: String): String {
        val url = URL("https://adventofcode.com/$year/$path")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            setRequestProperty("Cookie", "session=$SESSION_ID")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        val code = connection.responseCode
        if (code == HttpURLConnection.HTTP_OK) {
            return connection.inputStream.bufferedReader().use { it.readText() }
        }
        val body = connection.errorStream?.bufferedReader()?.use { it.readText() }?.trim().orEmpty()
        val hint = when {
            code in 300..399 || code == 400 || "log in" in body ->
                "The session cookie in cookie.txt is missing or expired: copy a fresh one from your browser."
            code == 404 -> "Not found: the puzzle may not be unlocked yet."
            else -> body.take(200)
        }
        throw AocSiteException("GET $url returned HTTP $code. $hint")
    }

    //endregion

    //region page text

    /**
     * The text of an AOC page's `<main>` content, as a browser shows it: paragraphs on their own lines, `<pre>` blocks
     * kept as laid out. Throws [AocSiteException] if the text doesn't contain [expect], e.g. a login prompt instead.
     */
    fun pageText(html: String, expect: String): String {
        val main = html.substringAfter("<main>", html).substringBefore("</main>")
        val pre = Regex("<pre[^>]*>(.*?)</pre>", RegexOption.DOT_MATCHES_ALL)
        val parts = mutableListOf<String>()
        var pos = 0
        pre.findAll(main).forEach {
            parts += flowText(main.substring(pos, it.range.first))
            parts += it.groupValues[1].stripTags().trimEnd()
            pos = it.range.last + 1
        }
        parts += flowText(main.substring(pos))
        val text = parts.filter { it.isNotBlank() }.joinToString("\n\n") + "\n"
        if (expect !in text) throw AocSiteException("Page doesn't contain '$expect': is the session cookie in cookie.txt expired?")
        return text
    }

    /** Text outside `<pre>`, with whitespace collapsed and each paragraph or heading on its own line. */
    private fun flowText(html: String) = html.split(Regex("</p>|</h\\d>|<br\\s*/?>|</li>"))
        .map { it.stripTags().replace(Regex("\\s+"), " ").trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n\n")

    private fun String.stripTags() = replace(Regex("<script.*?</script>", RegexOption.DOT_MATCHES_ALL), "")
        .replace(Regex("<[^>]+>"), "")
        .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
        .replace("&nbsp;", " ").replace("&amp;", "&")

    //endregion

    /** The [ROOT_FOLDER] that holds all the year projects, found by walking up from the working directory. */
    fun rootFolder(): File {
        val start = File("").absoluteFile
        return generateSequence(start) { it.parentFile }.firstOrNull { it.name == ROOT_FOLDER }
            ?: error("No '$ROOT_FOLDER' folder above the working directory $start.")
    }

    fun rootDir(year: Int) = File(rootFolder(), "aoc-$year")

    fun resourceFile(year: Int, locPath: String) =
        File(rootDir(year), "src/main/resources/aoc/$locPath")

    fun readLeaderboard(year: Int, locPath: String): AocLeaderboard {
        val json = resourceFile(year, locPath).readText()
        return ObjectMapper()
            .registerModule(KotlinModule.Builder().build())
            .readValue(json)
    }
}

/** A request to the AOC site that failed, with a message saying why. */
class AocSiteException(message: String) : IllegalStateException(message)