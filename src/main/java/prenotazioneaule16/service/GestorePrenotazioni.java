/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file GestorePrenotazioni.java
 * @brief Specifica del servizio applicativo per la gestione dell'agenda prenotazioni, conflitti e ricorrenze.
 * @author Gruppo 16
 */
package prenotazioneaule16.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.EsitoPrenotazione;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.TipoAttivita;
import prenotazioneaule16.model.StatoEsito;

/**
 * @brief Gestisce l'agenda prenotazioni: disponibilità aule, prevenzione conflitti, algoritmo best-fit e cancellazioni.
 * @author Gruppo 16
 * @invariant Nessuna sovrapposizione oraria nella stessa data per la medesima aula o il medesimo docente.
 */
public class GestorePrenotazioni {
    public static final int DEFAULT_MAX_CONFLITTI_RICORRENZA = 3;

    private final List<Prenotazione> prenotazioni;
    private final int maxConflittiRicorrenza;

    /**
     * @brief Costruisce un nuovo gestore delle prenotazioni con soglia predefinita di 3 conflitti per ricorrenza.
     * @post getPrenotazioniOrdinate().isEmpty()
     */
    public GestorePrenotazioni() {
        this(DEFAULT_MAX_CONFLITTI_RICORRENZA);
    }
    
    public GestorePrenotazioni(int maxConflittiRicorrenza) {
        if (maxConflittiRicorrenza < 0) {
            throw new IllegalArgumentException( "La soglia massima di conflitti per ricorrenza non può essere negativa.");
        }
        this.prenotazioni = new ArrayList<Prenotazione>();
        this.maxConflittiRicorrenza = maxConflittiRicorrenza;
    }

    /**
     * @brief Popola l'agenda in memoria con le prenotazioni iniziali caricate dalla persistenza.
     * @param[in] prenotazioniIniziali Lista delle prenotazioni da caricare nel gestore.
     * @pre prenotazioniIniziali != null
     * @post Contiene le prenotazioni valide presenti in prenotazioniIniziali.
     */
    public void inizializza(List<Prenotazione> prenotazioniIniziali) {
        this.prenotazioni.clear();
        if (prenotazioniIniziali == null) {
            return;
        }
        for (Prenotazione prenotazione : prenotazioniIniziali) {
            if (prenotazione != null) {
                this.prenotazioni.add(prenotazione);
            }
        }
    }

    /**
     * @brief Individua le aule libere nella data e fascia oraria indicate che soddisfano i requisiti richiesti.
     * @param[in] aule Elenco completo delle aule censite.
     * @param[in] data Data richiesta per la prenotazione.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @param[in] capMin Capienza minima richiesta (>= 0).
     * @param[in] elettr True se sono richieste prese elettriche.
     * @param[in] hw True se sono richieste postazioni hardware.
     * @return Lista ordinata delle aule idonee e libere nella fascia oraria indicata.
     * @throws ValidazioneException Se data/orari sono nulli, oraInizio >= oraFine o capMin < 0.
     * @pre aule != null && data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine) && capMin >= 0
     * @post result != null
     */
    public List<Aula> cercaAuleDisponibili(List<Aula> aule, LocalDate data, LocalTime oraInizio,LocalTime oraFine, int capMin, boolean elettr, boolean hw) throws ValidazioneException {
        validaIntervallo(data, oraInizio, oraFine);
        if (capMin < 0) {
            throw new ValidazioneException("La capienza minima richiesta non può essere negativa.");
        }
        if (aule == null || aule.isEmpty()) {
            return Collections.emptyList();
        }

        List<Aula> disponibili = new ArrayList<Aula>();
        for (Aula aula : aule) {
            if (aula != null
                    && aula.soddisfaRequisiti(capMin, elettr, hw)
                    && !hasConflittoAula(aula, data, oraInizio, oraFine)) {
                disponibili.add(aula);
            }
        }

        Collections.sort(disponibili, new Comparator<Aula>() {
            @Override
            public int compare(Aula a1, Aula a2) {
                return a1.getCodice().compareToIgnoreCase(a2.getCodice());
            }
        });
        return Collections.unmodifiableList(disponibili);
    }

