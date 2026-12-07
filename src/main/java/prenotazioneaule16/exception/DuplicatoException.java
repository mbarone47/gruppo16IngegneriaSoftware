/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file DuplicatoException.java
 * @brief Definizione dell'eccezione controllata per il rilevamento di chiavi duplicate.
 * @author Gruppo 16
 */
package prenotazioneaule16.exception;

/**
 * @brief Eccezione controllata lanciata quando si tenta di inserire o aggiornare un elemento con chiave già esistente.
 * @invariant getMessage() != null && !getMessage().trim().isEmpty()
 */
public class DuplicatoException extends Exception {

    /**
     * @brief Costruisce una nuova DuplicatoException con un messaggio diagnostico in italiano.
     * @param[in] messaggio Descrizione della chiave duplicata rilevata.
     * @pre messaggio != null && !messaggio.trim().isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public DuplicatoException(String messaggio) {
        super(messaggio);
    }
}
