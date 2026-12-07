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

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @brief Entry point JavaFX: inizializza persistenza e facciata applicativa, carica l'archivio e avvia la GUI.
 * @author Gruppo 16
 */
public class App extends Application {

    /**
     * @brief Inizializza il sistema, carica i dati persistiti e mostra la finestra principale JavaFX.
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     * @throws Exception Se si verifica un errore durante il caricamento della vista FXML.
     * @pre primaryStage != null
     * @post La finestra principale dell'applicazione è inizializzata e visualizzata.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
    }

    /**
     * @brief Punto di ingresso standard del programma Java.
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
    }
}