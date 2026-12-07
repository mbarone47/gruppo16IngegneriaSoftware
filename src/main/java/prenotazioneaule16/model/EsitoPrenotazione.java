/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file EsitoPrenotazione.java
 * @brief Specifica della classe immutabile che incapsula il risultato della verifica preventiva di una prenotazione.
 * @author Gruppo 16
 */
package prenotazioneaule16.model;

import java.time.LocalDate;
import java.util.List;

/**
 * @brief Rappresenta l'esito della valutazione preventiva di una prenotazione (senza modificare l'archivio).
 * @author Gruppo 16
 * @invariant getStato() != null
 * @invariant getMessaggio() != null && !getMessaggio().trim().isEmpty()
 */
public class EsitoPrenotazione {

    /**
     * @brief Costruisce un oggetto immutabile EsitoPrenotazione.
     * @param[in] stato Stato dell'esito della verifica.
     * @param[in] prenotazioniProposte Elenco delle prenotazioni proposte (confermabili o alternative).
     * @param[in] dateConflitto Elenco delle date interessate da conflitto o sostituzione aula.
     * @param[in] messaggio Messaggio diagnostico in lingua italiana.
     * @pre stato != null && messaggio != null && !messaggio.trim().isEmpty()
     * @post Crea un'istanza immutabile con i valori specificati.
     */
    public EsitoPrenotazione(StatoEsito stato, List<Prenotazione> prenotazioniProposte,
                             List<LocalDate> dateConflitto, String messaggio) {
    }

    public StatoEsito getStato() {
        return null;
    }

    public List<Prenotazione> getPrenotazioniProposte() {
        return null;
    }

    public List<LocalDate> getDateConflitto() {
        return null;
    }

    public String getMessaggio() {
        return null;
    }

    /**
     * @brief Indica se l'esito consente la conferma dell'operazione (stato OK o ALTERNATIVA_PROPOSTA).
     * @return true se getStato() == StatoEsito.OK || getStato() == StatoEsito.ALTERNATIVA_PROPOSTA, false altrimenti.
     * @post result == (getStato() == StatoEsito.OK || getStato() == StatoEsito.ALTERNATIVA_PROPOSTA)
     */
    public boolean isConfermabile() {
        return false;
    }
}