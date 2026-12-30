package com.beatwave.music.desktop

import com.sun.net.httpserver.HttpServer
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.parameters
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.awt.Desktop
import java.net.InetSocketAddress
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

@Serializable
internal data class SpotifyPlaylistSummary(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val images: List<SpotifyImage> = emptyList(),
    val tracks: SpotifyTrackCount = SpotifyTrackCount(),
    val owner: SpotifyOwner = SpotifyOwner(),
)

@Serializable
internal data class SpotifyImage(val url: String = "")

@Serializable
internal data class SpotifyTrackCount(val total: Int = 0)

@Serializable
internal data class SpotifyOwner(@SerialName("display_name") val displayName: String = "")

@Serializable
internal data class SpotifyPlaylistTrackItem(val track: SpotifyTrackDto? = null)

@Serializable
internal data class SpotifyTrackDto(
    val id: String? = null,
    val name: String = "",
    val artists: List<SpotifyArtistDto> = emptyList(),
    val album: SpotifyAlbumDto = SpotifyAlbumDto(),
    @SerialName("duration_ms") val durationMs: Long = 0L,
)

@Serializable
internal data class SpotifyArtistDto(val name: String = "")

@Serializable
internal data class SpotifyAlbumDto(
    val name: String = "",
    val images: List<SpotifyImage> = emptyList(),
)

@Serializable
private data class SpotifyPlaylistsPage(
    val items: List<SpotifyPlaylistSummary> = emptyList(),
    val next: String? = null,
)

@Serializable
private data class SpotifyTracksPage(
    val items: List<SpotifyPlaylistTrackItem> = emptyList(),
    val next: String? = null,
)

@Serializable
private data class SpotifyTokenResponse(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long = 3600L,
)

/**
 * Real Spotify OAuth 2.0 PKCE client for BeatWave PC.
 * Uses local loopback callback (http://127.0.0.1:8888/callback) — zero client secret needed.
 * Tokens are persisted via Windows DPAPI protection when available.
 */
