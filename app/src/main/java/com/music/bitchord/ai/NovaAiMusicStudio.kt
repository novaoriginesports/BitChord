package com.music.bitchord.ai

import com.music.bitchord.data.YtMusicRepository
import com.music.bitchord.data.model.PlaylistPrivacy
import com.music.bitchord.data.model.SearchFilter
import com.music.bitchord.data.model.SearchResult
import com.music.bitchord.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class NovaAiPlaylistDraft(
    val name: String,
    val songs: List<Song>,
    val unmatched: List<String>,
    val modeLabel: String,
)

object NovaAiMusicStudio {
    private data class Suggestion(val title: String, val artist: String)

    suspend fun generatePlaylist(
        prompt: String,
        djSet: Boolean,
        useLocalModel: Boolean,
        localEngine: NativeLlamaNovaChatEngine,
        onlineSource: NovaOnlineGatewaySource,
        onProgress: (String) -> Unit = {},
    ): NovaAiPlaylistDraft = withContext(Dispatchers.IO) {
        val idea = prompt.trim()
        require(idea.length in 3..500) { "Describe the vibe in 3 to 500 characters." }

        val system = buildString {
            append("You are NOVA MUSIC's expert music curator. Return exactly one valid JSON object, no markdown or prose. ")
            append("Schema: {\"playlist_name\":\"short name\",\"songs\":[{\"title\":\"exact track title\",\"artist\":\"primary artist\"}]}. ")
            append("Return 8 to 14 real released songs available in YouTube Music. Never invent songs, artists, remixes, or collaborations. ")
            if (djSet) append("Design a DJ energy arc: opener, rising build, peak and satisfying closer. Keep adjacent tracks stylistically compatible. ")
            else append("Build a coherent playlist matching the requested mood, language, era and artists. ")
            append("Only include playlist_name and songs fields.")
        }

        onProgress(if (djSet) "NOVA AI is designing the DJ set…" else "NOVA AI is curating your playlist…")
        val response = StringBuilder()
        if (useLocalModel) {
            val chatPrompt = buildString {
                append("<|im_start|>system\n")
                append(system)
                append("\n<|im_end|>\n<|im_start|>user\n")
                append(idea)
                append("\n<|im_end|>\n<|im_start|>assistant\n")
            }
            localEngine.streamReply(chatPrompt).collect { token ->
                if (response.length < MAX_RESPONSE_CHARS) response.append(token)
            }
        } else {
            onlineSource.streamReply(listOf(
                NovaAiMessage("system", system),
                NovaAiMessage("user", idea),
            )).collect { token ->
                if (response.length < MAX_RESPONSE_CHARS) response.append(token)
            }
        }

        val cleaned = response.toString().trim()
            .removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) throw IllegalStateException("NOVA AI did not return valid playlist data. Try again.")
        val root = JSONObject(cleaned.substring(start, end + 1))
        val name = root.optString("playlist_name").trim().take(80)
            .ifBlank { if (djSet) "NOVA DJ Set" else "NOVA Mix" }
        val rawSongs = root.optJSONArray("songs")
            ?: throw IllegalStateException("NOVA AI returned no song list.")
        val suggestions = buildList {
            for (i in 0 until minOf(rawSongs.length(), MAX_TRACKS)) {
                val item = rawSongs.optJSONObject(i) ?: continue
                val title = item.optString("title").trim().take(160)
                val artist = item.optString("artist").trim().take(120)
                if (title.isNotBlank() && artist.isNotBlank()) add(Suggestion(title, artist))
            }
        }.distinctBy { (it.title + "|" + it.artist).lowercase() }
        if (suggestions.isEmpty()) throw IllegalStateException("NOVA AI did not suggest any usable tracks.")

        val resolved = mutableListOf<Song>()
        val unmatched = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        suggestions.forEachIndexed { index, suggestion ->
            onProgress("Finding ${index + 1}/${suggestions.size}: ${suggestion.title}")
            val results = runCatching {
                YtMusicRepository.search("${suggestion.title} ${suggestion.artist}", SearchFilter.SONGS).getOrThrow()
            }.getOrNull()
            val match = results?.firstNotNullOfOrNull { row ->
                when (row) {
                    is SearchResult.TopTrack -> row.song
                    is SearchResult.Track -> row.song
                    is SearchResult.Browse -> null
                }
            }
            if (match == null) unmatched += "${suggestion.title} — ${suggestion.artist}"
            else if (seen.add(match.videoId)) resolved += match
        }
        if (resolved.isEmpty()) throw IllegalStateException("No suggested tracks could be found in YouTube Music.")
        onProgress("Ready: ${resolved.size} real tracks matched.")
        NovaAiPlaylistDraft(name, resolved, unmatched, if (djSet) "AI DJ set" else "AI playlist")
    }

    suspend fun savePrivatePlaylist(draft: NovaAiPlaylistDraft): Result<String> = withContext(Dispatchers.IO) {
        if (draft.songs.isEmpty()) return@withContext Result.failure(IllegalArgumentException("No matched songs to save."))
        YtMusicRepository.createPlaylist(
            title = draft.name,
            privacy = PlaylistPrivacy.PRIVATE,
            videoIds = draft.songs.map { it.videoId }.distinct(),
        )
    }

    private const val MAX_TRACKS = 16
    private const val MAX_RESPONSE_CHARS = 24_000
}
