package com.salvitamusic.view;

import com.salvitamusic.model.Playlist;
import com.salvitamusic.model.Track;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Vista principal. Solo crea controles y expone getters al controlador.
 */
public class MainView {

    /** Nodo raiz redimensionable. */
    private final BorderPane root = new BorderPane();

    /** Campo de busqueda. */
    private final TextField searchField = new TextField();

    /** Boton buscar. */
    private final Button searchButton = new Button("Buscar");

    /** Lista de resultados. */
    private final ListView<Track> resultsList = new ListView<>();

    /** Lista de reproduccion. */
    private final ListView<Track> playlistList = new ListView<>();

    /** Listado de playlists locales. */
    private final ListView<Playlist> playlistGroupList = new ListView<>();

    /** Portada grande. */
    private final ImageView artworkView = new ImageView();

    /** Titulo de pista actual. */
    private final Label titleLabel = new Label("Selecciona una cancion");

    /** Datos de artista y album. */
    private final Label metadataLabel = new Label("Busca por cancion, artista o album");

    /** Estado de la app. */
    private final Label statusLabel = new Label("Listo");

    /** Tiempo transcurrido. */
    private final Label elapsedLabel = new Label("0:00");

    /** Tiempo total. */
    private final Label totalLabel = new Label("0:00");

    /** Boton anterior. */
    private final Button previousButton = new Button("Anterior");

    /** Boton unico play/pausa. */
    private final Button playPauseButton = new Button("Play");

    /** Boton detener. */
    private final Button stopButton = new Button("Detener");

    /** Boton siguiente. */
    private final Button nextButton = new Button("Siguiente");

    /** Boton para agregar a playlist. */
    private final Button addButton = new Button("Agregar");

    /** Slider de progreso. */
    private final Slider progressSlider = new Slider(0, 1, 0);

    /** Slider de volumen. */
    private final Slider volumeSlider = new Slider(0, 1, 0.75);

    /** Indicador de busqueda. */
    private final ProgressIndicator loading = new ProgressIndicator();

    /** Resultados observables. */
    private final ObservableList<Track> results = FXCollections.observableArrayList();

    /** Playlist observable. */
    private final ObservableList<Track> playlist = FXCollections.observableArrayList();

    /** Playlists locales observables. */
    private final ObservableList<Playlist> playlistGroups = FXCollections.observableArrayList();

    /**
     * Construye la vista.
     */
    public MainView() {
        configureControls();
        buildLayout();
    }

    /** Configura estilos y datos iniciales. */
    private void configureControls() {
        searchField.setPromptText("Buscar canciones, artistas o albumes");
        searchField.getStyleClass().add("search-field");
        searchButton.getStyleClass().add("primary-button");
        addButton.getStyleClass().add("primary-button");
        previousButton.getStyleClass().add("control-button");
        stopButton.getStyleClass().add("control-button");
        nextButton.getStyleClass().add("control-button");
        playPauseButton.getStyleClass().add("play-button");
        titleLabel.getStyleClass().add("now-playing-title");
        metadataLabel.getStyleClass().add("muted");
        titleLabel.setWrapText(true);
        metadataLabel.setWrapText(true);
        statusLabel.getStyleClass().add("muted");
        statusLabel.getStyleClass().add("status-pill");
        elapsedLabel.getStyleClass().add("muted");
        totalLabel.getStyleClass().add("muted");

        loading.setVisible(false);
        loading.setMaxSize(28, 28);
        volumeSlider.setPrefWidth(130);
        artworkView.setFitWidth(250);
        artworkView.setFitHeight(250);
        artworkView.setPreserveRatio(true);

        resultsList.setItems(results);
        playlistList.setItems(playlist);
        playlistGroupList.setItems(playlistGroups);
        resultsList.setCellFactory(list -> new TrackCell());
        playlistList.setCellFactory(list -> new TrackCell());
    }

    /** Ensambla la pantalla. */
    private void buildLayout() {
        root.setLeft(sidebar());
        root.setCenter(content());
        root.setBottom(playerBar());
    }

    /** @return barra lateral. */
    private Parent sidebar() {
        Label brand = new Label("Salvita Music");
        brand.getStyleClass().add("brand");
        Label profile = new Label("S");
        profile.getStyleClass().add("profile-badge");
        HBox header = new HBox(12, profile, brand);
        header.setAlignment(Pos.CENTER_LEFT);

        Label playlistsTitle = new Label("Playlists");
        playlistsTitle.getStyleClass().add("title");
        Label playlistTitle = new Label("Canciones");
        playlistTitle.getStyleClass().add("title");
        playlistGroupList.setPrefHeight(190);
        VBox.setVgrow(playlistList, Priority.ALWAYS);

        VBox sidebar = new VBox(16, header, playlistsTitle, playlistGroupList, playlistTitle, playlistList);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(310);
        return sidebar;
    }

