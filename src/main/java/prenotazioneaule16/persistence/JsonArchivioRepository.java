/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file JsonArchivioRepository.java
 * @brief Specifica dell'implementazione su file JSON dell'interfaccia ArchivioRepository.
 * @author Gruppo 16
 */
package prenotazioneaule16.persistence;

import java.nio.file.Path;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.model.ArchivioDati;

/**
 * @brief Implementa ArchivioRepository salvando e caricando l'archivio su file locale JSON in codifica UTF-8.
 * @author Gruppo 16
 */
public class JsonArchivioRepository implements ArchivioRepository {

    /**
     * @brief Costruisce un repository JSON associato al percorso file specificato.
     * @param[in] percorsoFile Percorso del file JSON locale.
     * @pre percorsoFile != null
     * @post Il repository è configurato per operare sul file indicato.
     */
    public JsonArchivioRepository(Path percorsoFile) {
    }

    @Override
    public ArchivioDati carica() throws ArchivioIOException {
        return null;
    }

    @Override
    public void salva(ArchivioDati archivio) throws ArchivioIOException {
    }
}