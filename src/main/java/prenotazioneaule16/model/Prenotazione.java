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
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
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
    private String idPrenotazione;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private String idSerie;
    private Set<DayOfWeek> giorniSettimana;
    private LocalDate dataFineRicorrenza;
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
    public Prenotazione(String idPrenotazione, Aula aula, Docente docente, TipoAttivita tipoAttivita,String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine,String idSerie, Set<DayOfWeek> giorniSettimana, LocalDate dataFineRicorrenza) throws ValidazioneException {
        this.idPrenotazione = validaTesto(idPrenotazione, "L'identificativo della prenotazione è obbligatorio.");
        this.aula = Objects.requireNonNull(aula, ""); // gestito sotto con ValidazioneException
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;

        validaRiferimentiObbligatori(aula, docente, tipoAttivita);
        this.denominazione = validaTesto(denominazione, "La denominazione dell'attività è obbligatoria e non può essere vuota.");
        validaIntervalloOrario(data, oraInizio, oraFine);

        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;

        inizializzaRicorrenza(idSerie, giorniSettimana, dataFineRicorrenza, data);
    }
    
    public Prenotazione(String idPrenotazione, Aula aula, Docente docente, TipoAttivita tipoAttivita,String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
        this(idPrenotazione, aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine, null, null, null);
    
    }
    
    public String getIdPrenotazione() {
        return idPrenotazione;
    }

    public Aula getAula() {
        return aula;
    }

    public Docente getDocente() {
        return docente;
    }

    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    public String getDenominazione() {
        return denominazione;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public String getIdSerie() {
        return idSerie;
    }

    public Set<DayOfWeek> getGiorniSettimana() {
        return giorniSettimana;
    }

    public LocalDate getDataFineRicorrenza() {
        return dataFineRicorrenza;
    }

    public void setAula(Aula aula) throws ValidazioneException {
        if(aula==null){
            if (aula == null) {
            throw new ValidazioneException("L'aula della prenotazione è obbligatoria.");
        }
        this.aula = aula;
        }
    }

    public void setDocente(Docente docente) throws ValidazioneException {
        if (docente == null) {
            throw new ValidazioneException("Il docente responsabile è obbligatorio.");
        }
        this.docente = docente;
    }

    public void setTipoAttivita(TipoAttivita tipoAttivita) throws ValidazioneException {
        if (tipoAttivita == null) {
            throw new ValidazioneException("Il tipo di attività è obbligatorio.");
        }
        this.tipoAttivita = tipoAttivita;
    }

    public void setDenominazione(String denominazione) throws ValidazioneException {
        this.denominazione = validaTesto(denominazione, "La denominazione dell'attività è obbligatoria e non può essere vuota.");
    }

    public void setData(LocalDate data) throws ValidazioneException {
        if (data == null) {
            throw new ValidazioneException("La data della prenotazione è obbligatoria.");
        }
        if (this.dataFineRicorrenza != null && this.dataFineRicorrenza.isBefore(data)) {
            throw new ValidazioneException("La data dell'occorrenza non può essere successiva alla data fine ricorrenza.");
        }
        this.data = data;
    }

    public void setOraInizio(LocalTime oraInizio) throws ValidazioneException {
        if (oraInizio == null) {
            throw new ValidazioneException("L'ora di inizio è obbligatoria.");
        }
        if (!oraInizio.isBefore(this.oraFine)) {
            throw new ValidazioneException("L'ora di inizio deve essere strettamente precedente all'ora di fine.");
        }
        this.oraInizio = oraInizio;
    }

    public void setOraFine(LocalTime oraFine) throws ValidazioneException {
        if (oraFine == null) {
            throw new ValidazioneException("L'ora di fine è obbligatoria.");
        }
        if (!this.oraInizio.isBefore(oraFine)) {
            throw new ValidazioneException("L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }
        this.oraFine = oraFine;
    }

    public void setIdSerie(String id) {
        if(id==null || id.trim().isEmpty()){
            this.idSerie=null;
        }
        else{
            this.idSerie=id.trim();
        }
    }

    public void setGiorniSettimana(Set<DayOfWeek> giorniSettimana) {
        if(giorniSettimana==null || giorniSettimana.isEmpty()){
            this.giorniSettimana=null;
        }
        else{
            this.giorniSettimana=giorniSettimana;
        }
    }

    public void setDataFineRicorrenza(LocalDate data) throws ValidazioneException{
        if (data != null && data.isBefore(this.data)){
            throw new ValidazioneException("La data di fine ricorrenza non può essere precedente alla data dell'occorrenza.");
        }
        this.dataFineRicorrenza = data;
    }

    /**
     * @brief Indica se la prenotazione appartiene a una serie ricorrente.
     * @return true se getIdSerie() != null, false altrimenti.
     * @post result == (getIdSerie() != null)
     */
    public boolean isRicorrente() {
        return this.idSerie != null;
    }

    /**
     * @brief Verifica se la prenotazione si sovrappone temporalmente a un'altra prenotazione (ammettendo fasce contigue).
     * @param[in] altra Altra prenotazione da confrontare.
     * @return true se la data coincide e gli intervalli orari si intersecano, false altrimenti.
     * @pre altra != null
     * @post result == (getData().equals(altra.getData()) && getOraInizio().isBefore(altra.getOraFine()) && getOraFine().isAfter(altra.getOraInizio()))
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        Objects.requireNonNull(altra, "La prenotazione da confrontare non può essere nulla.");
            return this.data.equals(altra.data) && this.oraInizio.isBefore(altra.oraFine)&& this.oraFine.isAfter(altra.oraInizio);
    }

    /**
     * @brief Ordina cronologicamente le prenotazioni per data crescente, oraInizio crescente e idPrenotazione.
     * @param[in] altra Altra prenotazione da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordinamento cronologico.
     * @pre altra != null
     */
    @Override
    public int compareTo(Prenotazione altra) {
        Objects.requireNonNull(altra, "La prenotazione da confrontare non può essere nulla.");
        int cmpData = this.data.compareTo(altra.data);
        if (cmpData != 0) {
            return cmpData;
        }
        int cmpOra = this.oraInizio.compareTo(altra.oraInizio);
        if (cmpOra != 0) {
            return cmpOra;
        }
        return this.idPrenotazione.compareTo(altra.idPrenotazione);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione)) {
            return false;
        }
        Prenotazione that = (Prenotazione) o;
        return this.idPrenotazione.equals(that.idPrenotazione);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.idPrenotazione);
    }
    
    /**
     * @brief Restituisce una descrizione testuale sintetica della prenotazione.
     * @return Stringa con data, fascia oraria, denominazione, aula e docente.
     */
    @Override
    public String toString() {
        return data + " [" + oraInizio + "-" + oraFine + "] " + denominazione + " - Aula: " + aula.getCodice() + " - Docente: " + docente.getCognome();
    }
    
    private static String validaTesto(String valore, String messaggioErrore) throws ValidazioneException {
        if (valore == null || valore.trim().isEmpty()) {
            throw new ValidazioneException(messaggioErrore);
        }
        return valore.trim();
    }

    private static void validaRiferimentiObbligatori(Aula aula, Docente docente, TipoAttivita tipoAttivita)
            throws ValidazioneException {
        if (aula == null) {
            throw new ValidazioneException("L'aula della prenotazione è obbligatoria.");
        }
        if (docente == null) {
            throw new ValidazioneException("Il docente responsabile è obbligatorio.");
        }
        if (tipoAttivita == null) {
            throw new ValidazioneException("Il tipo di attività è obbligatorio.");
        }
    }

    private static void validaIntervalloOrario(LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws ValidazioneException {
        if (data == null) {
            throw new ValidazioneException("La data della prenotazione è obbligatoria.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new ValidazioneException("Ora di inizio e ora di fine sono obbligatorie.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new ValidazioneException("L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }
    }
    private void inizializzaRicorrenza(String idSerie, Set<DayOfWeek> giorniSettimana, LocalDate dataFineRicorrenza, LocalDate dataOccorrenza) throws ValidazioneException {
        if (idSerie == null) {
            if (giorniSettimana != null || dataFineRicorrenza != null) {
                throw new ValidazioneException(
                        "Una prenotazione singola non può specificare giorni della settimana o data fine ricorrenza.");
            }
            this.idSerie = null;
            this.giorniSettimana = null;
            this.dataFineRicorrenza = null;
            return;
        }

        if (idSerie.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della serie ricorrente non può essere vuoto.");
        }
        if (giorniSettimana == null || giorniSettimana.isEmpty()) {
            throw new ValidazioneException("Selezionare almeno un giorno della settimana per la ricorrenza.");
        }
        if (dataFineRicorrenza == null) {
            throw new ValidazioneException("La data di fine ricorrenza è obbligatoria per le prenotazioni periodiche.");
        }
        if (dataFineRicorrenza.isBefore(dataOccorrenza)) {
            throw new ValidazioneException(
                    "La data di fine ricorrenza non può essere precedente alla data dell'occorrenza.");
        }

        this.idSerie = idSerie.trim();
        this.giorniSettimana = Collections.unmodifiableSet(EnumSet.copyOf(giorniSettimana));
        this.dataFineRicorrenza = dataFineRicorrenza;
    }
}