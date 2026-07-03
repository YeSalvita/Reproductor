package com.salvitamusic.repository;

import com.salvitamusic.model.Playlist;

/**
 * Contrato para guardar playlists.
 */
public interface PlaylistRepository {

    /**
     * Guarda la playlist actual.
     *
     * @param playlist playlist a guardar.
     */
    void save(Playlist playlist);

    /**
     * Devuelve la playlist activa.
     *
     * @return playlist guardada.
     */
    Playlist findCurrent();
}
