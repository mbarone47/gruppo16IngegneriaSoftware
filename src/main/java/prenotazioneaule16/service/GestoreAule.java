/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file GestoreAule.java
 * @brief Specifica del servizio applicativo per la gestione dell'anagrafica delle aule.
 * @author Gruppo 16
 */
package prenotazioneaule16.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import prenotazioneaule16.exception.DuplicatoException;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.Aula;

/**
 * @brief Gestisce la collezione delle aule: operazioni CRUD, validazione univocità codice e ricerche filtrate.
 * @author Gruppo 16
 * @invariant Nessun codice aula duplicato (confronto case-insensitive).
 */
public class GestoreAule {
    private Map<String, Aula> aule;   
    /**
     * @brief Costruisce un nuovo gestore delle aule con archivio inizialmente vuoto.
     * @post getTutteAule().isEmpty()
     */
    public GestoreAule() {
        this.aule = new HashMap<>();
    }

    
    /**
     * @brief Popola l'archivio in memoria con le aule iniziali caricate dalla persistenza.
     * @param[in] auleIniziali Lista delle aule da caricare nel gestore.
     * @pre auleIniziali != null
     * @post Contiene le aule valide presenti in auleIniziali.
     */
    public void inizializza(List<Aula> auleIniziali) {
        this.aule.clear();
        if (auleIniziali == null) {
            return;
        }
        for (Aula aula : auleIniziali) {
            if (aula != null && aula.getCodice() != null && !aula.getCodice().trim().isEmpty()) {
                this.aule.put(normalizzaCodice(aula.getCodice()), aula);
            }
        }
    }

    /**
     * @brief Inserisce una nuova aula verificando l'univocità case-insensitive del codice.
     * @param[in] aula Aula da inserire nell'anagrafica.
     * @throws ValidazioneException Se aula è null.
     * @throws DuplicatoException Se esiste già un'aula con lo stesso codice.
     * @pre aula != null && !cercaPerCodice(aula.getCodice()).isPresent()
     * @post cercaPerCodice(aula.getCodice()).isPresent()
     */
    public void inserisciAula(Aula aula) throws ValidazioneException, DuplicatoException {
        if (aula == null) {
            throw new ValidazioneException("L'aula da inserire non può essere null.");
        }
        if (aula.getCodice() == null || aula.getCodice().trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula non può essere vuoto.");
        }
        String chiave = normalizzaCodice(aula.getCodice());
        if (this.aule.containsKey(chiave)) {
            throw new DuplicatoException("Esiste già un'aula con codice '" + aula.getCodice() + "'.");
        }
        this.aule.put(chiave, aula);
    }

    /**
     * @brief Aggiorna i dati di un'aula esistente individuata tramite il suo codice immutabile.
     * @param[in] aulaAggiornata Istanza di Aula con i nuovi dati aggiornati.
     * @throws ValidazioneException Se aulaAggiornata è null.
     * @throws ElementoNonTrovatoException Se non esiste alcuna aula con il codice indicato.
     * @pre aulaAggiornata != null && cercaPerCodice(aulaAggiornata.getCodice()).isPresent()
     * @post L'aula associata al codice risulta aggiornata con i nuovi valori.
     */
    public void modificaAula(Aula aulaAggiornata) throws ValidazioneException, ElementoNonTrovatoException {
        if (aulaAggiornata == null) {
            throw new ValidazioneException("L'aula aggiornata non può essere null.");
        }
        if (aulaAggiornata.getCodice() == null || aulaAggiornata.getCodice().trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula non può essere vuoto.");
        }
        String chiave = normalizzaCodice(aulaAggiornata.getCodice());
        if (!this.aule.containsKey(chiave)) {
            throw new ElementoNonTrovatoException("Nessuna aula trovata con codice '" + aulaAggiornata.getCodice() + "'.");
        }
        this.aule.put(chiave, aulaAggiornata);
    }

    /**
     * @brief Rimuove un'aula dall'anagrafica tramite il suo codice identificativo.
     * @param[in] codice Codice univoco dell'aula da eliminare.
     * @throws ValidazioneException Se codice è nullo o vuoto.
     * @throws ElementoNonTrovatoException Se non esiste alcuna aula con il codice specificato.
     * @pre codice != null && !codice.trim().isEmpty() && cercaPerCodice(codice).isPresent()
     * @post !cercaPerCodice(codice).isPresent()
     */
    public void rimuoviAula(String codice) throws ValidazioneException, ElementoNonTrovatoException {
        if (codice == null || codice.trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula da rimuovere non può essere vuoto.");
        }
        String chiave = normalizzaCodice(codice);
        if (this.aule.remove(chiave) == null) {
            throw new ElementoNonTrovatoException("Nessuna aula trovata con codice '" + codice + "'.");
        }
    }

    /**
     * @brief Restituisce tutte le aule censite ordinate secondo l'ordinamento naturale di Aula.
     * @return Lista ordinata di tutte le aule presenti.
     * @post result != null
     */
    public List<Aula> getTutteAule() {
       List<Aula> risultato = new ArrayList<>(this.aule.values());
        Collections.sort(risultato);
        return risultato;
    }

    /**
     * @brief Ricerca un'aula per codice identificativo (case-insensitive).
     * @param[in] codice Codice dell'aula da cercare.
     * @return Optional contenente l'aula trovata, oppure Optional.empty() se assente.
     * @post result != null
     */
    public Optional<Aula> cercaPerCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.aule.get(normalizzaCodice(codice)));
       
    }

    /**
     * @brief Ricerca le aule che soddisfano contemporaneamente i criteri opzionali specificati.
     * @param[in] codice Filtro sottostringa sul codice aula (opzionale, null o vuoto per ignorare).
     * @param[in] nome Filtro sottostringa sul nome aula (opzionale, null o vuoto per ignorare).
     * @param[in] capienzaMin Capienza minima richiesta (opzionale, null per ignorare).
     * @param[in] elettrificata Filtro presenza prese elettriche (opzionale, null per ignorare).
     * @param[in] postazioniHw Filtro presenza postazioni hardware (opzionale, null per ignorare).
     * @return Lista ordinata delle aule compatibili con tutti i filtri attivi.
     * @post result != null
     */
    public List<Aula> cercaAule(String codice, String nome, Integer capienzaMin,
                                Boolean elettrificata, Boolean postazioniHw) {
       String filtroCodice = (codice != null && !codice.trim().isEmpty()) ? codice.trim().toLowerCase(Locale.ROOT) : null;
        String filtroNome = (nome != null && !nome.trim().isEmpty()) ? nome.trim().toLowerCase(Locale.ROOT) : null;
        int minCap = (capienzaMin != null && capienzaMin > 0) ? capienzaMin : 0;
        boolean reqElettr = Boolean.TRUE.equals(elettrificata);
        boolean reqHw = Boolean.TRUE.equals(postazioniHw);

        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : this.aule.values()) {
            if (filtroCodice != null && !aula.getCodice().toLowerCase(Locale.ROOT).contains(filtroCodice)) {
                continue;
            }
            if (filtroNome != null && !aula.getNome().toLowerCase(Locale.ROOT).contains(filtroNome)) {
                continue;
            }
            if (!aula.soddisfaRequisiti(minCap, reqElettr, reqHw)) {
                continue;
            }
            risultato.add(aula);
        }

        Collections.sort(risultato);
        return risultato;
    }




     private String normalizzaCodice(String codice) {
        return codice.trim().toUpperCase(Locale.ROOT);
    }
   
}