package com.salvitamusic.view;

import com.salvitamusic.model.Track;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Celda visual para mostrar una pista con portada y datos principales.
 */
public class TrackCell extends ListCell<Track> {

    /** Tamano de portada dentro de listas. */
    private static final int ART_SIZE = 52;

    /**
     * Actualiza el contenido de la celda.
     *
     * @param track pista actual.
     * @param empty indica si la celda esta vacia.
     */
    @Override
    protected void updateItem(Track track, boolean empty) {
        super.updateItem(track, empty);
        if (empty || track == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        ImageView imageView = new ImageView();
        imageView.setFitWidth(ART_SIZE);
        imageView.setFitHeight(ART_SIZE);
        imageView.setPreserveRatio(true);
        if (track.getAlbum().getArtworkUrl() != null && !track.getAlbum().getArtworkUrl().isBlank()) {
            imageView.setImage(new Image(track.getAlbum().getArtworkUrl(), true));
        }

        Label title = new Label(track.getTitle());
        title.getStyleClass().add("track-title");
        title.setWrapText(true);
        Label subtitle = new Label(track.getArtist().getName() + " - " + track.getAlbum().getName());
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);

        VBox textBox = new VBox(4, title, subtitle);
        textBox.setAlignment(Pos.CENTER_LEFT);
        HBox row = new HBox(10, imageView, textBox);
        row.setAlignment(Pos.CENTER_LEFT);

        setText(null);
        setGraphic(row);
    }
}
