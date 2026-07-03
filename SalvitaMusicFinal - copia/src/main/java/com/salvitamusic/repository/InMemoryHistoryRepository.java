package com.salvitamusic.repository;

import com.salvitamusic.model.Track;
import java.util.ArrayList;
import java.util.List;

/**
 * Historial en memoria para la sesion actual.
 */
public class InMemoryHistoryRepository implements HistoryRepository {

    /** Pistas reproducidas durante la sesion. */
    private final List<Track> history = new ArrayList<>();

    /**
     * Registra una pista.
     *
     * @param track pista reproducida.
     */
    @Override
    public void register(Track track) {
        if (track != null) {
            history.add(track);
        }
    }
}
