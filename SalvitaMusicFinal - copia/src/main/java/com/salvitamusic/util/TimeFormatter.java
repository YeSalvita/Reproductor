package com.salvitamusic.util;

import javafx.util.Duration;

/**
 * Utilidad para formatear tiempos de reproduccion.
 */
public final class TimeFormatter {

    /** Evita instanciar una clase utilitaria. */
    private TimeFormatter() {
    }

    /**
     * Convierte una duracion a formato mm:ss.
     *
     * @param duration duracion JavaFX.
     * @return texto legible.
     */
    public static String format(Duration duration) {
        if (duration == null || duration.isUnknown() || duration.isIndefinite()) {
            return "0:00";
        }
        int seconds = Math.max(0, (int) duration.toSeconds());
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
