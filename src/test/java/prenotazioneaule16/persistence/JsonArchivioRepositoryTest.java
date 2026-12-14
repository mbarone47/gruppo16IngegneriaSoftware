package prenotazioneaule16.persistence;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.model.ArchivioDati;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.TipoAttivita;

public class JsonArchivioRepositoryTest {

    private Path tempDir;
    private Path fileArchivio;
    private JsonArchivioRepository repository;

    @BeforeEach
    public void setUp() throws IOException {
        this.tempDir = Files.createTempDirectory("test-archivio-aule-");
        this.fileArchivio = this.tempDir.resolve("archivio.json");
        this.repository = new JsonArchivioRepository(this.fileArchivio);
    }

    @AfterEach
    public void tearDown() throws IOException {
        if (this.tempDir != null && Files.exists(this.tempDir)) {
            try (Stream<Path> walk = Files.walk(this.tempDir)) {
                walk.sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
            }
        }
    }

    @Test
    public void testCostruttoreConPercorsoNullSollevaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> new JsonArchivioRepository(null));
    }

    @Test
    public void testSalvaConArchivioNullSollevaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> this.repository.salva(null));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testCaricaFileAssenteRestituisceArchivioVuotoSenzaCreareFile() throws Exception {
        ArchivioDati archivio = this.repository.carica();

        assertNotNull(archivio);
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertFalse(Files.exists(this.fileArchivio));
    }

    @Test
    public void testCaricaSuDirectorySollevaArchivioIOException() {
        JsonArchivioRepository repoSuCartella = new JsonArchivioRepository(this.tempDir);
        assertThrows(ArchivioIOException.class, repoSuCartella::carica);
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSalvaECaricaSingoleERicorrentiConIntegritaReferenziale() throws Exception {
        Path fileAnnidato = this.tempDir.resolve("sottocartella").resolve("dati.json");
        JsonArchivioRepository repoAnnidato = new JsonArchivioRepository(fileAnnidato);

        Aula aula = new Aula("F2-A1", "Aula Magna", "Edificio F2", 1, 120, true, false);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        TipoAttivita tipo = TipoAttivita.values()[0];

        Prenotazione singola = new Prenotazione(
                "P-001", aula, docente, tipo,
                "Seminario IS",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0));

        Prenotazione ricorrente = new Prenotazione(
                "P-002", aula, docente, tipo,
                "Corso Ingegneria del Software",
                LocalDate.of(2026, 12, 21),
                LocalTime.of(14, 0),
                LocalTime.of(16, 0),
                "SERIE-IS",
                EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
                LocalDate.of(2027, 1, 20));

        ArchivioDati originale = new ArchivioDati(
                Collections.singletonList(aula),
                Collections.singletonList(docente),
                Arrays.asList(singola, ricorrente));

        repoAnnidato.salva(originale);
        assertTrue(Files.exists(fileAnnidato));

        ArchivioDati ricaricato = repoAnnidato.carica();
        assertEquals(1, ricaricato.getAule().size());
        assertEquals(1, ricaricato.getDocenti().size());
        assertEquals(2, ricaricato.getPrenotazioni().size());

        Aula aulaRicaricata = ricaricato.getAule().get(0);
        Docente docenteRicaricato = ricaricato.getDocenti().get(0);

        for (Prenotazione p : ricaricato.getPrenotazioni()) {
            // Verifica che i riferimenti puntino alle istanze in anagrafica (==)
            assertSame(aulaRicaricata, p.getAula());
            assertSame(docenteRicaricato, p.getDocente());
        }

        Prenotazione ricorrenteRicaricata = ricaricato.getPrenotazioni().get(1);
        assertTrue(ricorrenteRicaricata.isRicorrente());
        assertEquals("SERIE-IS", ricorrenteRicaricata.getIdSerie());
        assertEquals(EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), ricorrenteRicaricata.getGiorniSettimana());
        assertEquals(LocalDate.of(2027, 1, 20), ricorrenteRicaricata.getDataFineRicorrenza());
    }

    @Test
    public void testCaricaFileVuotoOCorrottoSollevaArchivioIOException() throws IOException {
        // File vuoto -> gson.fromJson restituisce null
        Files.write(this.fileArchivio, "".getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());

        // Sintassi JSON malformata
        Files.write(this.fileArchivio, "{ \"aule\": [ { \"codice\": \"A1\" ".getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());

        // Formato data ISO-8601 non valido negli adapter LocalDate/LocalTime
        String jsonDataErrata = "{"
                + "\"aule\":[{\"codice\":\"A1\",\"nome\":\"Aula 1\",\"edificio\":\"F2\",\"piano\":1,\"capienza\":50,\"elettrificata\":true,\"postazioniHardware\":false}],"
                + "\"docenti\":[{\"emailIstituzionale\":\"m.rossi@unisa.it\",\"nome\":\"Mario\",\"cognome\":\"Rossi\"}],"
                + "\"prenotazioni\":[{\"idPrenotazione\":\"P1\",\"aula\":{\"codice\":\"A1\"},\"docente\":{\"emailIstituzionale\":\"m.rossi@unisa.it\"},"
                + "\"tipoAttivita\":\"" + TipoAttivita.values()[0].name() + "\",\"denominazione\":\"Test\",\"data\":\"20/12/2026\",\"oraInizio\":\"09:00\",\"oraFine\":\"11:00\"}]"
                + "}";
        Files.write(this.fileArchivio, jsonDataErrata.getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());
    }

    @Test
    public void testCaricaConDuplicatiODatiInvalidiNelJsonSollevaArchivioIOException() throws IOException {
        // Codice aula duplicato (case-insensitive) nel JSON
        String jsonAuleDuplicate = "{"
                + "\"aule\":["
                + "{\"codice\":\"A1\",\"nome\":\"Aula 1\",\"edificio\":\"F2\",\"piano\":1,\"capienza\":50,\"elettrificata\":true,\"postazioniHardware\":false},"
                + "{\"codice\":\"a1\",\"nome\":\"Aula Bis\",\"edificio\":\"F2\",\"piano\":2,\"capienza\":60,\"elettrificata\":false,\"postazioniHardware\":false}"
                + "],\"docenti\":[],\"prenotazioni\":[]}";
        Files.write(this.fileArchivio, jsonAuleDuplicate.getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());

        // E-mail docente duplicata (case-insensitive) nel JSON
        String jsonDocentiDuplicati = "{"
                + "\"aule\":[],\"docenti\":["
                + "{\"emailIstituzionale\":\"m.rossi@unisa.it\",\"nome\":\"Mario\",\"cognome\":\"Rossi\"},"
                + "{\"emailIstituzionale\":\"M.ROSSI@UNISA.IT\",\"nome\":\"Marco\",\"cognome\":\"Rossi\"}"
                + "],\"prenotazioni\":[]}";
        Files.write(this.fileArchivio, jsonDocentiDuplicati.getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());

        // Violazione regole di dominio nel JSON (capienza <= 0)
        String jsonCapienzaInvalida = "{"
                + "\"aule\":[{\"codice\":\"A1\",\"nome\":\"Aula 1\",\"edificio\":\"F2\",\"piano\":1,\"capienza\":0,\"elettrificata\":true,\"postazioniHardware\":false}],"
                + "\"docenti\":[],\"prenotazioni\":[]}";
        Files.write(this.fileArchivio, jsonCapienzaInvalida.getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());
    }

    @Test
    public void testCaricaConRiferimentiOrfaniSollevaArchivioIOException() throws IOException {
        String tipo = TipoAttivita.values()[0].name();

        // Prenotazione che punta a un'aula inesistente
        String jsonAulaOrfana = "{"
                + "\"aule\":[{\"codice\":\"A1\",\"nome\":\"Aula 1\",\"edificio\":\"F2\",\"piano\":1,\"capienza\":50,\"elettrificata\":true,\"postazioniHardware\":false}],"
                + "\"docenti\":[{\"emailIstituzionale\":\"m.rossi@unisa.it\",\"nome\":\"Mario\",\"cognome\":\"Rossi\"}],"
                + "\"prenotazioni\":[{\"idPrenotazione\":\"P1\",\"aula\":{\"codice\":\"INESISTENTE\"},\"docente\":{\"emailIstituzionale\":\"m.rossi@unisa.it\"},"
                + "\"tipoAttivita\":\"" + tipo + "\",\"denominazione\":\"Lezione\",\"data\":\"2026-12-20\",\"oraInizio\":\"09:00\",\"oraFine\":\"11:00\"}]"
                + "}";
        Files.write(this.fileArchivio, jsonAulaOrfana.getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());

        // Prenotazione che punta a un docente inesistente
        String jsonDocenteOrfano = "{"
                + "\"aule\":[{\"codice\":\"A1\",\"nome\":\"Aula 1\",\"edificio\":\"F2\",\"piano\":1,\"capienza\":50,\"elettrificata\":true,\"postazioniHardware\":false}],"
                + "\"docenti\":[{\"emailIstituzionale\":\"m.rossi@unisa.it\",\"nome\":\"Mario\",\"cognome\":\"Rossi\"}],"
                + "\"prenotazioni\":[{\"idPrenotazione\":\"P1\",\"aula\":{\"codice\":\"A1\"},\"docente\":{\"emailIstituzionale\":\"assente@unisa.it\"},"
                + "\"tipoAttivita\":\"" + tipo + "\",\"denominazione\":\"Lezione\",\"data\":\"2026-12-20\",\"oraInizio\":\"09:00\",\"oraFine\":\"11:00\"}]"
                + "}";
        Files.write(this.fileArchivio, jsonDocenteOrfano.getBytes(StandardCharsets.UTF_8));
        assertThrows(ArchivioIOException.class, () -> this.repository.carica());
    }
}