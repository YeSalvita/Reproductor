package com.salvitamusic.service;

import com.salvitamusic.model.PlaybackState;
import com.salvitamusic.model.Track;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/**
 * Reproductor concreto basado en JavaFX MediaPlayer.
 */
public class JavaFxAudioPlayerService implements AudioPlayerService {

    /** Reproductor activo. */
    private MediaPlayer mediaPlayer;

    /** Tiempo actual del audio. */
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);

    /** Duracion total del audio. */
    private final ObjectProperty<Duration> totalDuration = new SimpleObjectProperty<>(Duration.UNKNOWN);

    /** Estado del reproductor. */
    private final ObjectProperty<PlaybackState> state = new SimpleObjectProperty<>(PlaybackState.STOPPED);

    /** Volumen actual. */
    private final DoubleProperty volume = new SimpleDoubleProperty(0.75);

    /**
     * Carga y reproduce una pista.
     *
     * @param track pista a reproducir.
     */
    @Override
    public void play(Track track) {
        disposePlayer();
        state.set(PlaybackState.BUFFERING);

        Media media = new Media(track.getAudioUrl());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setVolume(volume.get());
        mediaPlayer.currentTimeProperty().addListener((observable, oldValue, newValue) -> currentTime.set(newValue));
        mediaPlayer.setOnReady(() -> {
            totalDuration.set(mediaPlayer.getTotalDuration());
            mediaPlayer.play();
            state.set(PlaybackState.PLAYING);
        });
        mediaPlayer.setOnEndOfMedia(() -> state.set(PlaybackState.STOPPED));
        mediaPlayer.setOnError(() -> state.set(PlaybackState.ERROR));
        mediaPlayer.statusProperty().addListener((observable, oldStatus, newStatus) -> {
            if (newStatus == MediaPlayer.Status.PLAYING) {
                state.set(PlaybackState.PLAYING);
            } else if (newStatus == MediaPlayer.Status.PAUSED) {
                state.set(PlaybackState.PAUSED);
            } else if (newStatus == MediaPlayer.Status.STOPPED) {
                state.set(PlaybackState.STOPPED);
            }
        });
    }

    /** Pausa el audio. */
    @Override
    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    /** Reanuda el audio. */
    @Override
    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    /** Detiene el audio. */
    @Override
    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
        currentTime.set(Duration.ZERO);
        state.set(PlaybackState.STOPPED);
    }

    /**
     * Ajusta volumen.
     *
     * @param volume volumen entre 0 y 1.
     */
    @Override
    public void setVolume(double volume) {
        double safeVolume = Math.max(0, Math.min(1, volume));
        this.volume.set(safeVolume);
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(safeVolume);
        }
    }

    /**
     * Mueve la reproduccion.
     *
     * @param position posicion destino.
     */
    @Override
    public void seek(Duration position) {
        if (mediaPlayer != null && position != null) {
            mediaPlayer.seek(position);
        }
    }

    /** Libera el reproductor anterior. */
    private void disposePlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
        currentTime.set(Duration.ZERO);
        totalDuration.set(Duration.UNKNOWN);
    }

    /** @return tiempo actual observable. */
    @Override
    public ObjectProperty<Duration> currentTimeProperty() {
        return currentTime;
    }

    /** @return duracion observable. */
    @Override
    public ObjectProperty<Duration> totalDurationProperty() {
        return totalDuration;
    }

    /** @return estado observable. */
    @Override
    public ObjectProperty<PlaybackState> stateProperty() {
        return state;
    }

    /** @return volumen observable. */
    @Override
    public DoubleProperty volumeProperty() {
        return volume;
    }
}