    /**
     * @brief Verifica se il docente ha già una prenotazione sovrapposta nella data e fascia oraria indicate.
     * @param[in] docente Docente da verificare.
     * @param[in] data Data da controllare.
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @return true se esiste almeno un conflitto per il docente, false altrimenti.
     * @pre docente != null && data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     */
    public boolean hasConflittoDocente(Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Objects.requireNonNull(docente, "Il docente da verificare non può essere nullo.");
        validaPrecondizioniIntervallo(data, oraInizio, oraFine);

        for (Prenotazione esistente : this.prenotazioni) {
            if (esistente.getDocente().equals(docente) && siSovrapponeIntervallo(esistente, data, oraInizio, oraFine)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Verifica se l'aula risulta già occupata nella data e fascia oraria indicate.
     * @param[in] aula Aula da verificare.
     * @param[in] data Data da controllare.
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @return true se esiste almeno una prenotazione sovrapposta sull'aula, false altrimenti.
     * @pre aula != null && data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     */
    public boolean hasConflittoAula(Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Objects.requireNonNull(aula, "L'aula da verificare non può essere nulla.");
        validaPrecondizioniIntervallo(data, oraInizio, oraFine);

        for (Prenotazione esistente : this.prenotazioni) {
            if (esistente.getAula().equals(aula) && siSovrapponeIntervallo(esistente, data, oraInizio, oraFine)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Valuta preventivamente una prenotazione singola senza modificare lo stato dell'archivio.
     * @param[in] aula Aula richiesta.
     * @param[in] docente Docente richiedente.
     * @param[in] tipo Tipologia di attività didattica.
     * @param[in] denom Denominazione dell'attività.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @param[in] tutteAule Elenco delle aule censite per l'eventuale ricerca best-fit alternativa.
     * @return Oggetto EsitoPrenotazione contenente lo stato e l'eventuale proposta alternativa.
     * @throws ValidazioneException Se i parametri obbligatori non sono validi.
     * @pre Parametri obbligatori non nulli e oraInizio.isBefore(oraFine)
     * @post result != null e l'archivio prenotazioni in memoria resta invariato.
     */
    public EsitoPrenotazione valutaPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo, String denom, LocalDate data, LocalTime oraInizio, LocalTime oraFine, List<Aula> tutteAule) throws ValidazioneException {
        validaCampiComuni(aula, docente, tipo, denom);
        validaIntervallo(data, oraInizio, oraFine);

        if (hasConflittoDocente(docente, data, oraInizio, oraFine)) {
            List<LocalDate> dateConflitto = Collections.singletonList(data);
            String messaggio = "Conflitto sul docente " + docente.getCognome() + " " + docente.getNome() + ": risulta già impegnato in data " + data + " nella fascia " + oraInizio + "-" + oraFine + ".";
            return new EsitoPrenotazione(
                    StatoEsito.CONFLITTO_DOCENTE, Collections.<Prenotazione>emptyList(), dateConflitto, messaggio);
        }

        if (!hasConflittoAula(aula, data, oraInizio, oraFine)) {
            Prenotazione proposta = new Prenotazione(generaIdUnivoco(), aula, docente, tipo, denom, data, oraInizio, oraFine);
            List<Prenotazione> proposte = Collections.singletonList(proposta);
            String messaggio = "Aula " + aula.getCodice() + " disponibile in data " + data + " (" + oraInizio + "-" + oraFine + ").";
            return new EsitoPrenotazione(StatoEsito.OK, proposte, Collections.<LocalDate>emptyList(), messaggio);
        }

        Aula alternativa = trovaMiglioreAlternativaSingola(aula, data, oraInizio, oraFine, tutteAule);
        List<LocalDate> dateConflitto = Collections.singletonList(data);
        if (alternativa != null) {
            Prenotazione propostaAlt = new Prenotazione(generaIdUnivoco(), alternativa, docente, tipo, denom, data, oraInizio, oraFine);
            List<Prenotazione> proposte = Collections.singletonList(propostaAlt);
            String messaggio = "L'aula richiesta " + aula.getCodice() + " è occupata in data " + data + " (" + oraInizio + "-" + oraFine + "). Aula alternativa proposta: " + descriviAula(alternativa) + ".";
            return new EsitoPrenotazione(StatoEsito.ALTERNATIVA_PROPOSTA, proposte, dateConflitto, messaggio);
        }

        String messaggio = "L'aula richiesta " + aula.getCodice() + " è occupata in data " + data + " (" + oraInizio + "-" + oraFine + ") e non è disponibile alcuna aula alternativa idonea. " + "Selezionare una nuova fascia oraria o ridurne la durata.";
        return new EsitoPrenotazione(StatoEsito.NESSUNA_ALTERNATIVA, Collections.<Prenotazione>emptyList(), dateConflitto, messaggio);
    }

    /**
     * @brief Valuta preventivamente una prenotazione ricorrente multi-giorno applicando l'algoritmo best-fit.
     * @param[in] aula Aula principale richiesta.
     * @param[in] docente Docente richiedente.
     * @param[in] tipo Tipologia di attività didattica.
     * @param[in] denom Denominazione dell'attività.
     * @param[in] dataInizio Data di inizio della serie ricorrente.
     * @param[in] dataFine Data di fine della serie ricorrente.
     * @param[in] giorni Insieme non vuoto dei giorni della settimana selezionati.
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @param[in] tutteAule Elenco delle aule censite per eventuali sostituzioni.
     * @return Oggetto EsitoPrenotazione con esito (OK, CONFLITTO_DOCENTE, ALTERNATIVA_PROPOSTA o NESSUNA_ALTERNATIVA).
     * @throws ValidazioneException Se i parametri obbligatori o l'intervallo date/orari non sono validi.
     * @pre Parametri obbligatori non nulli, !giorni.isEmpty(), !dataFine.isBefore(dataInizio), oraInizio.isBefore(oraFine)
     * @post result != null e l'archivio prenotazioni in memoria resta invariato.
     */
    public EsitoPrenotazione valutaPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo, String denom, LocalDate dataInizio, LocalDate dataFine, Set<DayOfWeek> giorni, LocalTime oraInizio, LocalTime oraFine, List<Aula> tutteAule) throws ValidazioneException {
        validaCampiComuni(aula, docente, tipo, denom);
        validaIntervallo(dataInizio, oraInizio, oraFine);
        if (dataFine == null) {
            throw new ValidazioneException("La data di fine ricorrenza è obbligatoria.");
        }
        if (dataFine.isBefore(dataInizio)) {
            throw new ValidazioneException("La data di fine ricorrenza non può essere precedente alla data di inizio.");
        }
        if (giorni == null || giorni.isEmpty()) {
            throw new ValidazioneException("Selezionare almeno un giorno della settimana per la ricorrenza.");
        }

        List<LocalDate> dateOccorrenze = generaDateRicorrenza(dataInizio, dataFine, giorni);
        if (dateOccorrenze.isEmpty()) {
            throw new ValidazioneException("Nessuna data compresa tra " + dataInizio + " e " + dataFine + " corrisponde ai giorni della settimana selezionati.");
        }

        // 1. Controllo preventivo sul docente su tutte le occorrenze (bloccante, nessuna alternativa ammessa)
        List<LocalDate> conflittiDocente = new ArrayList<LocalDate>();
        for (LocalDate data : dateOccorrenze) {
            if (hasConflittoDocente(docente, data, oraInizio, oraFine)) {
                conflittiDocente.add(data);
            }
        }
        if (!conflittiDocente.isEmpty()) {
            String messaggio = "Conflitto sul docente " + docente.getCognome() + " " + docente.getNome() + " nella fascia " + oraInizio + "-" + oraFine + " nelle seguenti date: " + formattaDate(conflittiDocente) + ".";
            return new EsitoPrenotazione(StatoEsito.CONFLITTO_DOCENTE, Collections.<Prenotazione>emptyList(), conflittiDocente, messaggio);
        }

        // 2. Conteggio conflitti sull'aula richiesta
        List<LocalDate> conflittiAulaRichiesta = trovaDateInConflittoAula(aula, dateOccorrenze, oraInizio, oraFine);
        String idSerie = generaIdUnivoco();

        // Caso A: nessun conflitto sull'aula richiesta (c == 0)
        if (conflittiAulaRichiesta.isEmpty()) {
            List<Prenotazione> proposte = new ArrayList<Prenotazione>();
            for (LocalDate data : dateOccorrenze) {
                proposte.add(new Prenotazione(generaIdUnivoco(), aula, docente, tipo, denom, data, oraInizio, oraFine, idSerie, giorni, dataFine));
            }
            String messaggio = "Tutte le " + proposte.size() + " occorrenze risultano disponibili sull'aula " + aula.getCodice() + ".";
            return new EsitoPrenotazione(StatoEsito.OK, proposte, Collections.<LocalDate>emptyList(), messaggio);
        }

        // Caso B: conflitti entro la soglia (1 <= c <= maxConflittiRicorrenza) -> sostituzioni puntuali
        if (conflittiAulaRichiesta.size() <= this.maxConflittiRicorrenza) {
            List<Prenotazione> proposte = costruisciSerieConSostituzioniPuntuali( aula, aula, docente, tipo, denom, dateOccorrenze, conflittiAulaRichiesta, giorni, dataFine, oraInizio, oraFine, idSerie, tutteAule);
            if (proposte != null) {
                String dettaglio = costruisciRiepilogoSostituzioniPuntuali(aula, proposte, conflittiAulaRichiesta);
                return new EsitoPrenotazione(StatoEsito.ALTERNATIVA_PROPOSTA, proposte, conflittiAulaRichiesta, dettaglio);
            }
            String messaggio = "L'aula " + aula.getCodice() + " presenta " + conflittiAulaRichiesta.size() + " conflitti (" + formattaDate(conflittiAulaRichiesta) + "), ma non è disponibile alcuna aula alternativa idonea per tutte le date occupate. " + "Selezionare una nuova fascia oraria o ridurne la durata.";
            return new EsitoPrenotazione(StatoEsito.NESSUNA_ALTERNATIVA, Collections.<Prenotazione>emptyList(),conflittiAulaRichiesta, messaggio);
        }

        // Caso C: conflitti superiori alla soglia (c > maxConflittiRicorrenza) -> nuova aula best-fit per l'intera serie
        List<Aula> candidateSerie = trovaAuleIdoneeOrdinateBestFit(aula, tutteAule);
        for (Aula aulaAlternativaSerie : candidateSerie) {
            if (aulaAlternativaSerie.equals(aula)) {
                continue;
            }
            List<LocalDate> conflittiResidui = trovaDateInConflittoAula(aulaAlternativaSerie, dateOccorrenze, oraInizio, oraFine);
            if (conflittiResidui.size() <= this.maxConflittiRicorrenza) {
                List<Prenotazione> proposte = costruisciSerieConSostituzioniPuntuali(aulaAlternativaSerie, aula, docente, tipo, denom, dateOccorrenze, conflittiResidui, giorni, dataFine, oraInizio, oraFine, idSerie, tutteAule);
                if (proposte != null) {
                    String dettaglio = costruisciRiepilogoCambioSerie(aula, aulaAlternativaSerie, conflittiAulaRichiesta, proposte, conflittiResidui);
                    return new EsitoPrenotazione(StatoEsito.ALTERNATIVA_PROPOSTA, proposte, conflittiAulaRichiesta, dettaglio);
                }
            }
        }

        String messaggio = "L'aula richiesta " + aula.getCodice() + " supera la soglia di " + this.maxConflittiRicorrenza + " conflitti (" + conflittiAulaRichiesta.size() + " date occupate) e nessuna aula alternativa idonea soddisfa i vincoli per la serie ricorrente. " + "Selezionare una nuova fascia oraria o ridurne la durata.";
        return new EsitoPrenotazione(StatoEsito.NESSUNA_ALTERNATIVA, Collections.<Prenotazione>emptyList(), conflittiAulaRichiesta, messaggio);
    }

    /**
     * @brief Registra atomicamente in memoria un elenco di prenotazioni validate e prive di conflitti.
     * @param[in] nuove Lista delle prenotazioni da registrare nell'agenda.
     * @throws ValidazioneException Se nuove è nulla, vuota o contiene conflitti sopravvenuti.
     * @pre nuove != null && !nuove.isEmpty()
     * @post Tutte le prenotazioni in nuove sono presenti nell'agenda in memoria.
     */
    public void registraPrenotazioni(List<Prenotazione> nuove) throws ValidazioneException {
        if (nuove == null || nuove.isEmpty()) {
            throw new ValidazioneException("Non ci sono prenotazioni da registrare.");
        }

        // Controllo integrità e assenza conflitti contro l'archivio esistente e tra le nuove occorrenze
        for (int i = 0; i < nuove.size(); i++) {
            Prenotazione candidata = nuove.get(i);
            if (candidata == null) {
                throw new ValidazioneException("La lista delle prenotazioni da registrare contiene un elemento nullo.");
            }

            for (Prenotazione esistente : this.prenotazioni) {
                if (esistente.getIdPrenotazione().equals(candidata.getIdPrenotazione())) {
                    throw new ValidazioneException("Identificativo prenotazione già presente in archivio: " + candidata.getIdPrenotazione());
                }
                if (esistente.siSovrapponeA(candidata)) {
                    if (esistente.getDocente().equals(candidata.getDocente())) {
                        throw new ValidazioneException("Conflitto sul docente " + candidata.getDocente().getCognome() + " in data " + candidata.getData() + " (" + candidata.getOraInizio() + "-" + candidata.getOraFine() + ").");
                    }
                    if (esistente.getAula().equals(candidata.getAula())) {
                        throw new ValidazioneException("Conflitto sull'aula " + candidata.getAula().getCodice() + " in data " + candidata.getData() + " (" + candidata.getOraInizio() + "-" + candidata.getOraFine() + ").");
                    }
                }
            }

            for (int j = i + 1; j < nuove.size(); j++) {
                Prenotazione altraNuova = nuove.get(j);
                if (altraNuova == null) {
                    throw new ValidazioneException("La lista delle prenotazioni da registrare contiene un elemento nullo.");
                }
                if (candidata.getIdPrenotazione().equals(altraNuova.getIdPrenotazione())) {
                    throw new ValidazioneException("Identificativo prenotazione duplicato nella richiesta: " + candidata.getIdPrenotazione());
                }
                if (candidata.siSovrapponeA(altraNuova) && (candidata.getAula().equals(altraNuova.getAula()) || candidata.getDocente().equals(altraNuova.getDocente()))) {
                    throw new ValidazioneException("Sovrapposizione interna rilevata nella lista di prenotazioni in data " + candidata.getData() + ".");
                }
            }
        }

        this.prenotazioni.addAll(nuove);
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinati cronologicamente per data e ora di inizio.
     * @return Lista ordinata di tutte le prenotazioni.
     * @post result != null
     */
    public List<Prenotazione> getPrenotazioniOrdinate() {
        List<Prenotazione> copia = new ArrayList<Prenotazione>(this.prenotazioni);
        Collections.sort(copia);
        return Collections.unmodifiableList(copia);
    }

    /**
     * @brief Filtra le prenotazioni associate a una specifica aula mantenendo l'ordinamento cronologico.
     * @param[in] codiceAula Codice dell'aula da filtrare.
     * @return Lista ordinata delle prenotazioni dell'aula indicata.
     * @post result != null
     */
    public List<Prenotazione> filtraPerAula(String codiceAula) {
        if (codiceAula == null || codiceAula.trim().isEmpty()) {
            return getPrenotazioniOrdinate();
        }
        String codicePulito = codiceAula.trim();
        List<Prenotazione> risultati = new ArrayList<Prenotazione>();
        for (Prenotazione prenotazione : this.prenotazioni) {
            if (prenotazione.getAula().getCodice().equalsIgnoreCase(codicePulito)) {
                risultati.add(prenotazione);
            }
        }
        Collections.sort(risultati);
        return Collections.unmodifiableList(risultati);
    }

    /**
     * @brief Filtra le prenotazioni associate a un determinato docente mantenendo l'ordinamento cronologico.
     * @param[in] emailDocente E-mail istituzionale del docente da filtrare.
     * @return Lista ordinata delle prenotazioni del docente indicato.
     * @post result != null
     */
    public List<Prenotazione> filtraPerDocente(String emailDocente) {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            return getPrenotazioniOrdinate();
        }
        String emailPulita = emailDocente.trim();
        List<Prenotazione> risultati = new ArrayList<Prenotazione>();
        for (Prenotazione prenotazione : this.prenotazioni) {
            if (prenotazione.getDocente().getEmailIstituzionale().equalsIgnoreCase(emailPulita)) {
                risultati.add(prenotazione);
            }
        }
        Collections.sort(risultati);
        return Collections.unmodifiableList(risultati);
    }

    /**
     * @brief Elimina una singola occorrenza di prenotazione tramite il suo identificativo.
     * @param[in] idPrenotazione Identificativo univoco della prenotazione da rimuovere.
     * @throws ValidazioneException Se idPrenotazione è nullo o vuoto.
     * @throws ElementoNonTrovatoException Se non esiste alcuna prenotazione con l'id indicato.
     * @pre idPrenotazione != null && !idPrenotazione.trim().isEmpty()
     * @post La prenotazione con idPrenotazione non è più presente in agenda.
     */
    public void cancellaSingola(String idPrenotazione) throws ValidazioneException, ElementoNonTrovatoException {
    if (idPrenotazione == null || idPrenotazione.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della prenotazione da eliminare è obbligatorio.");
        }
        String idPulito = idPrenotazione.trim();
        Iterator<Prenotazione> it = this.prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione corrente = it.next();
            if (corrente.getIdPrenotazione().equals(idPulito)) {
                it.remove();
                return;
            }
        }
        throw new ElementoNonTrovatoException("Nessuna prenotazione trovata con identificativo: " + idPulito);
    }

    /**
     * @brief Elimina l'occorrenza indicata e tutte le occorrenze future appartenenti alla stessa serie ricorrente.
     * @param[in] idPrenotazione Identificativo dell'occorrenza di riferimento della serie.
     * @return Numero complessivo di prenotazioni eliminate.
     * @throws ValidazioneException Se idPrenotazione è nullo/vuoto o la prenotazione non appartiene a una serie.
     * @throws ElementoNonTrovatoException Se non esiste alcuna prenotazione con l'id indicato.
     * @pre idPrenotazione != null && !idPrenotazione.trim().isEmpty()
     * @post result >= 1 e tutte le occorrenze con stesso idSerie e data >= data(P) sono rimosse.
     */
    public int cancellaSerieFutura(String idPrenotazione) throws ValidazioneException, ElementoNonTrovatoException {
        if (idPrenotazione == null || idPrenotazione.trim().isEmpty()) {
            throw new ValidazioneException("L'identificativo della prenotazione è obbligatorio.");
        }
        String idPulito = idPrenotazione.trim();
        Prenotazione selezionata = trovaPerId(idPulito);
        if (selezionata == null) {
            throw new ElementoNonTrovatoException("Nessuna prenotazione trovata con identificativo: " + idPulito);
        }
        if (!selezionata.isRicorrente()) {
            throw new ValidazioneException("La prenotazione selezionata non appartiene a una serie ricorrente.");
        }

        String idSerieTarget = selezionata.getIdSerie();
        LocalDate dataSoglia = selezionata.getData();
        int rimosse = 0;

        Iterator<Prenotazione> it = this.prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione corrente = it.next();
            if (corrente.isRicorrente() && idSerieTarget.equals(corrente.getIdSerie()) && !corrente.getData().isBefore(dataSoglia)) {
                it.remove();
                rimosse++;
            }
        }
        return rimosse;
    }

    /**
     * @brief Conta il numero di prenotazioni associate a una specifica aula.
     * @param[in] codiceAula Codice dell'aula.
     * @return Numero di prenotazioni collegate all'aula.
     * @post result >= 0
     */
    public int contaCollegateAula(String codiceAula) {
        if (codiceAula == null || codiceAula.trim().isEmpty()) {
            return 0;
        }
        String codicePulito = codiceAula.trim();
        int conteggio = 0;
        for (Prenotazione prenotazione : this.prenotazioni) {
            if (prenotazione.getAula().getCodice().equalsIgnoreCase(codicePulito)) {
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * @brief Rimuove tutte le prenotazioni collegate a una specifica aula (eliminazione a cascata).
     * @param[in] codiceAula Codice dell'aula.
     * @return Numero di prenotazioni rimosse.
     * @post result >= 0 && contaCollegateAula(codiceAula) == 0
     */
    public int rimuoviCollegateAula(String codiceAula) {
        if (codiceAula == null || codiceAula.trim().isEmpty()) {
            return 0;
        }
        String codicePulito = codiceAula.trim();
        int rimosse = 0;
        Iterator<Prenotazione> it = this.prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione corrente = it.next();
            if (corrente.getAula().getCodice().equalsIgnoreCase(codicePulito)) {
                it.remove();
                rimosse++;
            }
        }
        return rimosse;
    }

    /**
     * @brief Conta il numero di prenotazioni associate a un determinato docente.
     * @param[in] email E-mail istituzionale del docente.
     * @return Numero di prenotazioni collegate al docente.
     * @post result >= 0
     */
    public int contaCollegateDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            return 0;
        }
        String emailPulita = email.trim();
        int conteggio = 0;
        for (Prenotazione prenotazione : this.prenotazioni) {
            if (prenotazione.getDocente().getEmailIstituzionale().equalsIgnoreCase(emailPulita)) {
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * @brief Rimuove tutte le prenotazioni collegate a un determinato docente (eliminazione a cascata).
     * @param[in] email E-mail istituzionale del docente.
     * @return Numero di prenotazioni rimosse.
     * @post result >= 0 && contaCollegateDocente(email) == 0
     */
    public int rimuoviCollegateDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            return 0;
        }
        String emailPulita = email.trim();
        int rimosse = 0;
        Iterator<Prenotazione> it = this.prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione corrente = it.next();
            if (corrente.getDocente().getEmailIstituzionale().equalsIgnoreCase(emailPulita)) {
                it.remove();
                rimosse++;
            }
        }
        return rimosse;
    }
    
    private Prenotazione trovaPerId(String idPrenotazione) {
        for (Prenotazione prenotazione : this.prenotazioni) {
            if (prenotazione.getIdPrenotazione().equals(idPrenotazione)) {
                return prenotazione;
            }
        }
        return null;
    }

    private boolean siSovrapponeIntervallo(Prenotazione esistente, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        return esistente.getData().equals(data)
                && oraInizio.isBefore(esistente.getOraFine())
                && oraFine.isAfter(esistente.getOraInizio());
    }

    private List<LocalDate> trovaDateInConflittoAula(Aula aula, List<LocalDate> dateOccorrenze, LocalTime oraInizio, LocalTime oraFine) {
        List<LocalDate> conflitti = new ArrayList<LocalDate>();
        for (LocalDate data : dateOccorrenze) {
            if (hasConflittoAula(aula, data, oraInizio, oraFine)) {
                conflitti.add(data);
            }
        }
        return conflitti;
    }

    private List<Aula> trovaAuleIdoneeOrdinateBestFit(Aula aulaRiferimento, List<Aula> tutteAule) {
        List<Aula> idonee = new ArrayList<Aula>();
        if (tutteAule == null) {
            return idonee;
        }
        int capienzaRichiesta = aulaRiferimento.getCapienza();
        boolean richiedeElettr = aulaRiferimento.isElettrificata();
        boolean richiedeHw = aulaRiferimento.isPostazioniHardware();

        for (Aula candidata : tutteAule) {
            if (candidata != null && candidata.soddisfaRequisiti(capienzaRichiesta, richiedeElettr, richiedeHw)) {
                idonee.add(candidata);
            }
        }
        Collections.sort(idonee);
        return idonee;
    }

    private Aula trovaMiglioreAlternativaSingola(Aula aulaRiferimento, LocalDate data, LocalTime oraInizio, LocalTime oraFine, List<Aula> tutteAule) {
        List<Aula> idonee = trovaAuleIdoneeOrdinateBestFit(aulaRiferimento, tutteAule);
        for (Aula candidata : idonee) {
            if (!hasConflittoAula(candidata, data, oraInizio, oraFine)) {
                return candidata;
            }
        }
        return null;
    }

    private List<Prenotazione> costruisciSerieConSostituzioniPuntuali(Aula aulaBase, Aula aulaRiferimentoRequisiti, Docente docente, TipoAttivita tipo, String denom, List<LocalDate> dateOccorrenze, List<LocalDate> dateConflittoBase, Set<DayOfWeek> giorni, LocalDate dataFine, LocalTime oraInizio, LocalTime oraFine, String idSerie, List<Aula> tutteAule) throws ValidazioneException {
        List<Prenotazione> proposte = new ArrayList<Prenotazione>();
        for (LocalDate data : dateOccorrenze) {
            Aula aulaAssegnata;
            if (dateConflittoBase.contains(data)) {
                aulaAssegnata = trovaMiglioreAlternativaSingola(aulaRiferimentoRequisiti, data, oraInizio, oraFine, tutteAule);
                if (aulaAssegnata == null) {
                    return null;
                }
            } else {
                aulaAssegnata = aulaBase;
            }
            proposte.add(new Prenotazione(generaIdUnivoco(), aulaAssegnata, docente, tipo, denom, data, oraInizio, oraFine, idSerie, giorni, dataFine));
        }
        return proposte;
    }

    private static List<LocalDate> generaDateRicorrenza(LocalDate dataInizio, LocalDate dataFine, Set<DayOfWeek> giorni) {
        List<LocalDate> date = new ArrayList<LocalDate>();
        LocalDate corrente = dataInizio;
        while (!corrente.isAfter(dataFine)) {
            if (giorni.contains(corrente.getDayOfWeek())) {
                date.add(corrente);
            }
            corrente = corrente.plusDays(1);
        }
        return date;
    }

    private static void validaCampiComuni(Aula aula, Docente docente, TipoAttivita tipo, String denom) throws ValidazioneException {
        if (aula == null) {
            throw new ValidazioneException("L'aula della prenotazione è obbligatoria.");
        }
        if (docente == null) {
            throw new ValidazioneException("Il docente responsabile è obbligatorio.");
        }
        if (tipo == null) {
            throw new ValidazioneException("Il tipo di attività è obbligatorio.");
        }
        if (denom == null || denom.trim().isEmpty()) {
            throw new ValidazioneException("La denominazione dell'attività è obbligatoria e non può essere vuota.");
        }
    }

    private static void validaIntervallo(LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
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

    private static void validaPrecondizioniIntervallo(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Objects.requireNonNull(data, "La data non può essere nulla.");
        Objects.requireNonNull(oraInizio, "L'ora di inizio non può essere nulla.");
        Objects.requireNonNull(oraFine, "L'ora di fine non può essere nulla.");
        if (!oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException(
                    "L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }
    }

    private static String generaIdUnivoco() {
        return UUID.randomUUID().toString();
    }

    private static String descriviAula(Aula aula) {
        String testoElettr;
        if (aula.isElettrificata()) {
            testoElettr = "Sì";
        } else {
            testoElettr = "No";
        }
        String testoHw;
        if (aula.isPostazioniHardware()) {
            testoHw = "Sì";
        } else {
            testoHw = "No";
        }
        return aula.getCodice() + " - " + aula.getNome() + " (" + aula.getEdificio() + ", Capienza: " + aula.getCapienza() + ", Elettrificata: " + testoElettr + ", Postazioni HW: " + testoHw + ")";
    }

    private static String formattaDate(List<LocalDate> date) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < date.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(date.get(i));
        }
        return sb.toString();
    }

    private static String costruisciRiepilogoSostituzioniPuntuali(Aula aulaRichiesta, List<Prenotazione> proposte, List<LocalDate> dateSostituite) {
        StringBuilder sb = new StringBuilder();
        sb.append("L'aula richiesta ").append(aulaRichiesta.getCodice()).append(" è occupata in ").append(dateSostituite.size()).append(" occorrenze. Sostituzioni puntuali proposte: ");
        boolean prima = true;
        for (Prenotazione p : proposte) {
            if (dateSostituite.contains(p.getData())) {
                if (!prima) {
                    sb.append("; ");
                }
                sb.append(p.getData()).append(" -> ").append(descriviAula(p.getAula()));
                prima = false;
            }
        }
        sb.append(".");
        return sb.toString();
    }

    private static String costruisciRiepilogoCambioSerie(Aula aulaRichiesta, Aula aulaAlternativaSerie, List<LocalDate> conflittiRichiesta, List<Prenotazione> proposte, List<LocalDate> conflittiResidui) {
        StringBuilder sb = new StringBuilder();
        sb.append("L'aula richiesta ").append(aulaRichiesta.getCodice()).append(" presenta ").append(conflittiRichiesta.size()).append(" conflitti (oltre la soglia consentita). Nuova aula proposta per la serie: ").append(descriviAula(aulaAlternativaSerie)).append(".");
        if (!conflittiResidui.isEmpty()) {
            sb.append(" Sostituzioni puntuali residue: ");
            boolean prima = true;
            for (Prenotazione p : proposte) {
                if (conflittiResidui.contains(p.getData())) {
                    if (!prima) {
                        sb.append("; ");
                    }
                    sb.append(p.getData()).append(" -> ").append(descriviAula(p.getAula()));
                    prima = false;
                }
            }
            sb.append(".");
        }
        return sb.toString();
    }
    
}
