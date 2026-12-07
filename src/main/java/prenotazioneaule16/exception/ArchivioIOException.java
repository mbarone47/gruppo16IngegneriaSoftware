/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ArchivioIOException.java
 * @brief Definizione dell'eccezione controllata per errori di input/output o parsing JSON.
 * @author Gruppo 16
 */
package prenotazioneaule16.exception;

/**
 * @brief Eccezione controllata lanciata in caso di errori di lettura, scrittura o parsing del file locale JSON.
 * @invariant getMessage() != null && !getMessage().trim().isEmpty()
 */
public class ArchivioIOException extends Exception {

    /**
     * @brief Costruisce una nuova ArchivioIOException con un messaggio diagnostico in italiano.
     * @param[in] messaggio Descrizione dell'errore di I/O.
     * @pre messaggio != null && !messaggio.trim().isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public ArchivioIOException(String messaggio) {
        super(messaggio);
    }

    /**
     * @brief Costruisce una nuova ArchivioIOException incapsulando l'eccezione originale.
     * @param[in] messaggio Descrizione dell'errore di I/O.
     * @param[in] causa Eccezione sottostante che ha provocato l'errore.
     * @pre messaggio != null && !messaggio.trim().isEmpty() && causa != null
     * @post getMessage().equals(messaggio) && getCause() == causa
     */
    public ArchivioIOException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}