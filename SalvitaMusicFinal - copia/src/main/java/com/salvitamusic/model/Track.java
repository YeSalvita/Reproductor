package com.salvitamusic.model;

import java.util.Objects;


/**
 * Representa una cancion o archivo de audio reproducible.
 */

public class Track {

    /** Identificador unico de la pista. */
    private final String id;

    /** Titulo mostrado al usuario. */
    private final String title;

    /** Artista o creador de la pista. */
    private final Artist artist;

    /** Album o coleccion de la pista. */
    private final Album album;

    /** URL directa del preview oficial. */
    private final String audioUrl;

    /** Duracion estimada en milisegundos. */
    private final long durationMillis;

    /**
     * Crea una pista inmutable.
     *
     * @param id identificador unico.
     * @param title titulo visible.
     * @param artist artista.
     * @param album album.
     * @param audioUrl URL directa del preview.
     * @param durationMillis duracion estimada.
     */
    public Track(String id, String title, Artist artist, Album album, String audioUrl,
                 long durationMillis) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.audioUrl = audioUrl;
        this.durationMillis = durationMillis;
    }

    /** @return identificador unico. */
    public String getId() {
        return id;
    }

    /** @return titulo de la pista. */
    public String getTitle() {
        return title;
    }

    /** @return artista de la pista. */
    public Artist getArtist() {
        return artist;
    }

    /** @return album o coleccion. */
    public Album getAlbum() {
        return album;
    }

    /** @return URL directa del preview oficial. */
    public String getAudioUrl() {
        return audioUrl;
    }

    /** @return duracion estimada en milisegundos. */
    public long getDurationMillis() {
        return durationMillis;
    }

    /** @return texto compacto para listas. */
    @Override
    public String toString() {
        return title + " - " + artist.getName();
    }

    /**
     * Compara pistas por identificador.
     *
     * @param other objeto a comparar.
     * @return true si representan la misma pista.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Track track)) {
            return false;
        }
        return Objects.equals(id, track.id);
    }

    /** @return hash basado en identificador. */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