    /** @return contenido principal. */
    private Parent content() {
        HBox search = new HBox(10, searchField, searchButton, loading);
        search.getStyleClass().add("search-bar");
        search.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox resultsBox = new VBox(10, label("Resultados"), resultsList);
        resultsBox.getStyleClass().add("surface");
        VBox.setVgrow(resultsList, Priority.ALWAYS);
        HBox.setHgrow(resultsBox, Priority.ALWAYS);

        VBox detail = detail();
        HBox body = new HBox(20, resultsBox, detail);
        HBox.setHgrow(resultsBox, Priority.ALWAYS);

        VBox content = new VBox(15, search, body);
        content.getStyleClass().add("content");
        VBox.setVgrow(body, Priority.ALWAYS);
        return content;
    }

    /** @return panel de detalle. */
    private VBox detail() {
        StackPane artBox = new StackPane(artworkView);
        artBox.getStyleClass().add("artwork-frame");
        artBox.setPadding(new Insets(10));
        artBox.setMinSize(270, 270);

        VBox detail = new VBox(13, artBox, titleLabel, metadataLabel, addButton, statusLabel);
        detail.getStyleClass().add("detail-panel");
        detail.setPrefWidth(340);
        detail.setAlignment(Pos.TOP_CENTER);
        return detail;
    }

    /** @return barra inferior de reproduccion. */
    private Parent playerBar() {
        HBox controls = new HBox(10, previousButton, playPauseButton, stopButton, nextButton);
        controls.setAlignment(Pos.CENTER);

        HBox timeline = new HBox(8, elapsedLabel, progressSlider, totalLabel);
        timeline.setAlignment(Pos.CENTER);
        HBox.setHgrow(progressSlider, Priority.ALWAYS);
        HBox.setHgrow(timeline, Priority.ALWAYS);

        Label volumeText = new Label("Vol");
        volumeText.getStyleClass().add("muted");
        HBox volume = new HBox(8, volumeText, volumeSlider);
        volume.setAlignment(Pos.CENTER);

        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox bar = new HBox(16, left, controls, timeline, volume, right);
        bar.getStyleClass().add("player-bar");
        bar.setAlignment(Pos.CENTER);
        return bar;
    }

    /**
     * Crea una etiqueta de titulo.
     *
     * @param text texto.
     * @return etiqueta.
     */
    private Label label(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    /**
     * Muestra detalles de una pista.
     *
     * @param track pista seleccionada.
     */
    public void showTrack(Track track) {
        if (track == null) {
            return;
        }
        titleLabel.setText(track.getTitle());
        metadataLabel.setText(track.getArtist().getName() + " - " + track.getAlbum().getName()
                + " - Deezer");
        if (track.getAlbum().getArtworkUrl() != null && !track.getAlbum().getArtworkUrl().isBlank()) {
            artworkView.setImage(new Image(track.getAlbum().getArtworkUrl(), true));
        }
    }

    /** @return raiz de la pantalla. */
    public Parent getRoot() {
        return root;
    }

    /** @return campo de busqueda. */
    public TextField getSearchField() {
        return searchField;
    }

    /** @return boton buscar. */
    public Button getSearchButton() {
        return searchButton;
    }

    /** @return lista de resultados. */
    public ListView<Track> getResultsList() {
        return resultsList;
    }

    /** @return lista de playlist. */
    public ListView<Track> getPlaylistList() {
        return playlistList;
    }

    /** @return boton anterior. */
    public Button getPreviousButton() {
        return previousButton;
    }

    /** @return boton play/pausa. */
    public Button getPlayPauseButton() {
        return playPauseButton;
    }

    /** @return boton detener. */
    public Button getStopButton() {
        return stopButton;
    }

    /** @return boton siguiente. */
    public Button getNextButton() {
        return nextButton;
    }

    /** @return boton agregar. */
    public Button getAddButton() {
        return addButton;
    }

    /** @return slider de progreso. */
    public Slider getProgressSlider() {
        return progressSlider;
    }

    /** @return slider de volumen. */
    public Slider getVolumeSlider() {
        return volumeSlider;
    }

    /** @return indicador de carga. */
    public ProgressIndicator getLoading() {
        return loading;
    }

    /** @return etiqueta estado. */
    public Label getStatusLabel() {
        return statusLabel;
    }

    /** @return etiqueta tiempo transcurrido. */
    public Label getElapsedLabel() {
        return elapsedLabel;
    }

    /** @return etiqueta tiempo total. */
    public Label getTotalLabel() {
        return totalLabel;
    }

    /** @return resultados observables. */
    public ObservableList<Track> getResults() {
        return results;
    }

    /** @return playlist observable. */
    public ObservableList<Track> getPlaylist() {
        return playlist;
    }

    /** @return lista visual de playlists locales. */
    public ListView<Playlist> getPlaylistGroupList() {
        return playlistGroupList;
    }

    /** @return playlists locales observables. */
    public ObservableList<Playlist> getPlaylistGroups() {
        return playlistGroups;
    }
}
