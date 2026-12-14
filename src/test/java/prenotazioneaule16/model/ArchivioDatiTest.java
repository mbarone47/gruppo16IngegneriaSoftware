package prenotazioneaule16.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ValidazioneException;

public class ArchivioDatiTest {

    private Aula aula;
    private Docente docente;
    private Prenotazione prenotazione;

    @BeforeEach
    public void setUp() throws Exception {
        this.aula = new Aula("A1", "Aula 1", "Edificio F2", 1, 80, true, false);
        this.docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        this.prenotazione = new Prenotazione(
                "P-001",
                this.aula,
                this.docente,
                TipoAttivita.values()[0],
                "Ingegneria del Software",
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0));
    }

    @Test
    public void testCostruttoreVuotoInizializzaCollezioniVuote() {
        ArchivioDati archivio = new ArchivioDati();

        assertNotNull(archivio.getAule());
        assertNotNull(archivio.getDocenti());
        assertNotNull(archivio.getPrenotazioni());
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCostruttoreParametricoValidoECopieDifensive() throws Exception {
        List<Aula> aule = new ArrayList<>();
        aule.add(this.aula);
        List<Docente> docenti = new ArrayList<>();
        docenti.add(this.docente);
        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(this.prenotazione);

        ArchivioDati archivio = new ArchivioDati(aule, docenti, prenotazioni);

        // Modifica delle liste esterne dopo la costruzione (verifica copia difensiva in ingresso)
        aule.clear();
        docenti.clear();
        prenotazioni.clear();

        assertEquals(1, archivio.getAule().size());
        assertEquals(1, archivio.getDocenti().size());
        assertEquals(1, archivio.getPrenotazioni().size());

        // Modifica delle liste restituite dai getter (verifica copia difensiva in uscita)
        archivio.getAule().clear();
        archivio.getDocenti().clear();
        archivio.getPrenotazioni().clear();

        assertEquals(1, archivio.getAule().size());
        assertEquals(1, archivio.getDocenti().size());
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testCostruttoreConAuleNullSollevaValidazione() {
        assertThrows(ValidazioneException.class, () ->
                new ArchivioDati(null, new ArrayList<>(), new ArrayList<>()));
    }

    @Test
    public void testCostruttoreConDocentiNullSollevaValidazione() {
        assertThrows(ValidazioneException.class, () ->
                new ArchivioDati(new ArrayList<>(), null, new ArrayList<>()));
    }

    @Test
    public void testCostruttoreConPrenotazioniNullSollevaValidazione() {
        assertThrows(ValidazioneException.class, () ->
                new ArchivioDati(new ArrayList<>(), new ArrayList<>(), null));
    }

    @Test
    public void testToString() throws Exception {
        List<Aula> aule = new ArrayList<>();
        aule.add(this.aula);

        ArchivioDati archivio = new ArchivioDati(aule, new ArrayList<>(), new ArrayList<>());
        assertEquals("ArchivioDati [aule=1, docenti=0, prenotazioni=0]", archivio.toString());
    }
}