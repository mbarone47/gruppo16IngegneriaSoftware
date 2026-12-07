/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ElementoNonTrovatoException.java
 * @brief Definizione dell'eccezione controllata per elementi non presenti nell'archivio.
 * @author Gruppo 16
 */
package prenotazioneaule16.exception;

/**
 * @brief Eccezione controllata lanciata quando un'operazione richiede un'aula, un docente o una prenotazione inesistente.
 * @invariant getMessage() != null && !getMessage().trim().isEmpty()
 */
public class ElementoNonTrovatoException extends Exception {

    /**
     * @brief Costruisce una nuova ElementoNonTrovatoException con un messaggio diagnostico in italiano.
     * @param[in] messaggio Descrizione dell'elemento non trovato.
     * @pre messaggio != null && !messaggio.trim().isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public ElementoNonTrovatoException(String messaggio) {
        super(messaggio);
    }
}
