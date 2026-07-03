package com.salvitamusic.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.salvitamusic.model.Album;
import com.salvitamusic.model.Artist;
import com.salvitamusic.model.Track;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente publico de Deezer.
 * Usa previews oficiales de 30 segundos con portada original del album.
 */
public class DeezerClient implements MusicApiClient {

    /** Endpoint publico de busqueda. */
    private static final String SEARCH_URL = "https://api.deezer.com/search";

    /** Resultados maximos por busqueda. */
    private static final int LIMIT = 18;

    /** Cliente HTTP compartido. */
    private final HttpClient httpClient;

    /**
     * Crea el cliente REST.
     */
    public DeezerClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Busca canciones en Deezer.
     *
     * @param query texto buscado.
     * @return pistas con preview y portada real.
     * @throws IOException si falla la red.
     * @throws InterruptedException si se cancela la busqueda.
     */
    @Override
    public List<Track> search(String query) throws IOException, InterruptedException {
        String safe = query == null ? "" : query.trim();
        if (safe.isBlank()) {
            return List.of();
        }
        String encoded = URLEncoder.encode(safe, StandardCharsets.UTF_8);
        URI uri = URI.create(SEARCH_URL + "?q=" + encoded + "&limit=" + LIMIT);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Deezer respondio con estado HTTP " + response.statusCode());
        }
        return parseTracks(response.body());
    }

    /**
     * Convierte la respuesta JSON de Deezer en pistas reproducibles.
     *
     * @param json respuesta de Deezer.
     * @return pistas con preview.
     */
    private List<Track> parseTracks(String json) {
        List<Track> tracks = new ArrayList<>();
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray data = root.getAsJsonArray("data");
        if (data == null) {
            return tracks;
        }

        for (JsonElement element : data) {
            JsonObject item = element.getAsJsonObject();
            String preview = text(item, "preview", "");
            if (preview.isBlank()) {
                continue;
            }
            JsonObject artistJson = item.getAsJsonObject("artist");
            JsonObject albumJson = item.getAsJsonObject("album");
            String trackId = text(item, "id", "");
            String title = text(item, "title_short", text(item, "title", "Sin titulo"));
            String artistId = artistJson == null ? "" : text(artistJson, "id", "");
            String artistName = artistJson == null ? "Deezer" : text(artistJson, "name", "Deezer");
            String albumId = albumJson == null ? "" : text(albumJson, "id", "");
            String albumName = albumJson == null ? "Deezer" : text(albumJson, "title", "Deezer");
            String artwork = albumJson == null ? "" : text(albumJson, "cover_xl",
                    text(albumJson, "cover_big", text(albumJson, "cover_medium", "")));
            long duration = secondsToMillis(text(item, "duration", "30"));

            Artist artist = new Artist(artistId, artistName);
            Album album = new Album(albumId, albumName, artwork);
            tracks.add(new Track(trackId, title, artist, album, preview, duration));
        }
        return tracks;
    }

    /**
     * Extrae texto tolerando campos faltantes.
     *
     * @param object objeto JSON.
     * @param key llave.
     * @param fallback valor por defecto.
     * @return texto.
     */
    private String text(JsonObject object, String key, String fallback) {
        if (object == null || !object.has(key) || object.get(key).isJsonNull()) {
            return fallback;
        }
        return object.get(key).getAsString();
    }

    /**
     * Convierte segundos a milisegundos.
     *
     * @param value segundos como texto.
     * @return milisegundos.
     */
    private long secondsToMillis(String value) {
        try {
            return Long.parseLong(value) * 1000L;
        } catch (NumberFormatException exception) {
            return 30_000L;
        }
    }
}
