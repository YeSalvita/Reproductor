package com.salvitamusic.service;

import com.salvitamusic.api.MusicApiClient;
import com.salvitamusic.model.Track;
import java.io.IOException;
import java.util.List;

/**
 * Servicio de negocio para busqueda y filtrado de musica.
 */
public class CatalogService {

    /** Cliente externo de musica. */
    private final MusicApiClient apiClient;

    /**
     * Crea el servicio.
     *
     * @param apiClient cliente REST inyectado.
     */
    public CatalogService(MusicApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Busca canciones completas.
     *
     * @param query texto buscado.
     * @return lista de pistas.
     * @throws IOException si falla la red.
     * @throws InterruptedException si se cancela.
     */
    public List<Track> search(String query) throws IOException, InterruptedException {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return apiClient.search(query);
    }
}
