/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file Prenotazione.java
 * @brief Specifica della classe di dominio Prenotazione e dei vincoli temporali e associativi.
 * @author Gruppo 16
 */
package prenotazioneaule16.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import prenotazioneaule16.exception.ValidazioneException;

/**
 * @brief Rappresenta una singola occorrenza di prenotazione (singola o appartenente a una serie ricorrente).
 * @author Gruppo 16
 * @invariant getIdPrenotazione() != null && !getIdPrenotazione().trim().isEmpty()
 * @invariant getAula() != null && getDocente() != null && getTipoAttivita() != null
 * @invariant getDenominazione() != null && !getDenominazione().trim().isEmpty()
 * @invariant getData() != null && getOraInizio() != null && getOraFine() != null && getOraInizio().isBefore(getOraFine())
 * @invariant getIdSerie() == null || (getDataFineRicorrenza() != null && getGiorniSettimana() != null && !getGiorniSettimana().isEmpty())
 */
public class Prenotazione implements Comparable<Prenotazione> {

    /**
     * @brief Costruisce una nuova Prenotazione singola verificando le invarianti di dominio.
     * @param[in] idPrenotazione Identificativo univoco della prenotazione.
     * @param[in] aula Aula assegnata alla prenotazione.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipoAttivita Tipologia di attività didattica.
     * @param[in] denominazione Denominazione o titolo dell'attività.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @throws ValidazioneException Se i campi obbligatori sono nulli/vuoti o oraInizio non precede oraFine.
     * @pre Parametri obbligatori non nulli, denominazione non vuota, oraInizio.isBefore(oraFine)
     * @post !isRicorrente() e inizializza l'occorrenza mantenendo le invarianti.
     */
    public Prenotazione(String idPrenotazione, Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws ValidazioneException {
    }

    /**
     * @brief Costruisce un'occorrenza di Prenotazione appartenente a una serie ricorrente settimanale.
     * @param[in] idPrenotazione Identificativo univoco della singola occorrenza.
     * @param[in] aula Aula assegnata all'occorrenza.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipoAttivita Tipologia di attività didattica.
     * @param[in] denominazione Denominazione o titolo dell'attività.
     * @param[in] data Data della specifica occorrenza.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @param[in] idSerie Identificativo condiviso dalla serie ricorrente.
     * @param[in] giorniSettimana Giorni della settimana in cui si ripete la ricorrenza.
     * @param[in] dataFineRicorrenza Data conclusiva della serie ricorrente.
     * @throws ValidazioneException Se i campi obbligatori sono nulli/vuoti, oraInizio >= oraFine o i dati di ricorrenza non sono validi.
     * @pre Parametri obbligatori non nulli, oraInizio.isBefore(oraFine), idSerie non vuoto, giorniSettimana non vuoto, dataFineRicorrenza != null
     * @post isRicorrente() e inizializza l'occorrenza mantenendo le invarianti.
     */
    public Prenotazione(String idPrenotazione, Aula aula, Docente docente, TipoAttivita tipoAttivita,
                        String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                        String idSerie, Set<DayOfWeek> giorniSettimana, LocalDate dataFineRicorrenza)
            throws ValidazioneException {
    }

    public String getIdPrenotazione() {
        return null;
    }

    public Aula getAula() {
        return null;
    }

    public Docente getDocente() {
        return null;
    }

    public TipoAttivita getTipoAttivita() {
        return null;
    }

    public String getDenominazione() {
        return null;
    }

    public LocalDate getData() {
        return null;
    }

    public LocalTime getOraInizio() {
        return null;
    }

    public LocalTime getOraFine() {
        return null;
    }

    public String getIdSerie() {
        return null;
    }

    public Set<DayOfWeek> getGiorniSettimana() {
        return null;
    }

    public LocalDate getDataFineRicorrenza() {
        return null;
    }

    public void setAula(Aula aula) throws ValidazioneException {
    }

    public void setDocente(Docente docente) throws ValidazioneException {
    }

    public void setTipoAttivita(TipoAttivita tipoAttivita) throws ValidazioneException {
    }

    public void setDenominazione(String denominazione) throws ValidazioneException {
    }

    public void setData(LocalDate data) throws ValidazioneException {
    }

    public void setOraInizio(LocalTime oraInizio) throws ValidazioneException {
    }

    public void setOraFine(LocalTime oraFine) throws ValidazioneException {
    }

    public void setIdSerie(String id) {
    }

    public void setGiorniSettimana(Set<DayOfWeek> giorniSettimana) {
    }

    public void setDataFineRicorrenza(LocalDate data) {
    }

    /**
     * @brief Indica se la prenotazione appartiene a una serie ricorrente.
     * @return true se getIdSerie() != null, false altrimenti.
     * @post result == (getIdSerie() != null)
     */
    public boolean isRicorrente() {
        return false;
    }

    /**
     * @brief Verifica se la prenotazione si sovrappone temporalmente a un'altra prenotazione (ammettendo fasce contigue).
     * @param[in] altra Altra prenotazione da confrontare.
     * @return true se la data coincide e gli intervalli orari si intersecano, false altrimenti.
     * @pre altra != null
     * @post result == (getData().equals(altra.getData()) && getOraInizio().isBefore(altra.getOraFine()) && getOraFine().isAfter(altra.getOraInizio()))
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        return false;
    }

    /**
     * @brief Ordina cronologicamente le prenotazioni per data crescente, oraInizio crescente e idPrenotazione.
     * @param[in] altra Altra prenotazione da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordinamento cronologico.
     * @pre altra != null
     */
    @Override
    public int compareTo(Prenotazione altra) {
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }
}