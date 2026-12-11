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
/**
 * @file JsonArchivioRepository.java
 * @brief Implementazione della persistenza dell'archivio su singolo file locale JSON in UTF-8 tramite Gson.
 * @author Gruppo 16
 */
package prenotazioneaule16.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.ArchivioDati;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.Prenotazione;

/**
 * @class JsonArchivioRepository
 * @brief Implementa ArchivioRepository salvando e caricando l'archivio su un unico file locale JSON
 *        in codifica UTF-8 mediante scrittura diretta (FI4.1, FI4.2, NF6, NF12).
 * @invariant percorsoFile != null
 * @invariant gson != null
 */
public class JsonArchivioRepository implements ArchivioRepository {

    private final Path percorsoFile;
    private final Gson gson;

    /**
     * @brief Costruisce un repository JSON associato al percorso file indicato (NF10, NF12).
     * @param[in] percorsoFile Percorso del file locale JSON (indipendente dal sistema operativo).
     * @pre percorsoFile != null
     * @post Il repository è configurato sul file indicato con serializzatore Gson pronto all'uso.
     */
    public JsonArchivioRepository(Path percorsoFile) {
        if (percorsoFile == null) {
            throw new IllegalArgumentException("Il percorso del file di archivio non può essere nullo.");
        }
        this.percorsoFile = percorsoFile;
        this.gson = creaGson();
    }

    /**
     * @brief Carica l'archivio dal file JSON in UTF-8 ricostruendo i riferimenti coerenti tra entità (FI4.2, ED4.2, UC-19).
     * @return ArchivioDati popolato con aule, docenti e prenotazioni, oppure vuoto se il file non esiste ancora.
     * @throws ArchivioIOException Se il file è illeggibile, malformato, corrotto o contiene riferimenti incoerenti (NF7).
     * @post result != null
     */
    @Override
    public ArchivioDati carica() throws ArchivioIOException {
        if (!Files.exists(this.percorsoFile)) {
            return new ArchivioDati();
        }
        if (Files.isDirectory(this.percorsoFile)) {
            throw new ArchivioIOException(
                    "Il percorso configurato per l'archivio indica una directory e non un file: "+ this.percorsoFile);
        }

        ArchivioDati archivioGrezzo;
        try (BufferedReader reader = Files.newBufferedReader(this.percorsoFile, StandardCharsets.UTF_8)) {
            archivioGrezzo = this.gson.fromJson(reader, ArchivioDati.class);
        } catch (IOException ex) {
            throw new ArchivioIOException("Impossibile leggere il file di archivio: " + this.percorsoFile, ex);
        } catch (JsonParseException ex) {
            throw new ArchivioIOException("Il file di archivio contiene dati JSON non validi o corrotti: " + this.percorsoFile, ex);
        }

        if (archivioGrezzo == null) {
            throw new ArchivioIOException("Il file di archivio è vuoto o corrotto: " + this.percorsoFile);
        }

        return ricostruisciArchivioCoerente(archivioGrezzo);
    }

    /**
     * @brief Salva l'intero archivio sul file JSON in UTF-8 con scrittura diretta e creazione delle directory padre (FI4.1, NF6).
     * @param[in] archivio Contenitore non nullo da serializzare su disco.
     * @throws ArchivioIOException Se la creazione delle directory o la scrittura del file fallisce (NF7).
     * @pre archivio != null
     * @post Il file JSON contiene la rappresentazione completa e aggiornata di archivio con stream correttamente chiuso.
     */
    @Override
    public void salva(ArchivioDati archivio) throws ArchivioIOException {
        if (archivio == null) {
            throw new IllegalArgumentException("L'archivio da salvare non può essere nullo.");
        }

        try {
            Path directoryPadre = this.percorsoFile.getParent();
            if (directoryPadre != null) {
                Files.createDirectories(directoryPadre);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(this.percorsoFile, StandardCharsets.UTF_8)) {
                this.gson.toJson(archivio, writer);
            }
        } catch (IOException ex) {
            throw new ArchivioIOException(
                    "Errore di scrittura durante il salvataggio dell'archivio su file: " + this.percorsoFile, ex);
        } catch (JsonIOException ex) {
            throw new ArchivioIOException(
                    "Errore di serializzazione JSON durante il salvataggio dell'archivio: " + this.percorsoFile, ex);
        }
    }

