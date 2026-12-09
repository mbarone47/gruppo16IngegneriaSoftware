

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
import java.util.Objects;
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
    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private boolean elettrificata;
    private boolean postazioniHardware;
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
         if (codice == null || codice.trim().isEmpty()) {
            throw new ValidazioneException("Il codice dell'aula non può essere nullo o vuoto.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidazioneException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new ValidazioneException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        if (capienza <= 0) {
            throw new ValidazioneException("La capienza dell'aula deve essere maggiore di zero.");
        }
        
        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
        this.elettrificata = elettrificata;
        this.postazioniHardware = postazioniHardware;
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
        if (this.capienza < capienzaMin) {
            return false;
        }
        if (richiedeElettr && !this.elettrificata) {
            return false;
        }
        if (richiedeHw && !this.postazioniHardware) {
            return false;
        }
        return true;
    }

    /**
     * @brief Restituisce il codice univoco dell'aula.
     * @return Codice dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio dell'aula.
     * @return Edificio dell'aula.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Piano dell'aula.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Numero di posti dell'aula.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Indica se l'aula è elettrificata.
     * @return true se elettrificata, false altrimenti.
     */
    public boolean isElettrificata() {
        return elettrificata;
    }

    /**
     * @brief Indica se l'aula dispone di postazioni hardware.
     * @return true se dotata di postazioni hardware, false altrimenti.
     */
    public boolean isPostazioniHardware() {
        return postazioniHardware;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param[in] nome Nuovo nome dell'aula.
     * @throws ValidazioneException Se il nome è nullo o vuoto.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post getNome().equals(nome.trim())
     */
    public void setNome(String nome) throws ValidazioneException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidazioneException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Aggiorna l'edificio dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @throws ValidazioneException Se l'edificio è nullo o vuoto.
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @post getEdificio().equals(edificio.trim())
     */
    public void setEdificio(String edificio) throws ValidazioneException {
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new ValidazioneException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        this.edificio = edificio.trim();
    }

    /**
     * @brief Aggiorna il piano dell'aula.
     * @param[in] piano Nuovo piano dell'aula.
     * @post getPiano() == piano
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Aggiorna la capienza dell'aula.
     * @param[in] capienza Nuova capienza (> 0).
     * @throws ValidazioneException Se capienza <= 0.
     * @pre capienza > 0
     * @post getCapienza() == capienza
     */
    public void setCapienza(int capienza) throws ValidazioneException {
        if (capienza <= 0) {
            throw new ValidazioneException("La capienza dell'aula deve essere maggiore di zero.");
        }
        this.capienza = capienza;
    }
    

    /**
     * @brief Aggiorna la disponibilità di prese elettriche.
     * @param[in] elettrificata Nuovo stato elettrificazione.
     * @post isElettrificata() == elettrificata
     */
    public void setElettrificata(boolean elettrificata) {
        this.elettrificata = elettrificata;
    }

    /**
     * @brief Aggiorna la disponibilità di postazioni hardware.
     * @param[in] postazioniHardware Nuovo stato postazioni hardware.
     * @post isPostazioniHardware() == postazioniHardware
     */
    public void setPostazioniHardware(boolean postazioniHardware) {
        this.postazioniHardware = postazioniHardware;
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
       if (altra == null) {
            throw new NullPointerException("L'aula da confrontare non può essere null.");
        }
        if (this.capienza != altra.capienza) {
            return Integer.compare(this.capienza, altra.capienza);
        }
        return this.codice.compareToIgnoreCase(altra.codice);
    }

    /**
     * @brief Verifica l'uguaglianza tra due aule confrontando il codice in modo case-insensitive.
     * @param[in] o Oggetto da confrontare.
     * @return true se rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
       if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (getClass() != o.getClass()) {
            return false;
        }
        final Aula other = (Aula) o;
        if (this.codice == null) {
            return other.codice == null;
        }
        return this.codice.equalsIgnoreCase(other.codice);
    }

    /**
     * @brief Calcola l'hashCode coerente con equals sul codice normalizzato in minuscolo.
     * @return Codice hash dell'aula.
     */
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 53 * hash + (this.codice != null ? this.codice.toLowerCase().hashCode() : 0);
        return hash;
    }
    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     * @return Stringa contenente codice, nome, edificio, piano e capienza dell'aula.
     */
    @Override
    public String toString() {
        return codice + " - " + nome + " (" + edificio + ", piano " + piano + ", " + capienza + " posti)";
    }
    
}