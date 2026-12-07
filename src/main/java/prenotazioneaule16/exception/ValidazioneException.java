/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ValidazioneException.java
 * @brief Definizione dell'eccezione controllata per errori di validazione dei dati di dominio.
 * @author Gruppo 16
 */
package prenotazioneaule16.exception;

/**
 * @brief Eccezione controllata lanciata in caso di violazione dei vincoli di dominio o input non validi.
 * @invariant getMessage() != null && !getMessage().trim().isEmpty()
 */
public class ValidazioneException extends Exception {

    /**
     * @brief Costruisce una nuova ValidazioneException con un messaggio diagnostico in italiano.
     * @param[in] messaggio Descrizione dell'errore di validazione.
     * @pre messaggio != null && !messaggio.trim().isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public ValidazioneException(String messaggio) {
        super(messaggio);
    }
}