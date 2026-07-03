package com.salvitamusic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lista de reproduccion editable de la sesion actual.
 */
public class Playlist {

    /** Nombre de la lista. */
    private final String name;

    /** Canciones incluidas en la lista. */
    private final List<Track> tracks;

    /**
     * Crea una playlist vacia.
     *
     * @param name nombre visible.
     */
    public Playlist(String name) {
        this.name = name;
        this.tracks = new ArrayList<>();
    }

    /** @return nombre visible. */
    public String getName() {
        return name;
    }

    /** @return canciones como vista inmutable. */
    public List<Track> getTracks() {
        return Collections.unmodifiableList(tracks);
    }

    /**
     * Agrega una pista evitando duplicados.
     *
     * @param track pista a agregar.
     */
    public void addTrack(Track track) {
        if (track != null && !tracks.contains(track)) {
            tracks.add(track);
        }
    }

    /** @return nombre visible en listas. */
    @Override
    public String toString() {
        return name;
    }
}
