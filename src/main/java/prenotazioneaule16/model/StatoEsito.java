/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file StatoEsito.java
 * @brief Definizione dell'enumerazione degli esiti possibili nella valutazione di una prenotazione.
 * @author Gruppo 16
 */
package prenotazioneaule16.model;

/**
 * @brief Enumerazione degli esiti possibili della valutazione preventiva di una prenotazione.
 */
public enum StatoEsito {
    OK,
    CONFLITTO_DOCENTE,
    ALTERNATIVA_PROPOSTA,
    NESSUNA_ALTERNATIVA
}