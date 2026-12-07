/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file Docente.java
 * @brief Specifica della classe di dominio Docente e dei vincoli sui dati anagrafici e istituzionali.
 * @author Gruppo 16
 */
package prenotazioneaule16.model;

import prenotazioneaule16.exception.ValidazioneException;

/**
 * @brief Rappresenta un docente universitario responsabile di attività didattiche.
 * @author Gruppo 16
 * @invariant getEmailIstituzionale() != null && !getEmailIstituzionale().trim().isEmpty()
 * @invariant getNome() != null && !getNome().trim().isEmpty()
 * @invariant getCognome() != null && !getCognome().trim().isEmpty()
 */
public class Docente implements Comparable<Docente> {

    /**
     * @brief Costruisce un nuovo Docente verificando le invarianti di dominio.
     * @param[in] emailIstituzionale Indirizzo e-mail istituzionale nel formato utente@dominio.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws ValidazioneException Se uno dei campi è nullo/vuoto o l'e-mail non rispetta il formato utente@dominio.
     * @pre emailIstituzionale, nome, cognome non nulli e non vuoti; emailIstituzionale nel formato utente@dominio
     * @post Inizializza il docente mantenendo le invarianti.
     */
    public Docente(String emailIstituzionale, String nome, String cognome) throws ValidazioneException {
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return E-mail istituzionale.
     */
    public String getEmailIstituzionale() {
        return null;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Nome del docente.
     */
    public String getNome() {
        return null;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Cognome del docente.
     */
    public String getCognome() {
        return null;
    }

    /**
     * @brief Aggiorna il nome del docente.
     * @param[in] nome Nuovo nome del docente.
     * @throws ValidazioneException Se il nome è nullo o vuoto.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post getNome().equals(nome.trim())
     */
    public void setNome(String nome) throws ValidazioneException {
    }

    /**
     * @brief Aggiorna il cognome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @throws ValidazioneException Se il cognome è nullo o vuoto.
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post getCognome().equals(cognome.trim())
     */
    public void setCognome(String cognome) throws ValidazioneException {
    }

    /**
     * @brief Aggiorna l'e-mail istituzionale verificando il formato utente@dominio.
     * @param[in] email Nuova e-mail istituzionale.
     * @throws ValidazioneException Se l'e-mail è nulla, vuota o non valida.
     * @pre email != null && !email.trim().isEmpty() nel formato utente@dominio
     * @post getEmailIstituzionale().equals(email.trim())
     */
    public void setEmailIstituzionale(String email) throws ValidazioneException {
    }

    /**
     * @brief Ordina i docenti alfabeticamente per cognome e poi per nome (case-insensitive).
     * @param[in] altro Altro docente da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordinamento naturale.
     * @pre altro != null
     * @post Ordina per cognome e nome case-insensitive.
     */
    @Override
    public int compareTo(Docente altro) {
        return 0;
    }

    /**
     * @brief Verifica l'uguaglianza tra due docenti confrontando l'e-mail istituzionale case-insensitive.
     * @param[in] o Oggetto da confrontare.
     * @return true se rappresentano lo stesso docente, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Calcola l'hashCode coerente con equals sull'e-mail normalizzata in minuscolo.
     * @return Codice hash del docente.
     */
    @Override
    public int hashCode() {
        return 0;
    }
}