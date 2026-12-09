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

import java.util.ArrayList;
import java.util.List;
import prenotazioneaule16.exception.ValidazioneException;

/**
 * @brief Contenitore serializzabile dell'intero stato dell'archivio (aule, docenti, prenotazioni).
 * @author Gruppo 16
 * @invariant getAule() != null && getDocenti() != null && getPrenotazioni() != null
 */
public class ArchivioDati {
    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;
    /**
     * @brief Costruisce un ArchivioDati vuoto con collezioni inizializzate.
     * @post getAule().isEmpty() && getDocenti().isEmpty() && getPrenotazioni().isEmpty()
     */
    public ArchivioDati() {
        this.aule = new ArrayList<>();
        this.docenti = new ArrayList<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Costruisce un ArchivioDati a partire dalle collezioni fornite.
     * @param[in] aule Lista delle aule censite.
     * @param[in] docenti Lista dei docenti censiti.
     * @param[in] prenotazioni Lista delle prenotazioni registrate.
     * @pre aule != null && docenti != null && prenotazioni != null
     * @post Inizializza il contenitore garantendo collezioni non nulle.
     */
    public ArchivioDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws ValidazioneException {
        if (aule == null) {
            throw new ValidazioneException("La lista delle aule non può essere null.");
        }
        if (docenti == null) {
            throw new ValidazioneException("La lista dei docenti non può essere null.");
        }
        if (prenotazioni == null) {
            throw new ValidazioneException("La lista delle prenotazioni non può essere null.");
        }

        this.aule = new ArrayList<>(aule);
        this.docenti = new ArrayList<>(docenti);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }
     /**
     * @brief Restituisce la lista delle aule censite.
     * @return Copia difensiva della lista delle aule.
     */
    
    public List<Aula> getAule() {
        return new ArrayList<>(aule);
    }
/**
     * @brief Restituisce la lista dei docenti censiti.
     * @return Copia difensiva della lista dei docenti.
     */
    public List<Docente> getDocenti() {
       if (this.docenti == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(this.docenti);
    }
/**
     * @brief Restituisce la lista delle prenotazioni registrate.
     * @return Copia difensiva della lista delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
       if (this.prenotazioni == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(this.prenotazioni);
    }
    
    /**
     * @brief Restituisce una rappresentazione testuale riepilogativa dell'archivio.
     * @return Stringa con il numero di aule, docenti e prenotazioni.
     */
    @Override
    public String toString() {
        return "ArchivioDati [aule=" + aule.size() + ", docenti=" + docenti.size() + ", prenotazioni=" + prenotazioni.size() + "]";
    }
    
    
}