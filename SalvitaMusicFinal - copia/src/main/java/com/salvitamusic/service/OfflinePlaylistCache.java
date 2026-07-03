package com.salvitamusic.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.salvitamusic.model.Album;
import com.salvitamusic.model.Artist;
import com.salvitamusic.model.Playlist;
import com.salvitamusic.model.Track;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda previews y portadas de playlists para reproducirlas sin conexion.
 */
public class OfflinePlaylistCache {

    /** Carpeta base del cache local. */
    private final Path cacheRoot = Paths.get(System.getProperty("user.home"), ".salvita-music", "offline");

    /** Archivo de indice de playlists. */
    private final Path indexFile = cacheRoot.resolve("playlists.json");

    /** Cliente HTTP para descargar previews y portadas. */
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    /** JSON serializer. */
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Guarda audio y portada de una pista.
     *
     * @param track pista online.
     * @return pista apuntando a archivos locales cuando se pudieron guardar.
     * @throws IOException si falla escritura o descarga.
     * @throws InterruptedException si se cancela la descarga.
     */
    public Track cacheTrack(Track track) throws IOException, InterruptedException {
        Files.createDirectories(cacheRoot.resolve("audio"));
        Files.createDirectories(cacheRoot.resolve("artwork"));

        String safeName = safe(track.getId());
        String audioUrl = cacheFile(track.getAudioUrl(), cacheRoot.resolve("audio").resolve(safeName + ".mp3"));
        String artworkUrl = cacheFile(track.getAlbum().getArtworkUrl(),
                cacheRoot.resolve("artwork").resolve(safeName + ".jpg"));

        Album album = new Album(track.getAlbum().getId(), track.getAlbum().getName(), artworkUrl);
        return new Track(track.getId(), track.getTitle(), track.getArtist(), album, audioUrl, track.getDurationMillis());
    }

    /**
     * Guarda el indice offline de playlists.
     *
     * @param playlists playlists listas.
     * @throws IOException si falla la escritura.
     */
    public void savePlaylists(List<Playlist> playlists) throws IOException {
        Files.createDirectories(cacheRoot);
        List<PlaylistDto> data = new ArrayList<>();
        for (Playlist playlist : playlists) {
            PlaylistDto dto = new PlaylistDto();
            dto.name = playlist.getName();
            dto.tracks = new ArrayList<>();
            for (Track track : playlist.getTracks()) {
                dto.tracks.add(TrackDto.from(track));
            }
            data.add(dto);
        }
        Files.writeString(indexFile, gson.toJson(data));
    }

    /**
     * Carga playlists previamente guardadas.
     *
     * @return playlists offline, o lista vacia si no existe cache.
     * @throws IOException si falla lectura.
     */
    public List<Playlist> loadPlaylists() throws IOException {
        if (!Files.exists(indexFile)) {
            return List.of();
        }
        PlaylistDto[] data = gson.fromJson(Files.readString(indexFile), PlaylistDto[].class);
        if (data == null) {
            return List.of();
        }
        List<Playlist> playlists = new ArrayList<>();
        for (PlaylistDto dto : data) {
            Playlist playlist = new Playlist(dto.name);
            if (dto.tracks != null) {
                for (TrackDto track : dto.tracks) {
                    playlist.addTrack(track.toTrack());
                }
            }
            playlists.add(playlist);
        }
        return playlists;
    }

    /**
     * Descarga un archivo remoto si aun no esta guardado.
     *
     * @param url URL remota o local.
     * @param target destino local.
     * @return URI local si existe, si no la URL original.
     * @throws IOException si falla descarga.
     * @throws InterruptedException si se cancela.
     */
    private String cacheFile(String url, Path target) throws IOException, InterruptedException {
        if (url == null || url.isBlank() || !url.startsWith("http")) {
            return url;
        }
        if (!Files.exists(target)) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return url;
            }
            Files.write(target, response.body());
        }
        return target.toUri().toString();
    }

    /**
     * Convierte ids de Deezer en nombres de archivo seguros.
     *
     * @param value texto original.
     * @return texto seguro.
     */
    private String safe(String value) {
        return value == null ? "track" : value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    /** DTO de playlist para JSON. */
    private static class PlaylistDto {
        private String name;
        private List<TrackDto> tracks;
    }

    /** DTO de pista para JSON. */
    private static class TrackDto {
        private String id;
        private String title;
        private String artistId;
        private String artistName;
        private String albumId;
        private String albumName;
        private String artworkUrl;
        private String audioUrl;
        private long durationMillis;

        private static TrackDto from(Track track) {
            TrackDto dto = new TrackDto();
            dto.id = track.getId();
            dto.title = track.getTitle();
            dto.artistId = track.getArtist().getId();
            dto.artistName = track.getArtist().getName();
            dto.albumId = track.getAlbum().getId();
            dto.albumName = track.getAlbum().getName();
            dto.artworkUrl = track.getAlbum().getArtworkUrl();
            dto.audioUrl = track.getAudioUrl();
            dto.durationMillis = track.getDurationMillis();
            return dto;
        }

        private Track toTrack() {
            Artist artist = new Artist(artistId, artistName);
            Album album = new Album(albumId, albumName, artworkUrl);
            return new Track(id, title, artist, album, audioUrl, durationMillis);
        }
    }
}
