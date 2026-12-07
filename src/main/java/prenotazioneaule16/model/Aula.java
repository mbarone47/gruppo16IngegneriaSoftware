

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file Aula.java
 * @brief Specifica della classe di dominio Aula e dei relativi vincoli di compatibilità.
 * @author Gruppo 16
 */
package prenotazioneaule16.model;

import prenotazioneaule16.exception.ValidazioneException;

/**
 * @brief Rappresenta un'aula universitaria e verifica la compatibilità con criteri di ricerca e sostituzione.
 * @author Gruppo 16
 * @invariant getCodice() != null && !getCodice().trim().isEmpty()
 * @invariant getNome() != null && !getNome().trim().isEmpty()
 * @invariant getEdificio() != null && !getEdificio().trim().isEmpty()
 * @invariant getCapienza() > 0
 */
public class Aula implements Comparable<Aula> {

    /**
     * @brief Costruisce una nuova Aula verificando le invarianti di dominio.
     * @param[in] codice Codice identificativo univoco e immutabile dell'aula.
     * @param[in] nome Nome descrittivo dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Numero massimo di posti disponibili.
     * @param[in] elettrificata Indica se i posti sono dotati di prese elettriche.
     * @param[in] postazioniHardware Indica se l'aula dispone di postazioni PC/hardware.
     * @throws ValidazioneException Se codice, nome o edificio sono nulli/vuoti oppure capienza <= 0.
     * @pre codice != null && !codice.trim().isEmpty() && nome != null && !nome.trim().isEmpty() && edificio != null && !edificio.trim().isEmpty() && capienza > 0
     * @post Inizializza l'aula mantenendo l'immutabilità del codice.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza,
                boolean elettrificata, boolean postazioniHardware) throws ValidazioneException {
    }

    /**
     * @brief Verifica se l'aula soddisfa i requisiti minimi richiesti.
     * @param[in] capienzaMin Capienza minima richiesta (>= 0).
     * @param[in] richiedeElettr True se sono richieste prese elettriche.
     * @param[in] richiedeHw True se sono richieste postazioni hardware.
     * @return true se l'aula rispetta tutti i criteri, false altrimenti.
     * @pre capienzaMin >= 0
     * @post result == (getCapienza() >= capienzaMin && (!richiedeElettr || isElettrificata()) && (!richiedeHw || isPostazioniHardware()))
     */
    public boolean soddisfaRequisiti(int capienzaMin, boolean richiedeElettr, boolean richiedeHw) {
        return false;
    }

    /**
     * @brief Restituisce il codice univoco dell'aula.
     * @return Codice dell'aula.
     */
    public String getCodice() {
        return null;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return null;
    }

    /**
     * @brief Restituisce l'edificio dell'aula.
     * @return Edificio dell'aula.
     */
    public String getEdificio() {
        return null;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Piano dell'aula.
     */
    public int getPiano() {
        return 0;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Numero di posti dell'aula.
     */
    public int getCapienza() {
        return 0;
    }

    /**
     * @brief Indica se l'aula è elettrificata.
     * @return true se elettrificata, false altrimenti.
     */
    public boolean isElettrificata() {
        return false;
    }

    /**
     * @brief Indica se l'aula dispone di postazioni hardware.
     * @return true se dotata di postazioni hardware, false altrimenti.
     */
    public boolean isPostazioniHardware() {
        return false;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param[in] nome Nuovo nome dell'aula.
     * @throws ValidazioneException Se il nome è nullo o vuoto.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post getNome().equals(nome.trim())
     */
    public void setNome(String nome) throws ValidazioneException {
    }

    /**
     * @brief Aggiorna l'edificio dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @throws ValidazioneException Se l'edificio è nullo o vuoto.
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @post getEdificio().equals(edificio.trim())
     */
    public void setEdificio(String edificio) throws ValidazioneException {
    }

    /**
     * @brief Aggiorna il piano dell'aula.
     * @param[in] piano Nuovo piano dell'aula.
     * @post getPiano() == piano
     */
    public void setPiano(int piano) {
    }

    /**
     * @brief Aggiorna la capienza dell'aula.
     * @param[in] capienza Nuova capienza (> 0).
     * @throws ValidazioneException Se capienza <= 0.
     * @pre capienza > 0
     * @post getCapienza() == capienza
     */
    public void setCapienza(int capienza) throws ValidazioneException {
    }

    /**
     * @brief Aggiorna la disponibilità di prese elettriche.
     * @param[in] elettrificata Nuovo stato elettrificazione.
     * @post isElettrificata() == elettrificata
     */
    public void setElettrificata(boolean elettrificata) {
    }

    /**
     * @brief Aggiorna la disponibilità di postazioni hardware.
     * @param[in] postazioniHardware Nuovo stato postazioni hardware.
     * @post isPostazioniHardware() == postazioniHardware
     */
    public void setPostazioniHardware(boolean postazioniHardware) {
    }

    /**
     * @brief Confronta due aule per capienza crescente e, a parità, per codice case-insensitive.
     * @param[in] altra Altra aula da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordinamento naturale.
     * @pre altra != null
     * @post Ordina per capienza crescente e codice alfabetico case-insensitive.
     */
    @Override
    public int compareTo(Aula altra) {
        return 0;
    }

    /**
     * @brief Verifica l'uguaglianza tra due aule confrontando il codice in modo case-insensitive.
     * @param[in] o Oggetto da confrontare.
     * @return true se rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Calcola l'hashCode coerente con equals sul codice normalizzato in minuscolo.
     * @return Codice hash dell'aula.
     */
    @Override
    public int hashCode() {
        return 0;
    }
}