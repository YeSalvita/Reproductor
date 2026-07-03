package com.salvitamusic.model;

/**
 * Representa al artista, autor o creador de una pista.
 */
public class Artist {

    /** Identificador del artista. */
    private final String id;

    /** Nombre visible del artista. */
    private final String name;

    /**
     * Crea un artista inmutable.
     *
     * @param id identificador del artista.
     * @param name nombre visible.
     */
    public Artist(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @return identificador del artista. */
    public String getId() {
        return id;
    }

    /** @return nombre del artista. */
    public String getName() {
        return name;
    }
}
