package com.salvitamusic.api;

import com.salvitamusic.model.Track;
import java.io.IOException;
import java.util.List;

/**
 * Abstraccion del proveedor musical externo.
 */
public interface MusicApiClient {

    /**
     * Busca canciones o audios completos.
     *
     * @param query texto buscado.
     * @return pistas encontradas.
     * @throws IOException si falla la red.
     * @throws InterruptedException si se cancela la busqueda.
     */
    List<Track> search(String query) throws IOException, InterruptedException;
}
