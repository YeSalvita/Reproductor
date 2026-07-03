package com.salvitamusic.model;

/**
 * Estados posibles del reproductor.
 */
public enum PlaybackState {
    /** No hay audio activo. */
    STOPPED,
    /** El audio se esta preparando. */
    BUFFERING,
    /** El audio esta sonando. */
    PLAYING,
    /** El audio esta pausado. */
    PAUSED,
    /** Ocurrio un error. */
    ERROR
}
