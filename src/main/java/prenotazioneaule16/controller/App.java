/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file App.java
 * @brief Specifica della classe principale di avvio dell'applicazione JavaFX.
 * @author Gruppo 16
 */
package prenotazioneaule16.controller;

import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.persistence.ArchivioRepository;
import prenotazioneaule16.persistence.JsonArchivioRepository;
import prenotazioneaule16.service.SistemaPrenotazioni;

/**
 * @brief Entry point JavaFX: inizializza persistenza e facciata applicativa, carica l'archivio e avvia la GUI.
 * @author Gruppo 16
 */
public class App extends Application {
    
     private static final Path PERCORSO_ARCHIVIO = Paths.get("archivio_prenotazioni.json");
    private SistemaPrenotazioni sistema;

    /**
     * @brief Inizializza il sistema, carica i dati persistiti e mostra la finestra principale JavaFX.
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     * @throws Exception Se si verifica un errore durante il caricamento della vista FXML.
     * @pre primaryStage != null
     * @post La finestra principale dell'applicazione è inizializzata e visualizzata.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        ArchivioRepository repository = new JsonArchivioRepository(PERCORSO_ARCHIVIO);
        this.sistema = new SistemaPrenotazioni(repository);

        try {
            this.sistema.caricaArchivio();
        } catch (ArchivioIOException e) {
            mostraAvvisoErrore("Errore caricamento archivio", "Impossibile leggere il file di archivio (" + e.getMessage() + ").\n" + "L'applicazione verrà avviata con un archivio vuoto.");
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/prenotazioneaule16/view/MainView.fxml"));
        Parent root = loader.load();

        MainController mainController = loader.getController();
        mainController.init(this.sistema);

        Scene scene = new Scene(root);
        
        scene.getStylesheets().add(getClass().getResource("/prenotazioneaule16/view/stile.css").toExternalForm());
        
        primaryStage.setTitle("Sistema di Gestione e Prenotazione Aule Universitarie");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * @brief Punto di ingresso standard del programma Java.
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
         launch(args);
    }

    private void mostraAvvisoErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}