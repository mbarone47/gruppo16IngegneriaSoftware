/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file AuleController.java
 * @brief Specifica del controller della scheda grafica Gestione Aule.
 * @author Gruppo 16
 */
package prenotazioneaule16.controller;

import prenotazioneaule16.service.SistemaPrenotazioni;

/**
 * @brief Gestisce interazioni, filtri, tabella e finestre modali della sezione Gestione Aule (AuleView.fxml).
 * @author Gruppo 16
 */
public class AuleController {

    /**
     * @brief Inizializza il controller collegandolo alla facciata applicativa e popolando la tabella aule.
     * @param[in] sistema Facciata applicativa del sistema.
     * @pre sistema != null
     * @post Il controller è pronto a gestire gli eventi della vista Aule.
     */
    public void init(SistemaPrenotazioni sistema) {
    }

    /**
     * @brief Avvia il flusso guidato di inserimento di una nuova aula.
     * @post Se confermato e valido, la nuova aula è salvata e visualizzata in tabella.
     */
    public void onInserisciAula() {
    }

    /**
     * @brief Avvia la modifica dei dati dell'aula selezionata in tabella (mantenendo il codice immutabile).
     * @post Se confermato e valido, l'aula selezionata risulta aggiornata in tabella e su file.
     */
    public void onModificaAula() {
    }

    /**
     * @brief Avvia l'eliminazione dell'aula selezionata previa conferma modale del numero di prenotazioni a cascata.
     * @post Se confermato, l'aula e le prenotazioni collegate sono rimosse e la tabella è aggiornata.
     */
    public void onCancellaAula() {
    }

    /**
     * @brief Filtra l'elenco delle aule in base ai criteri inseriti nella barra di ricerca.
     * @post La tabella mostra le sole aule compatibili con i filtri attivi.
     */
    public void onCercaAule() {
    }

    /**
     * @brief Azzera tutti i filtri di ricerca e ripristina l'elenco completo delle aule.
     * @post I campi filtro sono svuotati e la tabella visualizza tutte le aule censite.
     */
    public void onResetFiltri() {
    }
}