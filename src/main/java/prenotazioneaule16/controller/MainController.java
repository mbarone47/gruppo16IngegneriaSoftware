/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file MainController.java
 * @brief Specifica del controller principale della finestra a tre schede.
 * @author Gruppo 16
 */
package prenotazioneaule16.controller;

import prenotazioneaule16.service.SistemaPrenotazioni;
import javafx.fxml.FXML;

/**
 * @brief Gestisce la finestra principale (MainView.fxml) e coordina l'aggiornamento dei controller figli.
 * @author Gruppo 16
 */
public class MainController {
    @FXML
    private AuleController auleController;
    @FXML
    private DocentiController docentiController;
    @FXML
    private PrenotazioniController prenotazioniController;

    private SistemaPrenotazioni sistema;

   /**
     * @brief Inietta la facciata applicativa nel controller principale e nei controller delle tre schede.
     * @param[in] sistema Facciata applicativa condivisa.
     * @pre sistema != null
     * @post I controller figli sono inizializzati e le viste risultano sincronizzate con l'archivio.
     */
    public void init(SistemaPrenotazioni sistema) {
        this.sistema = sistema;

        Runnable aggiorna = new Runnable() {
            @Override
            public void run() {
                aggiornaTutteLeViste();
            }
        };

        if (auleController != null) {
            auleController.init(sistema, aggiorna);
        }
        if (docentiController != null) {
            docentiController.init(sistema, aggiorna);
        }
        if (prenotazioniController != null) {
            prenotazioniController.init(sistema);
        }
    }

    /**
     * @brief Aggiorna contemporaneamente le tabelle e i selettori di tutte e tre le schede operative.
     * @post Le viste di Aule, Docenti e Prenotazioni riflettono lo stato corrente di SistemaPrenotazioni.
     */
    public void aggiornaTutteLeViste() {
        if (sistema == null) {
            return;
        }
        if (auleController != null) {
            auleController.onResetFiltri();
        }
        if (docentiController != null) {
            docentiController.onResetFiltri();
        }
        if (prenotazioniController != null) {
            prenotazioniController.onResetFiltri();
        }
    }
    
}