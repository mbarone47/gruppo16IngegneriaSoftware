/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ArchivioRepository.java
 * @brief Specifica dell'interfaccia per la persistenza dell'archivio applicativo.
 * @author Gruppo 16
 */
package prenotazioneaule16.persistence;

import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.model.ArchivioDati;

/**
 * @brief Interfaccia che astrae le operazioni di caricamento e salvataggio dell'archivio dati.
 * @author Gruppo 16
 */
public interface ArchivioRepository {

    /**
     * @brief Carica l'intero archivio dati dalla sorgente persistente.
     * @return Istanza di ArchivioDati popolata con aule, docenti e prenotazioni salvate.
     * @throws ArchivioIOException Se si verifica un errore di lettura o deserializzazione dei dati.
     * @post result != null
     */
    ArchivioDati carica() throws ArchivioIOException;

    /**
     * @brief Salva l'intero stato dell'archivio dati nella sorgente persistente.
     * @param[in] archivio Contenitore dati da serializzare e memorizzare.
     * @throws ArchivioIOException Se si verifica un errore di scrittura su memoria persistente.
     * @pre archivio != null
     * @post Lo stato di archivio è memorizzato in modo persistente.
     */
    void salva(ArchivioDati archivio) throws ArchivioIOException;
}