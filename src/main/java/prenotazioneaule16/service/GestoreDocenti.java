/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file GestoreDocenti.java
 * @brief Specifica del servizio applicativo per la gestione dell'anagrafica dei docenti.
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
import prenotazioneaule16.model.Docente;

/**
 * @brief Gestisce la collezione dei docenti: operazioni CRUD, univocità e-mail istituzionale, ordinamento e ricerche.
 * @author Gruppo 16
 * @invariant Nessuna e-mail istituzionale duplicata (confronto case-insensitive).
 */
public class GestoreDocenti {
    private final Map<String, Docente> docenti;
    /**
     * @brief Costruisce un nuovo gestore dei docenti con archivio inizialmente vuoto.
     * @post getDocentiOrdinati().isEmpty()
     */
    public GestoreDocenti() {
        this.docenti= new HashMap<>();
    }

    /**
     * @brief Popola l'archivio in memoria con i docenti iniziali caricati dalla persistenza.
     * @param[in] docentiIniziali Lista dei docenti da caricare nel gestore.
     * @pre docentiIniziali != null
     * @post Contiene i docenti validi presenti in docentiIniziali.
     */
    public void inizializza(List<Docente> docentiIniziali) {
        this.docenti.clear();
        if(docentiIniziali == null){
            return;
        }
         for (Docente docente : docentiIniziali) {
            if (docente != null) {
                String chiave = normalizzaEmail(docente.getEmailIstituzionale());
                this.docenti.put(chiave, docente);
            }
         }
    }

    /**
     * @brief Inserisce un nuovo docente verificando l'univocità case-insensitive dell'e-mail istituzionale.
     * @param[in] docente Docente da inserire nell'anagrafica.
     * @throws ValidazioneException Se docente è null.
     * @throws DuplicatoException Se esiste già un docente con la stessa e-mail istituzionale.
     * @pre docente != null && !cercaPerEmail(docente.getEmailIstituzionale()).isPresent()
     * @post cercaPerEmail(docente.getEmailIstituzionale()).isPresent()
     */
    public void inserisciDocente(Docente docente) throws ValidazioneException, DuplicatoException {
         if (docente == null) {
            throw new ValidazioneException("Il docente da inserire è obbligatorio e non può essere nullo.");
        }
        String chiave = normalizzaEmail(docente.getEmailIstituzionale());
        if (this.docenti.containsKey(chiave)) {
            throw new DuplicatoException(
                    "Esiste già un docente registrato con l'e-mail istituzionale: "
                            + docente.getEmailIstituzionale());
        }
        this.docenti.put(chiave, docente);
    }

    /**
     * @brief Aggiorna i dati anagrafici e/o l'e-mail istituzionale di un docente esistente.
     * @param[in] emailOriginale E-mail istituzionale attuale del docente da modificare.
     * @param[in] docenteAggiornato Istanza di Docente con i dati aggiornati.
     * @throws ValidazioneException Se emailOriginale è nulla/vuota o docenteAggiornato è null.
     * @throws ElementoNonTrovatoException Se non esiste alcun docente con emailOriginale.
     * @throws DuplicatoException Se la nuova e-mail è già assegnata a un altro docente.
     * @pre emailOriginale != null && !emailOriginale.trim().isEmpty() && docenteAggiornato != null
     * @post Il docente risulta aggiornato preservando l'univocità delle e-mail.
     */
    public void modificaDocente(String emailOriginale, Docente docenteAggiornato) throws ValidazioneException, ElementoNonTrovatoException, DuplicatoException {
        if (emailOriginale == null || emailOriginale.trim().isEmpty()) {
            throw new ValidazioneException("L'e-mail istituzionale originale del docente è obbligatoria.");
        }
        if (docenteAggiornato == null) {
            throw new ValidazioneException("I dati aggiornati del docente non possono essere nulli.");
        }

        String chiaveOriginale = normalizzaEmail(emailOriginale);
        Docente esistente = this.docenti.get(chiaveOriginale);
        if (esistente == null) {
            throw new ElementoNonTrovatoException(
                    "Nessun docente trovato con l'e-mail istituzionale: " + emailOriginale.trim());
        }

        String chiaveNuova = normalizzaEmail(docenteAggiornato.getEmailIstituzionale());
        if (!chiaveOriginale.equals(chiaveNuova) && this.docenti.containsKey(chiaveNuova)) {
            throw new DuplicatoException(
                    "Esiste già un altro docente registrato con l'e-mail istituzionale: "
                            + docenteAggiornato.getEmailIstituzionale());
        }

        esistente.setEmailIstituzionale(docenteAggiornato.getEmailIstituzionale());
        esistente.setNome(docenteAggiornato.getNome());
        esistente.setCognome(docenteAggiornato.getCognome());

        if (!chiaveOriginale.equals(chiaveNuova)) {
            this.docenti.remove(chiaveOriginale);
            this.docenti.put(chiaveNuova, esistente);
        }
    }

    /**
     * @brief Rimuove un docente dall'anagrafica tramite la sua e-mail istituzionale.
     * @param[in] email E-mail istituzionale del docente da eliminare.
     * @throws ValidazioneException Se email è nulla o vuota.
     * @throws ElementoNonTrovatoException Se non esiste alcun docente con l'e-mail specificata.
     * @pre email != null && !email.trim().isEmpty() && cercaPerEmail(email).isPresent()
     * @post !cercaPerEmail(email).isPresent()
     */
    public void rimuoviDocente(String email) throws ValidazioneException, ElementoNonTrovatoException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidazioneException("L'e-mail istituzionale del docente da eliminare è obbligatoria.");
        }
        String chiave = normalizzaEmail(email);
        if (!this.docenti.containsKey(chiave)) {
            throw new ElementoNonTrovatoException(
                    "Nessun docente trovato con l'e-mail istituzionale: " + email.trim());
        }
        this.docenti.remove(chiave);
    }

    /**
     * @brief Restituisce tutti i docenti censiti ordinati alfabeticamente per cognome e nome.
     * @return Lista ordinata di tutti i docenti presenti.
     * @post result != null
     */
    public List<Docente> getDocentiOrdinati() {
        List<Docente> lista = new ArrayList<Docente>(this.docenti.values());
        Collections.sort(lista);
        return Collections.unmodifiableList(lista);
    }

    /**
     * @brief Ricerca i docenti il cui cognome contiene la sottostringa indicata (case-insensitive).
     * @param[in] cognome Sottostringa del cognome da cercare.
     * @return Lista ordinata dei docenti corrispondenti.
     * @post result != null
     */
    public List<Docente> cercaPerCognome(String cognome) {
        if (cognome == null || cognome.trim().isEmpty()) {
            return getDocentiOrdinati();
        }
        String filtro = cognome.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultati = new ArrayList<Docente>();
        for (Docente docente : this.docenti.values()) {
            if (docente.getCognome().toLowerCase(Locale.ROOT).contains(filtro)) {
                risultati.add(docente);
            }
        }
        Collections.sort(risultati);
        return Collections.unmodifiableList(risultati);
    }

    /**
     * @brief Ricerca un docente per e-mail istituzionale (case-insensitive).
     * @param[in] email E-mail istituzionale da cercare.
     * @return Optional contenente il docente trovato, oppure Optional.empty() se assente.
     * @post result != null
     */
    public Optional<Docente> cercaPerEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        String chiave = normalizzaEmail(email);
        return Optional.ofNullable(this.docenti.get(chiave));
    }
    private static String normalizzaEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}