package prenotazioneaule16.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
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
        Files.deleteIfExists(this.fileArchivio);
        Files.deleteIfExists(this.tempDir);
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
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testSalvaECaricaPreservaDatiEIntegritaReferenziale() throws Exception {
        Aula aula = new Aula("F2-A1", "Aula Magna", "Edificio F2", 1, 120, true, false);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione pren = new Prenotazione(
                "P-001",
                aula,
                docente,
                TipoAttivita.values()[0],
                "Ingegneria del Software",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0));

        ArchivioDati originale = new ArchivioDati(
                Collections.singletonList(aula),
                Collections.singletonList(docente),
                Collections.singletonList(pren));

        this.repository.salva(originale);
        assertTrue(Files.exists(this.fileArchivio));

        ArchivioDati ricaricato = this.repository.carica();
        assertEquals(1, ricaricato.getAule().size());
        assertEquals(1, ricaricato.getDocenti().size());
        assertEquals(1, ricaricato.getPrenotazioni().size());

        // Verifica che la prenotazione punti agli stessi riferimenti in anagrafica
        assertSame(ricaricato.getAule().get(0), ricaricato.getPrenotazioni().get(0).getAula());
        assertSame(ricaricato.getDocenti().get(0), ricaricato.getPrenotazioni().get(0).getDocente());
        assertEquals(LocalDate.of(2026, 12, 20), ricaricato.getPrenotazioni().get(0).getData());
    }

    @Test
    public void testCaricaFileCorrottoSollevaArchivioIOException() throws IOException {
        String jsonRotto = "{ \"aule\": [ { \"codice\": \"A1\" ";
        Files.write(this.fileArchivio, jsonRotto.getBytes(StandardCharsets.UTF_8));

        assertThrows(ArchivioIOException.class, () -> this.repository.carica());
    }

    @Test
    public void testCaricaFileVuotoSollevaArchivioIOException() throws IOException {
        Files.write(this.fileArchivio, "".getBytes(StandardCharsets.UTF_8));

        assertThrows(ArchivioIOException.class, () -> this.repository.carica());
    }
}