internal object DesktopSpotifyPlaylists {
    const val REDIRECT_URI = "http://127.0.0.1:8888/callback"
    private const val SCOPES = "playlist-read-private playlist-read-collaborative"
    private const val KEY_CLIENT_ID = "spotify_pkce_client_id"
    private const val KEY_ACCESS_TOKEN = "spotify_pkce_access_token"
    private const val KEY_REFRESH_TOKEN = "spotify_pkce_refresh_token"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }
    private val client = HttpClient(CIO)
    private val persistence = DesktopPersistence()

    private val _connected = MutableStateFlow(loadSecret(KEY_ACCESS_TOKEN).isNotBlank())
    val connected: StateFlow<Boolean> = _connected

    private val _playlists = MutableStateFlow<List<SpotifyPlaylistSummary>>(emptyList())
    val playlists: StateFlow<List<SpotifyPlaylistSummary>> = _playlists

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status

    fun savedClientId(): String = persistence.string(KEY_CLIENT_ID, "")

    fun saveClientId(id: String) {
        persistence.saveString(KEY_CLIENT_ID, id.trim())
    }

    fun disconnect() {
        saveSecret(KEY_ACCESS_TOKEN, "")
        saveSecret(KEY_REFRESH_TOKEN, "")
        _connected.value = false
        _playlists.value = emptyList()
        _status.value = "Disconnected from Spotify"
    }

    suspend fun connectWithPkce(clientId: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanId = clientId.trim()
            require(cleanId.isNotBlank()) { "Enter your Spotify Client ID first." }
            saveClientId(cleanId)
            _status.value = "Waiting for Spotify authorization in browser…"

            val verifier = generateCodeVerifier()
            val challenge = codeChallenge(verifier)
            val codeDeferred = CompletableDeferred<String>()

            val server = HttpServer.create(InetSocketAddress("127.0.0.1", 8888), 0)
            server.createContext("/callback") { exchange ->
                val query = exchange.requestURI.rawQuery.orEmpty()
                val params = query.split("&").mapNotNull {
                    val idx = it.indexOf('=')
                    if (idx > 0) it.substring(0, idx) to it.substring(idx + 1) else null
                }.toMap()
                val code = params["code"]
                val error = params["error"]
                val html = if (code != null) {
                    "<html><body style='background:#090B0D;color:#F3F5F7;font-family:sans-serif;text-align:center;padding:60px'><h2>BeatWave connected to Spotify</h2><p>You can close this tab and return to BeatWave PC.</p></body></html>"
                } else {
                    "<html><body style='background:#090B0D;color:#F3F5F7;font-family:sans-serif;text-align:center;padding:60px'><h2>Spotify authorization cancelled</h2><p>${error ?: "No code returned."}</p></body></html>"
                }
                val bytes = html.toByteArray(StandardCharsets.UTF_8)
                exchange.responseHeaders.add("Content-Type", "text/html; charset=utf-8")
                exchange.sendResponseHeaders(200, bytes.size.toLong())
                exchange.responseBody.use { it.write(bytes) }
                if (code != null) codeDeferred.complete(code)
                else codeDeferred.completeExceptionally(IllegalStateException(error ?: "Authorization denied"))
            }
            server.start()

            val authUrl = "https://accounts.spotify.com/authorize" +
                "?client_id=${enc(cleanId)}" +
                "&response_type=code" +
                "&redirect_uri=${enc(REDIRECT_URI)}" +
                "&code_challenge_method=S256" +
                "&code_challenge=${enc(challenge)}" +
                "&scope=${enc(SCOPES)}"

            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(URI(authUrl))
                }
                val code = withTimeoutOrNull(120_000L) { codeDeferred.await() }
                    ?: error("Spotify sign-in timed out after 2 minutes.")

                val tokenResp = client.submitForm(
                    url = "https://accounts.spotify.com/api/token",
                    formParameters = parameters {
                        append("grant_type", "authorization_code")
                        append("code", code)
                        append("redirect_uri", REDIRECT_URI)
                        append("client_id", cleanId)
                        append("code_verifier", verifier)
                    },
                )
                check(tokenResp.status == HttpStatusCode.OK) {
                    "Spotify token exchange failed (HTTP ${tokenResp.status.value})"
                }
                val token = json.decodeFromString<SpotifyTokenResponse>(tokenResp.bodyAsText())
                saveSecret(KEY_ACCESS_TOKEN, token.accessToken)
                token.refreshToken?.let { saveSecret(KEY_REFRESH_TOKEN, it) }
                _connected.value = true
                refreshPlaylists().getOrThrow()
            } finally {
                server.stop(0)
            }
        }
    }

    suspend fun refreshPlaylists(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val token = loadSecret(KEY_ACCESS_TOKEN)
            require(token.isNotBlank()) { "Connect Spotify first." }
            _status.value = "Syncing Spotify playlists…"
            val collected = mutableListOf<SpotifyPlaylistSummary>()
            var nextUrl: String? = "https://api.spotify.com/v1/me/playlists?limit=50"
            while (nextUrl != null && collected.size < 300) {
                val resp = client.get(nextUrl) {
                    header("Authorization", "Bearer $token")
                    header("Accept", "application/json")
                }
                check(resp.status == HttpStatusCode.OK) {
                    if (resp.status == HttpStatusCode.Unauthorized) "Spotify session expired — reconnect."
                    else "Spotify returned HTTP ${resp.status.value}"
                }
                val page = json.decodeFromString<SpotifyPlaylistsPage>(resp.bodyAsText())
                collected += page.items
                nextUrl = page.next
            }
            _playlists.value = collected
            _status.value = "Synced ${collected.size} Spotify playlists"
            collected.size
        }
    }

    suspend fun fetchPlaylistTracks(playlistId: String): Result<List<SpotifyTrackDto>> = withContext(Dispatchers.IO) {
        runCatching {
            val token = loadSecret(KEY_ACCESS_TOKEN)
            require(token.isNotBlank()) { "Connect Spotify first." }
            val resp = client.get("https://api.spotify.com/v1/playlists/$playlistId/tracks") {
                parameter("limit", "100")
                header("Authorization", "Bearer $token")
                header("Accept", "application/json")
            }
            check(resp.status == HttpStatusCode.OK) {
                "Failed to load playlist tracks (HTTP ${resp.status.value})"
            }
            val page = json.decodeFromString<SpotifyTracksPage>(resp.bodyAsText())
            page.items.mapNotNull { it.track }.filter { it.name.isNotBlank() }
        }
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(48)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun codeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(StandardCharsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }

    private fun enc(s: String): String = URLEncoder.encode(s, StandardCharsets.UTF_8)

    private fun saveSecret(key: String, value: String) {
        val encoded = if (value.isBlank()) "" else {
            val raw = value.toByteArray(StandardCharsets.UTF_8)
            val protected = if (DesktopPlatform.isWindows) {
                runCatching { DesktopWindowsCrypto.protect(raw) }.getOrNull() ?: raw
            } else raw
            Base64.getEncoder().encodeToString(protected)
        }
        persistence.saveString(key, encoded)
    }

    private fun loadSecret(key: String): String {
        val stored = persistence.string(key, "")
        if (stored.isBlank()) return ""
        return runCatching {
            val bytes = Base64.getDecoder().decode(stored)
            val raw = if (DesktopPlatform.isWindows) {
                runCatching { DesktopWindowsCrypto.unprotect(bytes) }.getOrNull() ?: bytes
            } else bytes
            String(raw, StandardCharsets.UTF_8)
        }.getOrDefault("")
    }
}
