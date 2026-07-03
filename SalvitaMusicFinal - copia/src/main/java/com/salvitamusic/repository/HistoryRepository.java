package com.salvitamusic.repository;

import com.salvitamusic.model.Track;

/**
 * Contrato para registrar reproducciones.
 */
public interface HistoryRepository {

    /**
     * Registra una pista reproducida.
     *
     * @param track pista reproducida.
     */
    void register(Track track);
}
