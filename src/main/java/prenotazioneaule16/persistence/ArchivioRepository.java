/**
 * @file ArchivioRepository.java
 * @brief Interfaccia del contratto di persistenza per l'archivio dell'applicazione.
 * @author Gruppo 16
 */
package prenotazioneaule16.persistence;

import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.model.ArchivioDati;

/**
 * @interface ArchivioRepository
 * @brief Contratto astratto per il caricamento e il salvataggio locale dell'archivio completo
 *        (aule, docenti e prenotazioni), introdotto secondo il principio DIP per consentire
 *        la testabilità isolata tramite stub in memoria (NF9, NF11, VN4).
 */
public interface ArchivioRepository {

    /**
     * @brief Carica l'intero stato dell'archivio dalla sorgente di persistenza (FI4.2, UC-19).
     * @return Istanza non nulla di ArchivioDati; se la sorgente non esiste ancora (primo avvio),
     *         restituisce un ArchivioDati vuoto senza sollevare eccezioni.
     * @throws ArchivioIOException Se si verifica un errore di lettura o se i dati risultano corrotti (NF7).
     * @post result != null
     */
    ArchivioDati carica() throws ArchivioIOException;

    /**
     * @brief Salva in modo persistente l'intero stato dell'archivio (FI4.1, UC-18).
     * @param[in] archivio Contenitore non nullo contenente aule, docenti e prenotazioni da salvare.
     * @throws ArchivioIOException Se si verifica un errore di I/O in fase di scrittura (NF7).
     * @pre archivio != null
     * @post Lo stato di archivio è reso persistente; in caso di eccezione l'oggetto archivio rimane invariato.
     */
    void salva(ArchivioDati archivio) throws ArchivioIOException;
}