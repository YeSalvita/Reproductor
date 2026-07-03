package com.salvitamusic.controller;

import com.salvitamusic.model.PlaybackState;
import com.salvitamusic.model.Playlist;
import com.salvitamusic.model.Track;
import com.salvitamusic.repository.HistoryRepository;
import com.salvitamusic.repository.PlaylistRepository;
import com.salvitamusic.service.AudioPlayerService;
import com.salvitamusic.service.CatalogService;
import com.salvitamusic.service.OfflinePlaylistCache;
import com.salvitamusic.util.TimeFormatter;
import com.salvitamusic.view.MainView;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseButton;
import javafx.util.Duration;





/**
 * Controlador MVC que conecta vista, servicios y repositorios.
 */






public class PlayerController {

    /** Vista principal. */
    private final MainView view;

    /** Servicio de catalogo. */
    private final CatalogService catalogService;

    /** Servicio de reproduccion. */
    private final AudioPlayerService playerService;

    /** Repositorio de playlist. */
    private final PlaylistRepository playlistRepository;

    /** Repositorio de historial. */
    private final HistoryRepository historyRepository;

    /** Cache local para playlists offline. */
    private final OfflinePlaylistCache offlineCache = new OfflinePlaylistCache();

    /** Playlist activa. */
    private Playlist activePlaylist;

    /** Pista actual. */
    private Track currentTrack;

    /** Evita mover el audio cuando el slider se actualiza automaticamente. */
    private boolean updatingProgress;

    /** Indica si detener fue accion manual. */
    private boolean manualStop;
    

    /**
     * Crea el controlador con dependencias.
     *
     * @param view vista.
     * @param catalogService servicio de catalogo.
     * @param playerService servicio de audio.
     * @param playlistRepository repositorio playlist.
     * @param historyRepository repositorio historial.
     */
    
    public PlayerController(MainView view, CatalogService catalogService, AudioPlayerService playerService,
                            PlaylistRepository playlistRepository, HistoryRepository historyRepository) {
        this.view = view;
        this.catalogService = catalogService;
        this.playerService = playerService;
        this.playlistRepository = playlistRepository;
        this.historyRepository = historyRepository;
        this.activePlaylist = playlistRepository.findCurrent();
    }

    /** Inicializa eventos y enlaces. */
    public void initialize() {
        bindPlayer();
        registerEvents();
        List<Playlist> playlists = createLocalPlaylists();
        view.getPlaylistGroups().setAll(playlists);
        selectPlaylist(playlists.get(0));
        loadLocalPlaylistTracks(playlists);
    }

    /** Enlaza el reproductor con la interfaz. */
    private void bindPlayer() {
        view.getVolumeSlider().valueProperty().addListener((observable, oldValue, newValue) ->
                playerService.setVolume(newValue.doubleValue()));

        playerService.currentTimeProperty().addListener((observable, oldValue, newValue) -> {
            updatingProgress = true;
            view.getElapsedLabel().setText(TimeFormatter.format(newValue));
            Duration total = playerService.totalDurationProperty().get();
            if (total != null && !total.isUnknown() && total.toMillis() > 0) {
                view.getProgressSlider().setValue(newValue.toMillis() / total.toMillis());
            }
            updatingProgress = false;
        });

        playerService.totalDurationProperty().addListener((observable, oldValue, newValue) ->
                view.getTotalLabel().setText(TimeFormatter.format(newValue)));

        playerService.stateProperty().addListener((observable, oldValue, newValue) -> {
            view.getStatusLabel().setText(statusText(newValue));
            view.getPlayPauseButton().setText(newValue == PlaybackState.PLAYING ? "Pausa" : "Play");
            if (newValue == PlaybackState.STOPPED && !manualStop && isAtEnd()) {
                playOffset(1);
            }
        });
    }

