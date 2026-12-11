/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file SistemaPrenotazioni.java
 * @brief Specifica della facciata applicativa di coordinamento tra gestori di dominio e persistenza.
 * @author Gruppo 16
 */
package prenotazioneaule16.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.exception.DuplicatoException;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.ArchivioDati;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.EsitoPrenotazione;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.TipoAttivita;
import prenotazioneaule16.persistence.ArchivioRepository;

/**
 * @brief Facciata di coordinamento tra GestoreAule, GestoreDocenti, GestorePrenotazioni e ArchivioRepository.
 * @author Gruppo 16
 * @invariant repository != null && gestoreAule != null && gestoreDocenti != null && gestorePrenotazioni != null
 */
public class SistemaPrenotazioni {
    private final GestoreAule gestoreAule;
    private final GestoreDocenti gestoreDocenti;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final ArchivioRepository repository;
    /**
     * @brief Costruisce la facciata applicativa iniettando l'astrazione di persistenza.
     * @param[in] repository Implementazione di ArchivioRepository da utilizzare per il salvataggio e caricamento.
     * @pre repository != null
     * @post Inizializza la facciata e i tre gestori applicativi.
     */
    public SistemaPrenotazioni(ArchivioRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Il repository non può essere null.");
        }
        this.repository = repository;
        this.gestoreAule = new GestoreAule();
        this.gestoreDocenti = new GestoreDocenti();
        this.gestorePrenotazioni = new GestorePrenotazioni();
    }

    /**
     * @brief Carica i dati dall'archivio persistente e inizializza i gestori in memoria.
     * @throws ArchivioIOException Se si verifica un errore durante la lettura dell'archivio.
     * @post I gestori di aule, docenti e prenotazioni sono popolati con i dati caricati.
     */
    public void caricaArchivio() throws ArchivioIOException {
        ArchivioDati archivio = this.repository.carica();
        this.gestoreAule.inizializza(archivio.getAule());
        this.gestoreDocenti.inizializza(archivio.getDocenti());
        this.gestorePrenotazioni.inizializza(archivio.getPrenotazioni());
    }

    /**
     * @brief Salva lo stato corrente di aule, docenti e prenotazioni tramite ArchivioRepository.
     * @throws ArchivioIOException Se si verifica un errore durante la scrittura su memoria persistente.
     * @post Lo stato corrente dell'archivio è persistito.
     */
    public void salvaArchivio() throws ArchivioIOException {
        try {
            ArchivioDati archivio = new ArchivioDati(
                    this.gestoreAule.getTutteAule(),
                    this.gestoreDocenti.getDocentiOrdinati(),
                    this.gestorePrenotazioni.getPrenotazioniOrdinate()
            );
            this.repository.salva(archivio);
        } catch (ValidazioneException e) {
            throw new ArchivioIOException("Errore interno nella preparazione dei dati da salvare.", e);
        }
    }

    /**
     * @brief Registra definitivamente le prenotazioni confermate dall'operatore e salva l'archivio.
     * @param[in] nuove Lista delle prenotazioni da consolidare.
     * @throws ValidazioneException Se la lista è nulla, vuota o non valida.
     * @throws ArchivioIOException Se il salvataggio su persistenza fallisce.
     * @pre nuove != null && !nuove.isEmpty()
     * @post Le prenotazioni sono registrate in memoria e salvate su persistenza.
     */
    public void confermaPrenotazioni(List<Prenotazione> nuove) throws ValidazioneException, ArchivioIOException {
        this.gestorePrenotazioni.registraPrenotazioni(nuove);
        salvaArchivio();
    }

    /**
     * @brief Elimina a cascata le prenotazioni collegate all'aula, rimuove l'aula e salva l'archivio.
     * @param[in] codice Codice univoco dell'aula da eliminare.
     * @return Numero di prenotazioni collegate eliminate a cascata.
     * @throws ValidazioneException Se il codice è nullo o vuoto.
     * @throws ElementoNonTrovatoException Se l'aula non esiste.
     * @throws ArchivioIOException Se il salvataggio su persistenza fallisce.
     * @pre codice != null && !codice.trim().isEmpty()
     * @post L'aula e le relative prenotazioni sono rimosse e l'archivio è salvato.
     */
    public int cancellaAula(String codice) throws ValidazioneException, ElementoNonTrovatoException, ArchivioIOException {
        if (codice == null || codice.trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula da eliminare non può essere vuoto.");
        }
        if (!this.gestoreAule.cercaPerCodice(codice).isPresent()) {
            throw new ElementoNonTrovatoException("Nessuna aula trovata con codice '" + codice + "'.");
        }
        int rimosse = this.gestorePrenotazioni.rimuoviCollegateAula(codice);
        this.gestoreAule.rimuoviAula(codice);
        salvaArchivio();
        return rimosse;
    }

    /**
     * @brief Elimina a cascata le prenotazioni collegate al docente, rimuove il docente e salva l'archivio.
     * @param[in] email E-mail istituzionale del docente da eliminare.
     * @return Numero di prenotazioni collegate eliminate a cascata.
     * @throws ValidazioneException Se l'e-mail è nulla o vuota.
     * @throws ElementoNonTrovatoException Se il docente non esiste.
     * @throws ArchivioIOException Se il salvataggio su persistenza fallisce.
     * @pre email != null && !email.trim().isEmpty()
     * @post Il docente e le relative prenotazioni sono rimossi e l'archivio è salvato.
     */
    public int cancellaDocente(String email) throws ValidazioneException, ElementoNonTrovatoException, ArchivioIOException {
      if (email == null || email.trim().isEmpty()) {
            throw new ValidazioneException("L'e-mail del docente da eliminare non può essere vuota.");
        }
        if (!this.gestoreDocenti.cercaPerEmail(email).isPresent()) {
            throw new ElementoNonTrovatoException("Nessun docente trovato con e-mail '" + email + "'.");
        }
        int rimosse = this.gestorePrenotazioni.rimuoviCollegateDocente(email);
        this.gestoreDocenti.rimuoviDocente(email);
        salvaArchivio();
        return rimosse;
    }

    /**
     * @brief Restituisce il numero di prenotazioni associate all'aula indicata.
     * @param[in] codice Codice dell'aula.
     * @return Numero di prenotazioni collegate.
     * @post result >= 0
     */
    public int contaPrenotazioniCollegateAula(String codice) {
        return this.gestorePrenotazioni.contaCollegateAula(codice);
    }

    /**
     * @brief Restituisce il numero di prenotazioni associate al docente indicato.
     * @param[in] email E-mail istituzionale del docente.
     * @return Numero di prenotazioni collegate.
     * @post result >= 0
     */
    public int contaPrenotazioniCollegateDocente(String email) {
        return this.gestorePrenotazioni.contaCollegateDocente(email);
    }

    /**
     * @brief Inserisce una nuova aula e salva automaticamente l'archivio.
     * @param[in] aula Aula da inserire.
     * @throws ValidazioneException Se aula è null.
     * @throws DuplicatoException Se il codice aula esiste già.
     * @throws ArchivioIOException Se il salvataggio fallisce.
     */
    public void inserisciAula(Aula aula) throws ValidazioneException, DuplicatoException, ArchivioIOException {
        this.gestoreAule.inserisciAula(aula);
        salvaArchivio();
    }

    /**
     * @brief Modifica un'aula esistente e salva automaticamente l'archivio.
     * @param[in] aulaAggiornata Aula con i dati aggiornati.
     * @throws ValidazioneException Se aulaAggiornata è null.
     * @throws ElementoNonTrovatoException Se l'aula non esiste.
     * @throws ArchivioIOException Se il salvataggio fallisce.
     */
    public void modificaAula(Aula aulaAggiornata) throws ValidazioneException, ElementoNonTrovatoException, ArchivioIOException {
        this.gestoreAule.modificaAula(aulaAggiornata);
        salvaArchivio();
    }

    /**
     * @brief Restituisce tutte le aule censite ordinate.
     * @return Lista ordinata delle aule.
     */
    public List<Aula> getTutteAule() {
       return this.gestoreAule.getTutteAule();
    }

    /**
     * @brief Ricerca un'aula per codice identificativo.
     * @param[in] codice Codice aula da cercare.
     * @return Optional con l'aula trovata o vuoto.
     */
    public Optional<Aula> cercaAulaPerCodice(String codice) {
        return this.gestoreAule.cercaPerCodice(codice);
    }

    /**
     * @brief Ricerca le aule compatibili con i filtri opzionali specificati.
     * @param[in] codice Filtro codice (opzionale).
     * @param[in] nome Filtro nome (opzionale).
     * @param[in] capienzaMin Filtro capienza minima (opzionale).
     * @param[in] elettrificata Filtro elettrificazione (opzionale).
     * @param[in] postazioniHw Filtro postazioni hardware (opzionale).
     * @return Lista ordinata delle aule corrispondenti.
     */
    public List<Aula> cercaAule(String codice, String nome, Integer capienzaMin, Boolean elettrificata, Boolean postazioniHw) {
        return this.gestoreAule.cercaAule(codice, nome, capienzaMin, elettrificata, postazioniHw);
    }

    /**
     * @brief Inserisce un nuovo docente e salva automaticamente l'archivio.
     * @param[in] docente Docente da inserire.
     * @throws ValidazioneException Se docente è null.
     * @throws DuplicatoException Se l'e-mail esiste già.
     * @throws ArchivioIOException Se il salvataggio fallisce.
     */
    public void inserisciDocente(Docente docente) throws ValidazioneException, DuplicatoException, ArchivioIOException {
        this.gestoreDocenti.inserisciDocente(docente);
        salvaArchivio();
    }
    

    /**
     * @brief Modifica un docente esistente, aggiorna eventuali riferimenti e salva l'archivio.
     * @param[in] emailOriginale E-mail attuale del docente.
     * @param[in] docenteAggiornato Docente con i dati aggiornati.
     * @throws ValidazioneException Se i parametri non sono validi.
     * @throws ElementoNonTrovatoException Se il docente originale non esiste.
     * @throws DuplicatoException Se la nuova e-mail è già in uso.
     * @throws ArchivioIOException Se il salvataggio fallisce.
     */
    public void modificaDocente(String emailOriginale, Docente docenteAggiornato) throws ValidazioneException, ElementoNonTrovatoException, DuplicatoException, ArchivioIOException {
        this.gestoreDocenti.modificaDocente(emailOriginale, docenteAggiornato);
        salvaArchivio();
    }

    /**
     * @brief Restituisce tutti i docenti censiti ordinati per cognome e nome.
     * @return Lista ordinata dei docenti.
     */
    public List<Docente> getDocentiOrdinati() {
        return this.gestoreDocenti.getDocentiOrdinati();
    }

    /**
     * @brief Ricerca i docenti per sottostringa sul cognome.
     * @param[in] cognome Sottostringa del cognome.
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> cercaDocentiPerCognome(String cognome) {
        return this.gestoreDocenti.cercaPerCognome(cognome);
    }

    /**
     * @brief Ricerca un docente per e-mail istituzionale.
     * @param[in] email E-mail da cercare.
     * @return Optional con il docente trovato o vuoto.
     */
    public Optional<Docente> cercaDocentePerEmail(String email) {
        return this.gestoreDocenti.cercaPerEmail(email);
    }

    /**
     * @brief Ricerca le aule disponibili nella data e fascia oraria indicate.
     * @param[in] data Data richiesta.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @param[in] capMin Capienza minima richiesta.
     * @param[in] elettr Richiesta prese elettriche.
     * @param[in] hw Richiesta postazioni hardware.
     * @return Lista delle aule idonee e libere.
     * @throws ValidazioneException Se i parametri temporali o di capienza non sono validi.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capMin, boolean elettr, boolean hw) throws ValidazioneException {
        return this.gestorePrenotazioni.cercaAuleDisponibili(this.gestoreAule.getTutteAule(), data, oraInizio, oraFine, capMin, elettr, hw);
    }

    /**
     * @brief Valuta preventivamente una prenotazione singola senza alterare l'archivio.
     * @param[in] aula Aula richiesta.
     * @param[in] docente Docente richiedente.
     * @param[in] tipo Tipologia di attività.
     * @param[in] denom Denominazione dell'attività.
     * @param[in] data Data richiesta.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @return Esito della valutazione preventiva.
     * @throws ValidazioneException Se i dati della richiesta non sono validi.
     */
    public EsitoPrenotazione valutaPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo, String denom, LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
       return this.gestorePrenotazioni.valutaPrenotazioneSingola(aula, docente, tipo, denom, data, oraInizio, oraFine, this.gestoreAule.getTutteAule());
    }

    /**
     * @brief Valuta preventivamente una prenotazione ricorrente multi-giorno senza alterare l'archivio.
     * @param[in] aula Aula principale richiesta.
     * @param[in] docente Docente richiedente.
     * @param[in] tipo Tipologia di attività.
     * @param[in] denom Denominazione dell'attività.
     * @param[in] dataInizio Data di inizio ricorrenza.
     * @param[in] dataFine Data di fine ricorrenza.
     * @param[in] giorni Giorni della settimana selezionati.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @return Esito della valutazione preventiva.
     * @throws ValidazioneException Se i dati della ricorrenza non sono validi.
     */
    public EsitoPrenotazione valutaPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo, String denom, LocalDate dataInizio, LocalDate dataFine, Set<DayOfWeek> giorni, LocalTime oraInizio, LocalTime oraFine)
            throws ValidazioneException {
        return this.gestorePrenotazioni.valutaPrenotazioneRicorrente(aula, docente, tipo, denom, dataInizio, dataFine, giorni, oraInizio, oraFine, this.gestoreAule.getTutteAule());
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate cronologicamente.
     * @return Lista ordinata delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioniOrdinate() {
        return this.gestorePrenotazioni.getPrenotazioniOrdinate();
    }

    /**
     * @brief Filtra le prenotazioni per aula.
     * @param[in] codiceAula Codice dell'aula.
     * @return Lista ordinata delle prenotazioni dell'aula.
     */
    public List<Prenotazione> filtraPerAula(String codiceAula) {
       return this.gestorePrenotazioni.filtraPerAula(codiceAula);
    }

    /**
     * @brief Filtra le prenotazioni per docente.
     * @param[in] emailDocente E-mail del docente.
     * @return Lista ordinata delle prenotazioni del docente.
     */
    public List<Prenotazione> filtraPerDocente(String emailDocente) {
        return this.gestorePrenotazioni.filtraPerDocente(emailDocente);
    }

    /**
     * @brief Cancella una singola occorrenza di prenotazione e salva l'archivio.
     * @param[in] idPrenotazione Identificativo della prenotazione da eliminare.
     * @throws ValidazioneException Se idPrenotazione è nullo o vuoto.
     * @throws ElementoNonTrovatoException Se la prenotazione non esiste.
     * @throws ArchivioIOException Se il salvataggio fallisce.
     */
    public void cancellaSingola(String idPrenotazione) throws ValidazioneException, ElementoNonTrovatoException, ArchivioIOException {
        this.gestorePrenotazioni.cancellaSingola(idPrenotazione);
        salvaArchivio();
    }

    /**
     * @brief Cancella l'occorrenza indicata e tutte le future della stessa serie ricorrente, salvando l'archivio.
     * @param[in] idPrenotazione Identificativo della prenotazione di riferimento.
     * @return Numero di occorrenze eliminate.
     * @throws ValidazioneException Se idPrenotazione è nullo/vuoto o non ricorrente.
     * @throws ElementoNonTrovatoException Se la prenotazione non esiste.
     * @throws ArchivioIOException Se il salvataggio fallisce.
     */
    public int cancellaSerieFutura(String idPrenotazione) throws ValidazioneException, ElementoNonTrovatoException, ArchivioIOException {
       int eliminate = this.gestorePrenotazioni.cancellaSerieFutura(idPrenotazione);
        salvaArchivio();
        return eliminate;
    }
}
