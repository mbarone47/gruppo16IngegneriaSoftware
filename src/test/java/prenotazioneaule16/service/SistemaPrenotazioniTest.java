package prenotazioneaule16.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.model.ArchivioDati;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.TipoAttivita;
import prenotazioneaule16.persistence.ArchivioRepository;

public class SistemaPrenotazioniTest {

    private ArchivioRepositoryStub stubRepository;
    private SistemaPrenotazioni sistema;
    private Aula aulaF2;
    private Aula aulaLab;
    private Docente docenteRossi;

    @BeforeEach
    public void setUp() throws Exception {
        this.stubRepository = new ArchivioRepositoryStub();
        this.sistema = new SistemaPrenotazioni(this.stubRepository);

        this.aulaF2 = new Aula("A1", "Aula Teoria", "F2", 1, 100, true, false);
        this.aulaLab = new Aula("LAB1", "Laboratorio Info", "F3", 2, 40, true, true);
        this.docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        this.sistema.inserisciAula(this.aulaF2);
        this.sistema.inserisciAula(this.aulaLab);
        this.sistema.inserisciDocente(this.docenteRossi);
    }

    @Test
    public void testInserimentiAttivanoSalvataggioSuRepository() {
        assertEquals(3, this.stubRepository.getConteggioSalvataggi());
        assertEquals(2, this.sistema.getTutteAule().size());
        assertEquals(1, this.sistema.getDocentiOrdinati().size());
    }

    @Test
    public void testBoundaryFasceOrarieAdiacentiESovrapposte() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 21);
        Prenotazione p = new Prenotazione(
                "P-100", this.aulaF2, this.docenteRossi, TipoAttivita.values()[0],
                "Lezione IS", data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.sistema.confermaPrenotazioni(Collections.singletonList(p));

        // Caso limite: fascia adiacente 11:00-13:00 -> A1 deve risultare disponibile
        List<Aula> adiacenti = this.sistema.cercaAuleDisponibili(
                data, LocalTime.of(11, 0), LocalTime.of(13, 0), 50, true, false);
        assertEquals(1, adiacenti.size());
        assertEquals("A1", adiacenti.get(0).getCodice());

        // Caso limite: sovrapposizione di 1 minuto (10:59-12:00) -> A1 NON disponibile
        List<Aula> sovrapposte = this.sistema.cercaAuleDisponibili(
                data, LocalTime.of(10, 59), LocalTime.of(12, 0), 50, true, false);
        assertTrue(sovrapposte.isEmpty());
    }

    @Test
    public void testCancellaAulaEliminaACascataPrenotazioniCollegate() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 22);
        Prenotazione p = new Prenotazione(
                "P-200", this.aulaF2, this.docenteRossi, TipoAttivita.values()[0],
                "Esame IS", data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.sistema.confermaPrenotazioni(Collections.singletonList(p));

        assertEquals(1, this.sistema.contaPrenotazioniCollegateAula("A1"));
        int rimosse = this.sistema.cancellaAula("A1");

        assertEquals(1, rimosse);
        assertFalse(this.sistema.cercaAulaPerCodice("A1").isPresent());
        assertTrue(this.sistema.getPrenotazioniOrdinate().isEmpty());
    }

    @Test
    public void testCancellaDocenteEliminaACascataPrenotazioniCollegate() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 23);
        Prenotazione p = new Prenotazione(
                "P-300", this.aulaLab, this.docenteRossi, TipoAttivita.values()[0],
                "Esercitazione", data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        this.sistema.confermaPrenotazioni(Collections.singletonList(p));

        int rimosse = this.sistema.cancellaDocente("m.rossi@unisa.it");

        assertEquals(1, rimosse);
        assertFalse(this.sistema.cercaDocentePerEmail("m.rossi@unisa.it").isPresent());
        assertTrue(this.sistema.getPrenotazioniOrdinate().isEmpty());
    }

    @Test
    public void testErroreIOSimulatoDalloStubPropagaArchivioIOException() {
        this.stubRepository.setSimulaErroreSalvataggio(true);

        assertThrows(ArchivioIOException.class, () ->
                this.sistema.inserisciDocente(new Docente("l.verdi@unisa.it", "Luca", "Verdi")));
    }

    /**
     * Test Stub in memoria di ArchivioRepository per isolare SistemaPrenotazioni dal disco.
     */
    private static final class ArchivioRepositoryStub implements ArchivioRepository {

        private ArchivioDati stato = new ArchivioDati();
        private int conteggioSalvataggi = 0;
        private boolean simulaErroreSalvataggio = false;

        @Override
        public ArchivioDati carica() throws ArchivioIOException {
            return this.stato;
        }

        @Override
        public void salva(ArchivioDati archivio) throws ArchivioIOException {
            if (this.simulaErroreSalvataggio) {
                throw new ArchivioIOException("Errore I/O simulato dallo stub.");
            }
            this.stato = archivio;
            this.conteggioSalvataggi++;
        }

        public int getConteggioSalvataggi() {
            return this.conteggioSalvataggi;
        }

        public void setSimulaErroreSalvataggio(boolean simulaErroreSalvataggio) {
            this.simulaErroreSalvataggio = simulaErroreSalvataggio;
        }
    }
}