    /** Registra eventos de UI. */
    private void registerEvents() {
        view.getSearchButton().setOnAction(event -> search());
        view.getSearchField().setOnAction(event -> search());
        view.getResultsList().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTrack, newTrack) -> selectTrack(newTrack));
        view.getPlaylistList().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTrack, newTrack) -> selectTrack(newTrack));
        view.getResultsList().setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                Track track = view.getResultsList().getSelectionModel().getSelectedItem();
                if (track != null) {
                    view.getPlaylistList().getSelectionModel().clearSelection();
                    playTrack(track);
                }
            }
        });
        view.getPlaylistList().setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                Track track = view.getPlaylistList().getSelectionModel().getSelectedItem();
                if (track != null) {
                    view.getResultsList().getSelectionModel().clearSelection();
                    playTrack(track);
                }
            }
        });
        view.getPlaylistGroupList().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldPlaylist, newPlaylist) -> selectPlaylist(newPlaylist));
        view.getPlayPauseButton().setOnAction(event -> togglePlayPause());
        view.getStopButton().setOnAction(event -> stop());
        view.getNextButton().setOnAction(event -> playOffset(1));
        view.getPreviousButton().setOnAction(event -> playOffset(-1));
        view.getAddButton().setOnAction(event -> addToPlaylist());
        view.getProgressSlider().setOnMouseReleased(event -> seek());
    }

    /**
     * Selecciona una playlist local.
     *
     * @param playlist playlist elegida.
     */
    private void selectPlaylist(Playlist playlist) {
        if (playlist == null) {
            return;
        }
        activePlaylist = playlist;
        playlistRepository.save(activePlaylist);
        view.getPlaylist().setAll(activePlaylist.getTracks());
        view.getPlaylistGroupList().getSelectionModel().select(activePlaylist);
    }

    /** Busca musica en segundo plano. */
    private void search() {
        String query = view.getSearchField().getText();
        if (query == null || query.isBlank()) {
            view.getStatusLabel().setText("Escribe una busqueda");
            return;
        }
        view.getLoading().setVisible(true);
        view.getSearchButton().setDisable(true);
            view.getStatusLabel().setText("Buscando en Deezer...");

        Task<List<Track>> task = new Task<>() {
            @Override
            protected List<Track> call() throws Exception {
                return catalogService.search(query);
            }
        };

        task.setOnSucceeded(event -> {
            view.getResults().setAll(task.getValue());
            view.getLoading().setVisible(false);
            view.getSearchButton().setDisable(false);
            view.getStatusLabel().setText(task.getValue().isEmpty() ? "Sin resultados en Deezer" : "Resultados cargados");
        });
        task.setOnFailed(event -> {
            view.getLoading().setVisible(false);
            view.getSearchButton().setDisable(false);
            showError(task.getException());
        });

        Thread thread = new Thread(task, "salvita-search");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Selecciona una pista.
     *
     * @param track pista seleccionada.
     */
    private void selectTrack(Track track) {
        if (track == null) {
            return;
        }
        currentTrack = track;
        view.showTrack(track);
        view.getStatusLabel().setText("Seleccionado desde Deezer");
    }

    /**
     * Reproduce una pista inmediatamente.
     *
     * @param track pista a reproducir.
     */
    private void playTrack(Track track) {
        if (track == null) {
            return;
        }
        currentTrack = track;
        view.showTrack(currentTrack);
        manualStop = false;
        playerService.play(currentTrack);
        historyRepository.register(currentTrack);
    }

    /** Alterna entre reproducir y pausar. */
    private void togglePlayPause() {
        PlaybackState state = playerService.stateProperty().get();
        if (state == PlaybackState.PLAYING) {
            playerService.pause();
            return;
        }
        if (state == PlaybackState.PAUSED) {
            playerService.resume();
            return;
        }
        playCurrent();
    }

    /** Reproduce la pista actual. */
    private void playCurrent() {
        Track selected = selectedTrack();
        if (selected != null) {
            currentTrack = selected;
            view.showTrack(currentTrack);
        }
        if (currentTrack == null) {
            view.getStatusLabel().setText("Selecciona una pista");
            return;
        }
        playTrack(currentTrack);
    }

    /** Detiene la pista. */
    private void stop() {
        manualStop = true;
        playerService.stop();
        view.getProgressSlider().setValue(0);
    }

    /**
     * Reproduce pista anterior o siguiente.
     *
     * @param offset desplazamiento.
     */
    private void playOffset(int offset) {
        List<Track> source = view.getPlaylist().isEmpty() ? view.getResults() : view.getPlaylist();
        if (source.isEmpty()) {
            return;
        }
        int currentIndex = currentTrack == null ? 0 : source.indexOf(currentTrack);
        if (currentIndex < 0) {
            currentIndex = 0;
        }
        int nextIndex = Math.floorMod(currentIndex + offset, source.size());
        currentTrack = source.get(nextIndex);
        view.showTrack(currentTrack);
        manualStop = false;
        playerService.play(currentTrack);
        historyRepository.register(currentTrack);
    }

    /** Agrega la pista actual a playlist. */
    private void addToPlaylist() {
        if (currentTrack == null) {
            return;
        }
        activePlaylist.addTrack(currentTrack);
        playlistRepository.save(activePlaylist);
        view.getPlaylist().setAll(activePlaylist.getTracks());
    }

    /** Mueve el audio a la posicion del slider. */
    private void seek() {
        if (updatingProgress) {
            return;
        }
        Duration total = playerService.totalDurationProperty().get();
        if (total != null && !total.isUnknown() && total.toMillis() > 0) {
            playerService.seek(total.multiply(view.getProgressSlider().getValue()));
        }
    }

    /** @return pista seleccionada por prioridad visual. */
    private Track selectedTrack() {
        if (view.getResultsList().getSelectionModel().getSelectedItem() != null) {
            return view.getResultsList().getSelectionModel().getSelectedItem();
        }
        return view.getPlaylistList().getSelectionModel().getSelectedItem();
    }

    /**
     * Crea las playlists locales pedidas por genero.
     *
     * @return playlists vacias listas para hidratarse con Deezer.
     */
    private List<Playlist> createLocalPlaylists() {
        return List.of(
                new Playlist("Corridos tumbados"),
                new Playlist("Reggaeton"),
                new Playlist("Pop"),
                new Playlist("Hip hop"),
                new Playlist("Cumbias")
        );
    }

    /**
     * Carga canciones concretas desde Deezer para las playlists locales.
     *
     * @param playlists playlists a llenar.
     */
    private void loadLocalPlaylistTracks(List<Playlist> playlists) {
        view.getStatusLabel().setText("Cargando playlists locales...");
        Task<List<Playlist>> task = new Task<>() {
            @Override
            protected List<Playlist> call() throws Exception {
                try {
                    List<Playlist> onlinePlaylists = hydrateOnlinePlaylists(playlists);
                    offlineCache.savePlaylists(onlinePlaylists);
                    return onlinePlaylists;
                } catch (IOException exception) {
                    List<Playlist> cached = offlineCache.loadPlaylists();
                    if (!cached.isEmpty()) {
                        return cached;
                    }
                    throw exception;
                }
            }
        };

        task.setOnSucceeded(event -> {
            view.getPlaylistGroups().setAll(task.getValue());
            selectPlaylist(task.getValue().get(0));
            view.getStatusLabel().setText("Playlists locales listas con Deezer");
        });
        task.setOnFailed(event -> showError(task.getException()));

        Thread thread = new Thread(task, "salvita-local-playlists");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Busca y cachea las canciones de cada playlist.
     *
     * @param playlists playlists base.
     * @return playlists con pistas locales cacheadas.
     * @throws Exception si falla busqueda o cache.
     */
    private List<Playlist> hydrateOnlinePlaylists(List<Playlist> playlists) throws Exception {
        Map<String, List<String>> seeds = playlistSeeds();
        for (Playlist playlist : playlists) {
            for (String query : seeds.getOrDefault(playlist.getName(), List.of())) {
                List<Track> found = catalogService.search(query);
                if (!found.isEmpty()) {
                    playlist.addTrack(offlineCache.cacheTrack(found.get(0)));
                }
            }
        }
        return playlists;
    }

    /**
     * Canciones locales por genero; Deezer se usa solo para resolver preview y portada.
     *
     * @return semillas de busqueda por playlist.
     */
    private Map<String, List<String>> playlistSeeds() {
        Map<String, List<String>> seeds = new LinkedHashMap<>();
        seeds.put("Corridos tumbados", List.of(
                "Ella Baila Sola Eslabon Armado Peso Pluma",
                "PRC Peso Pluma Natanael Cano",
                "AMG Natanael Cano Peso Pluma Gabito Ballesteros",
                "Lady Gaga Peso Pluma Gabito Ballesteros",
                "El Azul Junior H Peso Pluma"
        ));
        seeds.put("Reggaeton", List.of(
                "Diles Bad Bunny Ozuna Farruko",
                "Titi Me Pregunto Bad Bunny",
                "Despacito Luis Fonsi Daddy Yankee",
                "Bichota Karol G",
                "Gasolina Daddy Yankee"
        ));
        seeds.put("Pop", List.of(
                "As It Was Harry Styles",
                "Flowers Miley Cyrus",
                "Blinding Lights The Weeknd",
                "Levitating Dua Lipa",
                "Anti Hero Taylor Swift"
        ));
        seeds.put("Hip hop", List.of(
                "SICKO MODE Travis Scott",
                "HUMBLE Kendrick Lamar",
                "God's Plan Drake",
                "Lose Yourself Eminem",
                "Stronger Kanye West"
        ));
        seeds.put("Cumbias", List.of(
                "17 Anos Los Angeles Azules",
                "Nunca Es Suficiente Los Angeles Azules Natalia Lafourcade",
                "Como Te Voy A Olvidar Los Angeles Azules",
                "Carinito Los Hijos Del Sol",
                "Cumbia Sampuesana Aniceto Molina"
        ));
        return seeds;
    }

    /** @return true si la pista llego al final. */
    private boolean isAtEnd() {
        Duration current = playerService.currentTimeProperty().get();
        Duration total = playerService.totalDurationProperty().get();
        return current != null && total != null && !total.isUnknown()
                && total.toMillis() > 0 && current.toMillis() >= total.toMillis() - 1000;
    }

    /**
     * Texto para estado de reproduccion.
     *
     * @param state estado actual.
     * @return texto de UI.
     */
    private String statusText(PlaybackState state) {
        return switch (state) {
            case BUFFERING -> "Cargando...";
            case PLAYING -> "Reproduciendo";
            case PAUSED -> "Pausado";
            case STOPPED -> "Detenido";
            case ERROR -> "Error de audio";
        };
    }

    /**
     * Muestra error amigable.
     *
     * @param error excepcion ocurrida.
     */
    private void showError(Throwable error) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Salvita Music");
        alert.setHeaderText("No se pudo completar la operacion");
        alert.setContentText(error == null ? "Error desconocido" : error.getMessage());
        alert.showAndWait();
    }
}
