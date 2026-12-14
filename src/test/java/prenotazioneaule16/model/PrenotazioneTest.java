package prenotazioneaule16.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ValidazioneException;

public class PrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private TipoAttivita tipoAttivita;
    private LocalDate dataBase;
    private Prenotazione prenotazioneSingola;

    @BeforeEach
    public void setUp() throws Exception {
        this.aula = new Aula("F2-A1", "Aula Magna", "Edificio F2", 1, 100, true, false);
        this.docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        this.tipoAttivita = TipoAttivita.values()[0];
        this.dataBase = LocalDate.of(2026, 12, 21);
        this.prenotazioneSingola = new Prenotazione(
                "P-001",
                this.aula,
                this.docente,
                this.tipoAttivita,
                "Ingegneria del Software",
                this.dataBase,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0));
    }

    @Test
    public void testCostruttoreSingoloValidoENormalizzazione() throws Exception {
        Prenotazione p = new Prenotazione(
                "  P-010 ",
                this.aula,
                this.docente,
                this.tipoAttivita,
                "  Lezione di Analisi  ",
                this.dataBase,
                LocalTime.of(14, 0),
                LocalTime.of(16, 0));

        assertEquals("P-010", p.getIdPrenotazione());
        assertEquals("Lezione di Analisi", p.getDenominazione());
        assertFalse(p.isRicorrente());
        assertNull(p.getIdSerie());
        assertNull(p.getGiorniSettimana());
        assertNull(p.getDataFineRicorrenza());
    }

    @Test
    public void testCostruttoreRicorrenteValidoBoundaryEImmutabilita() throws Exception {
        Set<DayOfWeek> giorni = EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

        // Caso limite: dataFineRicorrenza == data dell'occorrenza
        Prenotazione ricorrente = new Prenotazione(
                "P-020",
                this.aula,
                this.docente,
                this.tipoAttivita,
                "Corso Ricorrente",
                this.dataBase,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                "  SERIE-1 ",
                giorni,
                this.dataBase);

        assertTrue(ricorrente.isRicorrente());
        assertEquals("SERIE-1", ricorrente.getIdSerie());
        assertEquals(2, ricorrente.getGiorniSettimana().size());
        assertEquals(this.dataBase, ricorrente.getDataFineRicorrenza());

        // Verifica immutabilità del set dei giorni restituito
        assertThrows(UnsupportedOperationException.class, () ->
                ricorrente.getGiorniSettimana().add(DayOfWeek.FRIDAY));
    }

    @Test
    public void testCostruttoreCampiObbligatoriEOrariInvalidi() {
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        // Identificativo, riferimenti e denominazione invalidi
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione(" ", aula, docente, tipoAttivita, "Titolo", dataBase, nove, undici));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", null, docente, tipoAttivita, "Titolo", dataBase, nove, undici));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, null, tipoAttivita, "Titolo", dataBase, nove, undici));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, null, "Titolo", dataBase, nove, undici));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "  ", dataBase, nove, undici));

        // Data e orari nulli o invertiti (boundary oraInizio == oraFine)
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "Titolo", null, nove, undici));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "Titolo", dataBase, null, undici));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "Titolo", dataBase, nove, null));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "Titolo", dataBase, nove, nove));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "Titolo", dataBase, undici, nove));
    }

    @Test
    public void testCostruttoreInvariantiRicorrenzaCoperturaDiramazioni() {
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);
        Set<DayOfWeek> lunedi = EnumSet.of(DayOfWeek.MONDAY);

        // idSerie null ma parametri ricorrenza valorizzati
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        null, lunedi, null));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        null, null, dataBase.plusDays(7)));

        // idSerie vuoto
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        "   ", lunedi, dataBase.plusDays(7)));

        // giorniSettimana null o vuoto
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        "S-1", null, dataBase.plusDays(7)));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        "S-1", Collections.emptySet(), dataBase.plusDays(7)));

        // dataFineRicorrenza null o precedente alla data dell'occorrenza
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        "S-1", lunedi, null));
        assertThrows(ValidazioneException.class, () ->
                new Prenotazione("P-1", aula, docente, tipoAttivita, "T", dataBase, nove, undici,
                        "S-1", lunedi, dataBase.minusDays(1)));
    }

    @Test
    public void testSiSovrapponeABoundaryFasceContigueEIntersecate() throws Exception {
        // Data diversa con stessi orari -> false
        Prenotazione altroGiorno = new Prenotazione("P-2", aula, docente, tipoAttivita, "T",
                dataBase.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertFalse(this.prenotazioneSingola.siSovrapponeA(altroGiorno));

        // Boundary fascia contigua successiva (11:00 - 13:00) -> false
        Prenotazione contiguaDopo = new Prenotazione("P-3", aula, docente, tipoAttivita, "T",
                dataBase, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertFalse(this.prenotazioneSingola.siSovrapponeA(contiguaDopo));

        // Boundary fascia contigua precedente (07:00 - 09:00) -> false
        Prenotazione contiguaPrima = new Prenotazione("P-4", aula, docente, tipoAttivita, "T",
                dataBase, LocalTime.of(7, 0), LocalTime.of(9, 0));
        assertFalse(this.prenotazioneSingola.siSovrapponeA(contiguaPrima));

        // Boundary sovrapposizione di 1 minuto (10:59 - 12:00) -> true
        Prenotazione sovrappostaUnMinuto = new Prenotazione("P-5", aula, docente, tipoAttivita, "T",
                dataBase, LocalTime.of(10, 59), LocalTime.of(12, 0));
        assertTrue(this.prenotazioneSingola.siSovrapponeA(sovrappostaUnMinuto));

        // Intervallo interno (09:30 - 10:30) -> true
        Prenotazione interna = new Prenotazione("P-6", aula, docente, tipoAttivita, "T",
                dataBase, LocalTime.of(9, 30), LocalTime.of(10, 30));
        assertTrue(this.prenotazioneSingola.siSovrapponeA(interna));

        assertThrows(NullPointerException.class, () -> this.prenotazioneSingola.siSovrapponeA(null));
    }

    @Test
    public void testSettersValidiEViolazioneVincoli() throws Exception {
        this.prenotazioneSingola.setDataFineRicorrenza(dataBase.plusDays(14));
        assertEquals(dataBase.plusDays(14), this.prenotazioneSingola.getDataFineRicorrenza());

        // Data successiva a dataFineRicorrenza
        assertThrows(ValidazioneException.class, () ->
                this.prenotazioneSingola.setData(dataBase.plusDays(15)));

        // Fine ricorrenza precedente alla data dell'occorrenza
        assertThrows(ValidazioneException.class, () ->
                this.prenotazioneSingola.setDataFineRicorrenza(dataBase.minusDays(1)));

        // Orari ai limiti (oraInizio == oraFine)
        assertThrows(ValidazioneException.class, () ->
                this.prenotazioneSingola.setOraInizio(LocalTime.of(11, 0)));
        assertThrows(ValidazioneException.class, () ->
                this.prenotazioneSingola.setOraFine(LocalTime.of(9, 0)));

        // Riferimenti nulli
        assertThrows(ValidazioneException.class, () -> this.prenotazioneSingola.setAula(null));
        assertThrows(ValidazioneException.class, () -> this.prenotazioneSingola.setDocente(null));
        assertThrows(ValidazioneException.class, () -> this.prenotazioneSingola.setTipoAttivita(null));
        assertThrows(ValidazioneException.class, () -> this.prenotazioneSingola.setDenominazione(" "));
    }

    @Test
    public void testCompareToEqualsHashCodeEToString() throws Exception {
        Prenotazione dataSuccessiva = new Prenotazione("P-000", aula, docente, tipoAttivita, "T",
                dataBase.plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 0));
        Prenotazione stessaDataOraSuccessiva = new Prenotazione("P-000", aula, docente, tipoAttivita, "T",
                dataBase, LocalTime.of(10, 0), LocalTime.of(11, 0));
        Prenotazione stessaDataStessaOraIdSuccessivo = new Prenotazione("P-002", aula, docente, tipoAttivita, "T",
                dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione stessoId = new Prenotazione("P-001", aula, docente, tipoAttivita, "Altro titolo",
                dataBase.plusDays(5), LocalTime.of(15, 0), LocalTime.of(17, 0));

        assertTrue(this.prenotazioneSingola.compareTo(dataSuccessiva) < 0);
        assertTrue(this.prenotazioneSingola.compareTo(stessaDataOraSuccessiva) < 0);
        assertTrue(this.prenotazioneSingola.compareTo(stessaDataStessaOraIdSuccessivo) < 0);
        assertEquals(0, this.prenotazioneSingola.compareTo(stessoId));

        assertEquals(this.prenotazioneSingola, stessoId);
        assertEquals(this.prenotazioneSingola.hashCode(), stessoId.hashCode());
        assertNotEquals(this.prenotazioneSingola, dataSuccessiva);

        assertEquals("2026-12-21 [09:00-11:00] Ingegneria del Software - Aula: F2-A1 - Docente: Rossi",
                this.prenotazioneSingola.toString());
    }
}