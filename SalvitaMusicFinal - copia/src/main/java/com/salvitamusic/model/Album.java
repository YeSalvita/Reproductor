package com.salvitamusic.model;

/**
 * Representa un album, coleccion o fuente donde vive una cancion.
 */
public class Album {

    /** Identificador unico de la coleccion. */
    private final String id;

    /** Nombre visible del album o coleccion. */
    private final String name;

    /** URL de portada usada por la interfaz. */
    private final String artworkUrl;

    /**
     * Crea un album inmutable.
     *
     * @param id identificador del album.
     * @param name nombre del album.
     * @param artworkUrl URL de portada.
     */
    public Album(String id, String name, String artworkUrl) {
        this.id = id;
        this.name = name;
        this.artworkUrl = artworkUrl;
    }

    /** @return identificador del album. */
    public String getId() {
        return id;
    }

    /** @return nombre del album. */
    public String getName() {
        return name;
    }

    /** @return URL de portada. */
    public String getArtworkUrl() {
        return artworkUrl;
    }
}
