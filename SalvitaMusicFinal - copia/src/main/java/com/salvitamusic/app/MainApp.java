package com.salvitamusic.app;

import com.salvitamusic.api.DeezerClient;
import com.salvitamusic.controller.PlayerController;
import com.salvitamusic.repository.InMemoryHistoryRepository;
import com.salvitamusic.repository.InMemoryPlaylistRepository;
import com.salvitamusic.service.AudioPlayerService;
import com.salvitamusic.service.CatalogService;
import com.salvitamusic.service.JavaFxAudioPlayerService;
import com.salvitamusic.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;




/**
 * Punto de entrada principal de Salvita Music.
 * Crea las dependencias de la aplicacion y muestra la ventana JavaFX.
 */



public class MainApp extends Application {

    /** Ancho inicial de la ventana. */
    private static final int WIDTH = 1180;

    /** Alto inicial de la ventana. */
    private static final int HEIGHT = 740;

    /**
     * Metodo principal usado por Java y NetBeans para iniciar la app.
     *
     * @param args argumentos de consola.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Inicializa la escena principal.
     *
     * @param stage ventana principal de JavaFX.
     */
    @Override
    public void start(Stage stage) {
        DeezerClient apiClient = new DeezerClient();
        CatalogService catalogService = new CatalogService(apiClient);
        AudioPlayerService playerService = new JavaFxAudioPlayerService();
        MainView view = new MainView();

        PlayerController controller = new PlayerController(
                view,
                catalogService,
                playerService,
                new InMemoryPlaylistRepository(),
                new InMemoryHistoryRepository()
        );
        controller.initialize();

        Scene scene = new Scene(view.getRoot(), WIDTH, HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());

        stage.setTitle("Salvita Music");
        stage.setMinWidth(920);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }
}
