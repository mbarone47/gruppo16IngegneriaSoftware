/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ArchivioDati.java
 * @brief Specifica del contenitore dati serializzabile per la persistenza dell'archivio applicativo.
 * @author Gruppo 16
 */
package prenotazioneaule16.model;

import java.util.List;

/**
 * @brief Contenitore serializzabile dell'intero stato dell'archivio (aule, docenti, prenotazioni).
 * @author Gruppo 16
 * @invariant getAule() != null && getDocenti() != null && getPrenotazioni() != null
 */
public class ArchivioDati {

    /**
     * @brief Costruisce un ArchivioDati vuoto con collezioni inizializzate.
     * @post getAule().isEmpty() && getDocenti().isEmpty() && getPrenotazioni().isEmpty()
     */
    public ArchivioDati() {
    }

    /**
     * @brief Costruisce un ArchivioDati a partire dalle collezioni fornite.
     * @param[in] aule Lista delle aule censite.
     * @param[in] docenti Lista dei docenti censiti.
     * @param[in] prenotazioni Lista delle prenotazioni registrate.
     * @pre aule != null && docenti != null && prenotazioni != null
     * @post Inizializza il contenitore garantendo collezioni non nulle.
     */
    public ArchivioDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
    }

    public List<Aula> getAule() {
        return null;
    }

    public List<Docente> getDocenti() {
        return null;
    }

    public List<Prenotazione> getPrenotazioni() {
        return null;
    }
}