package com.salvitamusic.repository;

import com.salvitamusic.model.Playlist;

/**
 * Repositorio simple en memoria para evitar configuracion de base de datos obligatoria.
 */
public class InMemoryPlaylistRepository implements PlaylistRepository {

    /** Playlist guardada durante la sesion. */
    private Playlist playlist = new Playlist("Mi playlist");

    /**
     * Guarda la playlist en memoria.
     *
     * @param playlist playlist a guardar.
     */
    @Override
    public void save(Playlist playlist) {
        this.playlist = playlist;
    }

    /** @return playlist actual. */
    @Override
    public Playlist findCurrent() {
        return playlist;
    }
}