    /**
     * @brief Ricostruisce le entità validate tramite i rispettivi costruttori e riallinea i riferimenti
     *        di Aula e Docente all'interno di ogni Prenotazione (ED4.2, NF8, UC-19).
     * @param[in] grezzo Archivio deserializzato direttamente da Gson.
     * @return ArchivioDati coerente e privo di riferimenti orfani o duplicati.
     * @throws ArchivioIOException Se emergono violazioni di invarianti, duplicati o riferimenti mancanti.
     */
    private ArchivioDati ricostruisciArchivioCoerente(ArchivioDati grezzo) throws ArchivioIOException {
        try {
            List<Aula> auleGrezze = grezzo.getAule();
            List<Docente> docentiGrezzi = grezzo.getDocenti();
            List<Prenotazione> prenotazioniGrezze = grezzo.getPrenotazioni();

            if (auleGrezze == null || docentiGrezzi == null || prenotazioniGrezze == null) {
                throw new ArchivioIOException("Struttura del file di archivio incompleta: mancano una o più sezioni dati.");
            }

            List<Aula> auleValide = new ArrayList<Aula>();
            Map<String, Aula> mappaAule = new HashMap<String, Aula>();
            for (Aula a : auleGrezze) {
                if (a == null) {
                    throw new ArchivioIOException("Il file di archivio contiene un'aula nulla.");
                }
                Aula aulaValidata = new Aula(
                        a.getCodice(),
                        a.getNome(),
                        a.getEdificio(),
                        a.getPiano(),
                        a.getCapienza(),
                        a.isElettrificata(),
                        a.isPostazioniHardware());
                String chiaveAula = normalizzaChiave(aulaValidata.getCodice());
                if (mappaAule.containsKey(chiaveAula)) {
                    throw new ArchivioIOException("Archivio corrotto: codice aula duplicato nel file (" + aulaValidata.getCodice() + ").");
                }
                mappaAule.put(chiaveAula, aulaValidata);
                auleValide.add(aulaValidata);
            }

            List<Docente> docentiValidi = new ArrayList<Docente>();
            Map<String, Docente> mappaDocenti = new HashMap<String, Docente>();
            for (Docente d : docentiGrezzi) {
                if (d == null) {
                    throw new ArchivioIOException("Il file di archivio contiene un docente nullo.");
                }
                Docente docenteValidato = new Docente(
                        d.getEmailIstituzionale(),
                        d.getNome(),
                        d.getCognome());
                String chiaveDocente = normalizzaChiave(docenteValidato.getEmailIstituzionale());
                if (mappaDocenti.containsKey(chiaveDocente)) {
                    throw new ArchivioIOException("Archivio corrotto: e-mail docente duplicata nel file ("+ docenteValidato.getEmailIstituzionale() + ").");
                }
                mappaDocenti.put(chiaveDocente, docenteValidato);
                docentiValidi.add(docenteValidato);
            }

            List<Prenotazione> prenotazioniValide = new ArrayList<Prenotazione>();
            for (Prenotazione p : prenotazioniGrezze) {
                if (p == null) {
                    throw new ArchivioIOException("Il file di archivio contiene una prenotazione nulla.");
                }
                if (p.getAula() == null || p.getAula().getCodice() == null) {
                    throw new ArchivioIOException("Archivio corrotto: prenotazione priva di riferimento valido ad un'aula.");
                }
                if (p.getDocente() == null || p.getDocente().getEmailIstituzionale() == null) {
                    throw new ArchivioIOException("Archivio corrotto: prenotazione priva di riferimento valido ad un docente.");
                }

                Aula aulaCollegata = mappaAule.get(normalizzaChiave(p.getAula().getCodice()));
                if (aulaCollegata == null) {
                    throw new ArchivioIOException("Integrità referenziale violata nel file: la prenotazione " + p.getIdPrenotazione()+ " fa riferimento ad un'aula inesistente (" + p.getAula().getCodice() + ").");
                }

                Docente docenteCollegato = mappaDocenti.get(
                        normalizzaChiave(p.getDocente().getEmailIstituzionale()));
                if (docenteCollegato == null) {
                    throw new ArchivioIOException( "Integrità referenziale violata nel file: la prenotazione " + p.getIdPrenotazione() + " fa riferimento ad un docente inesistente ("+ p.getDocente().getEmailIstituzionale() + ").");
                }

                Prenotazione prenotazioneValidata;
                if (p.isRicorrente()) {
                    prenotazioneValidata = new Prenotazione(
                            p.getIdPrenotazione(),
                            aulaCollegata,
                            docenteCollegato,
                            p.getTipoAttivita(),
                            p.getDenominazione(),
                            p.getData(),
                            p.getOraInizio(),
                            p.getOraFine(),
                            p.getIdSerie(),
                            p.getGiorniSettimana(),
                            p.getDataFineRicorrenza());
                } else {
                    prenotazioneValidata = new Prenotazione(
                            p.getIdPrenotazione(),
                            aulaCollegata,
                            docenteCollegato,
                            p.getTipoAttivita(),
                            p.getDenominazione(),
                            p.getData(),
                            p.getOraInizio(),
                            p.getOraFine());
                }
                prenotazioniValide.add(prenotazioneValidata);
            }

            return new ArchivioDati(auleValide, docentiValidi, prenotazioniValide);
        } catch (ArchivioIOException ex) {
            throw ex;
        } catch (ValidazioneException ex) {
            throw new ArchivioIOException("Il file di archivio contiene dati non conformi alle regole di dominio: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            throw new ArchivioIOException("Impossibile ricostruire lo stato dell'archivio dal file JSON: " + this.percorsoFile, ex);
        }
    }

    private static Gson creaGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
                .create();
    }

    private static String normalizzaChiave(String valore) {
        return valore.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Adapter Gson per serializzare e deserializzare LocalDate in formato ISO-8601 (yyyy-MM-dd).
     */
    private static final class LocalDateAdapter extends TypeAdapter<LocalDate> {

        @Override
        public void write(JsonWriter out, LocalDate value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.toString());
            }
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            if (in.peek() != JsonToken.STRING) {
                throw new JsonParseException("Formato data non valido nel file JSON.");
            }
            String testo = in.nextString();
            try {
                return LocalDate.parse(testo);
            } catch (DateTimeParseException ex) {
                throw new JsonParseException("Data non valida nel file JSON: " + testo, ex);
            }
        }
    }

    /**
     * @brief Adapter Gson per serializzare e deserializzare LocalTime in formato ISO-8601 (HH:mm[:ss]).
     */
    private static final class LocalTimeAdapter extends TypeAdapter<LocalTime> {

        @Override
        public void write(JsonWriter out, LocalTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.toString());
            }
        }

        @Override
        public LocalTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            if (in.peek() != JsonToken.STRING) {
                throw new JsonParseException("Formato orario non valido nel file JSON (attesa stringa ISO-8601).");
            }
            String testo = in.nextString();
            try {
                return LocalTime.parse(testo);
            } catch (DateTimeParseException ex) {
                throw new JsonParseException("Orario non valido nel file JSON: " + testo, ex);
            }
        }
    }
}