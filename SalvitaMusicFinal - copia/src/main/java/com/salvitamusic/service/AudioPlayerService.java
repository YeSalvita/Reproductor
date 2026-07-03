package com.salvitamusic.service;

import com.salvitamusic.model.PlaybackState;
import com.salvitamusic.model.Track;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.util.Duration;

/**
 * Contrato de reproduccion de audio.
 */
public interface AudioPlayerService {

    /** @param track pista que se reproduce desde cero. */
    void play(Track track);

    /** Pausa el audio actual. */
    void pause();

    /** Reanuda el audio actual. */
    void resume();

    /** Detiene el audio actual. */
    void stop();

    /** @param volume volumen entre 0 y 1. */
    void setVolume(double volume);

    /** @param position posicion destino. */
    void seek(Duration position);

    /** @return tiempo actual observable. */
    ObjectProperty<Duration> currentTimeProperty();

    /** @return duracion total observable. */
    ObjectProperty<Duration> totalDurationProperty();

    /** @return estado observable. */
    ObjectProperty<PlaybackState> stateProperty();

    /** @return volumen observable. */
    DoubleProperty volumeProperty();
}
