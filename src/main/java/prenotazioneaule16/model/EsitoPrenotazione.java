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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

/**
 * @brief Rappresenta l'esito della valutazione preventiva di una prenotazione (senza modificare l'archivio).
 * @author Gruppo 16
 * @invariant getStato() != null
 * @invariant getMessaggio() != null && !getMessaggio().trim().isEmpty()
 */
public final class EsitoPrenotazione {
    private final StatoEsito stato;
    private final List<Prenotazione> prenotazioniProposte;
    private final List<LocalDate> dateConflitto;
    private final String messaggio;
    /**
     * @brief Costruisce un oggetto immutabile EsitoPrenotazione.
     * @param[in] stato Stato dell'esito della verifica.
     * @param[in] prenotazioniProposte Elenco delle prenotazioni proposte (confermabili o alternative).
     * @param[in] dateConflitto Elenco delle date interessate da conflitto o sostituzione aula.
     * @param[in] messaggio Messaggio diagnostico in lingua italiana.
     * @pre stato != null && messaggio != null && !messaggio.trim().isEmpty()
     * @post Crea un'istanza immutabile con i valori specificati.
     */
    public EsitoPrenotazione(StatoEsito stato, List<Prenotazione> prenotazioniProposte, List<LocalDate> dateConflitto, String messaggio) {
        this.stato = Objects.requireNonNull(stato, "Lo stato dell'esito non può essere nullo.");
        if (messaggio == null || messaggio.trim().isEmpty()) {
            throw new IllegalArgumentException("Il messaggio dell'esito è obbligatorio e non può essere vuoto.");
        }
        this.messaggio = messaggio.trim();

        this.prenotazioniProposte = (prenotazioniProposte == null) ? Collections.<Prenotazione>emptyList(): Collections.unmodifiableList(new ArrayList<Prenotazione>(prenotazioniProposte));

        this.dateConflitto = (dateConflitto == null) ? Collections.<LocalDate>emptyList() : Collections.unmodifiableList(new ArrayList<LocalDate>(dateConflitto));
    }

    public StatoEsito getStato() {
        return stato;
    }

    public List<Prenotazione> getPrenotazioniProposte() {
        return prenotazioniProposte;
    }

    public List<LocalDate> getDateConflitto() {
        return dateConflitto;
    }

    public String getMessaggio() {
        return messaggio;
    }

    /**
     * @brief Indica se l'esito consente la conferma dell'operazione (stato OK o ALTERNATIVA_PROPOSTA).
     * @return true se getStato() == StatoEsito.OK || getStato() == StatoEsito.ALTERNATIVA_PROPOSTA, false altrimenti.
     * @post result == (getStato() == StatoEsito.OK || getStato() == StatoEsito.ALTERNATIVA_PROPOSTA)
     */
    public boolean isConfermabile() {
        return this.stato == StatoEsito.OK || this.stato == StatoEsito.ALTERNATIVA_PROPOSTA;
    }
    
    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'esito.
     * @return Stringa contenente stato, numero di proposte e messaggio.
     */
    @Override
    public String toString() {
        return "EsitoPrenotazione{" + "stato=" + stato + ", proposte=" + prenotazioniProposte.size() + ", conflitti=" + dateConflitto.size() + ", messaggio='" + messaggio + '\'' + '}';
    }
}