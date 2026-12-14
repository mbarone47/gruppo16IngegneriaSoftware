package prenotazioneaule16.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.EsitoPrenotazione;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.StatoEsito;
import prenotazioneaule16.model.TipoAttivita;

public class GestorePrenotazioniTest {

    private GestorePrenotazioni gestore;
    private Aula aulaPiccola;     // 40 posti, elettrificata, no HW
    private Aula aulaMedia;       // 80 posti, elettrificata, no HW
    private Aula aulaGrande;      // 150 posti, elettrificata, HW
    private Aula aulaNonElettr;   // 100 posti, non elettrificata, no HW
    private List<Aula> tutteAule;

    private Docente docenteRossi;
    private Docente docenteBianchi;
    private TipoAttivita tipoLezione;
    private LocalDate lunediBase;

    @BeforeEach
    public void setUp() throws Exception {
        this.gestore = new GestorePrenotazioni();
        this.aulaPiccola = new Aula("F2-P1", "Aula Piccola", "Edificio F2", 0, 40, true, false);
        this.aulaMedia = new Aula("F2-M1", "Aula Media", "Edificio F2", 1, 80, true, false);
        this.aulaGrande = new Aula("F2-G1", "Aula Magna", "Edificio F2", 1, 150, true, true);
        this.aulaNonElettr = new Aula("E-10", "Aula Esterna", "Edificio E", 2, 100, false, false);
        this.tutteAule = Arrays.asList(
                this.aulaGrande, this.aulaPiccola, this.aulaNonElettr, this.aulaMedia);

        this.docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        this.docenteBianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        this.tipoLezione = TipoAttivita.values()[0];
        this.lunediBase = LocalDate.of(2026, 12, 21); // Lunedì
    }

    @Test
    public void testCostruttoriEInizializza() throws Exception {
        assertTrue(this.gestore.getPrenotazioniOrdinate().isEmpty());

        // Soglia limite 0 ammessa, soglia negativa rifiutata
        GestorePrenotazioni gestoreSogliaZero = new GestorePrenotazioni(0);
        assertTrue(gestoreSogliaZero.getPrenotazioniOrdinate().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new GestorePrenotazioni(-1));

        Prenotazione p1 = creaSingola("P-1", this.aulaMedia, this.docenteRossi,
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.gestore.inizializza(Arrays.asList(p1, null));
        assertEquals(1, this.gestore.getPrenotazioniOrdinate().size());

        this.gestore.inizializza(null);
        assertTrue(this.gestore.getPrenotazioniOrdinate().isEmpty());
    }

    @Test
    public void testCercaAuleDisponibiliFiltriOrdinamentoEBoundary() throws Exception {
        // Occupa aulaMedia dalle 09:00 alle 11:00
        Prenotazione occupata = creaSingola("P-1", this.aulaMedia, this.docenteRossi,
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.gestore.inizializza(Collections.singletonList(occupata));

        // 1. Ricerca su fascia sovrapposta (10:00-12:00) con capMin=70 ed elettrificata=true:
        // aulaPiccola (40 < 70) esclusa, aulaMedia occupata esclusa, aulaNonElettr esclusa -> resta solo aulaGrande
        List<Aula> dispSovrapposta = this.gestore.cercaAuleDisponibili(
                this.tutteAule, this.lunediBase, LocalTime.of(10, 0), LocalTime.of(12, 0),
                70, true, false);
        assertEquals(Collections.singletonList(this.aulaGrande), dispSovrapposta);

        // 2. Boundary fascia contigua (11:00-13:00): aulaMedia torna libera, ordinata per codice (F2-G1, F2-M1)
        List<Aula> dispContigua = this.gestore.cercaAuleDisponibili(
                this.tutteAule, this.lunediBase, LocalTime.of(11, 0), LocalTime.of(13, 0),
                70, true, false);
        assertEquals(Arrays.asList(this.aulaGrande, this.aulaMedia), dispContigua);

        // 3. Lista aule nulla o vuota
        assertTrue(this.gestore.cercaAuleDisponibili(
                null, this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0), 0, false, false).isEmpty());

        // 4. Precondizioni non rispettate
        assertThrows(ValidazioneException.class, () ->
                this.gestore.cercaAuleDisponibili(this.tutteAule, null, LocalTime.of(9, 0), LocalTime.of(11, 0), 0, false, false));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.cercaAuleDisponibili(this.tutteAule, this.lunediBase, LocalTime.of(11, 0), LocalTime.of(9, 0), 0, false, false));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.cercaAuleDisponibili(this.tutteAule, this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0), -1, false, false));
    }

    @Test
    public void testHasConflittoAulaEDocenteBoundaryFasceContigue() throws Exception {
        Prenotazione p = creaSingola("P-1", this.aulaMedia, this.docenteRossi,
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.gestore.inizializza(Collections.singletonList(p));

        // Fasce contigue -> nessun conflitto
        assertFalse(this.gestore.hasConflittoAula(this.aulaMedia, this.lunediBase, LocalTime.of(7, 0), LocalTime.of(9, 0)));
        assertFalse(this.gestore.hasConflittoAula(this.aulaMedia, this.lunediBase, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertFalse(this.gestore.hasConflittoDocente(this.docenteRossi, this.lunediBase, LocalTime.of(11, 0), LocalTime.of(13, 0)));

        // Sovrapposizione parziale -> conflitto rilevato
        assertTrue(this.gestore.hasConflittoAula(this.aulaMedia, this.lunediBase, LocalTime.of(10, 59), LocalTime.of(12, 0)));
        assertTrue(this.gestore.hasConflittoDocente(this.docenteRossi, this.lunediBase, LocalTime.of(8, 30), LocalTime.of(9, 1)));

        // Precondizioni nulle o orari invertiti
        assertThrows(NullPointerException.class, () ->
                this.gestore.hasConflittoAula(null, this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertThrows(IllegalArgumentException.class, () ->
                this.gestore.hasConflittoDocente(this.docenteRossi, this.lunediBase, LocalTime.of(11, 0), LocalTime.of(11, 0)));
    }

    @Test
    public void testValutaPrenotazioneSingolaCoperturaTuttiGliStatiEBestFit() throws Exception {
        // Stato 1: OK (archivio vuoto, nessuna modifica in memoria dopo la valutazione)
        EsitoPrenotazione esitoOk = this.gestore.valutaPrenotazioneSingola(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Analisi I",
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0), this.tutteAule);
        assertEquals(StatoEsito.OK, esitoOk.getStato());
        assertTrue(esitoOk.isConfermabile());
        assertEquals(1, esitoOk.getPrenotazioniProposte().size());
        assertEquals(this.aulaPiccola, esitoOk.getPrenotazioniProposte().get(0).getAula());
        assertTrue(this.gestore.getPrenotazioniOrdinate().isEmpty());

        // Inserisco occupazione su aulaPiccola da parte di docenteBianchi (09:00-11:00)
        Prenotazione occPiccola = creaSingola("P-1", this.aulaPiccola, this.docenteBianchi,
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.gestore.inizializza(Collections.singletonList(occPiccola));

        // Stato 2: CONFLITTO_DOCENTE (docenteBianchi già impegnato)
        EsitoPrenotazione esitoConflittoDoc = this.gestore.valutaPrenotazioneSingola(
                this.aulaGrande, this.docenteBianchi, this.tipoLezione, "Fisica I",
                this.lunediBase, LocalTime.of(10, 0), LocalTime.of(12, 0), this.tutteAule);
        assertEquals(StatoEsito.CONFLITTO_DOCENTE, esitoConflittoDoc.getStato());
        assertFalse(esitoConflittoDoc.isConfermabile());
        assertEquals(Collections.singletonList(this.lunediBase), esitoConflittoDoc.getDateConflitto());

        // Stato 3: ALTERNATIVA_PROPOSTA con best-fit (aulaPiccola occupata -> sceglie aulaMedia 80 posti prima di aulaGrande 150)
        EsitoPrenotazione esitoAlt = this.gestore.valutaPrenotazioneSingola(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Analisi I",
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0), this.tutteAule);
        assertEquals(StatoEsito.ALTERNATIVA_PROPOSTA, esitoAlt.getStato());
        assertTrue(esitoAlt.isConfermabile());
        assertEquals(this.aulaMedia, esitoAlt.getPrenotazioniProposte().get(0).getAula());

        // Stato 4: NESSUNA_ALTERNATIVA (aulaGrande occupata e nessun'altra aula ha 150 posti + HW)
        Prenotazione occGrande = creaSingola("P-2", this.aulaGrande, this.docenteBianchi,
                this.lunediBase, LocalTime.of(14, 0), LocalTime.of(16, 0));
        this.gestore.inizializza(Collections.singletonList(occGrande));

        EsitoPrenotazione esitoNessuna = this.gestore.valutaPrenotazioneSingola(
                this.aulaGrande, this.docenteRossi, this.tipoLezione, "Lab Avanzato",
                this.lunediBase, LocalTime.of(14, 0), LocalTime.of(16, 0), this.tutteAule);
        assertEquals(StatoEsito.NESSUNA_ALTERNATIVA, esitoNessuna.getStato());
        assertFalse(esitoNessuna.isConfermabile());
        assertTrue(esitoNessuna.getPrenotazioniProposte().isEmpty());

        // Validazione parametri nulli/vuoti
        assertThrows(ValidazioneException.class, () ->
                this.gestore.valutaPrenotazioneSingola(null, this.docenteRossi, this.tipoLezione, "T",
                        this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0), this.tutteAule));
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testValutaPrenotazioneRicorrenteCasoA_OK_ECasoB_SostituzioniPuntualiBoundary() throws Exception {
        LocalDate fineQuattroSettimane = this.lunediBase.plusWeeks(3); // 4 lunedì: 21/12, 28/12, 04/01, 11/01
        Set<DayOfWeek> soloLunedi = EnumSet.of(DayOfWeek.MONDAY);
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        // Errori di validazione ricorrenza (dataFine < dataInizio, giorni vuoti, nessuna occorrenza nell'intervallo)
        assertThrows(ValidazioneException.class, () ->
                this.gestore.valutaPrenotazioneRicorrente(this.aulaPiccola, this.docenteRossi, this.tipoLezione,
                        "Corso", this.lunediBase, this.lunediBase.minusDays(1), soloLunedi, nove, undici, this.tutteAule));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.valutaPrenotazioneRicorrente(this.aulaPiccola, this.docenteRossi, this.tipoLezione,
                        "Corso", this.lunediBase, fineQuattroSettimane, Collections.emptySet(), nove, undici, this.tutteAule));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.valutaPrenotazioneRicorrente(this.aulaPiccola, this.docenteRossi, this.tipoLezione,
                        "Corso", this.lunediBase, this.lunediBase.plusDays(1), EnumSet.of(DayOfWeek.FRIDAY), nove, undici, this.tutteAule));

        // Caso A (0 conflitti): OK con 4 occorrenze legate dallo stesso idSerie
        EsitoPrenotazione esitoOk = this.gestore.valutaPrenotazioneRicorrente(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Corso IS",
                this.lunediBase, fineQuattroSettimane, soloLunedi, nove, undici, this.tutteAule);
        assertEquals(StatoEsito.OK, esitoOk.getStato());
        assertEquals(4, esitoOk.getPrenotazioniProposte().size());
        String idSerie = esitoOk.getPrenotazioniProposte().get(0).getIdSerie();
        assertNotNull(idSerie);
        for (Prenotazione p : esitoOk.getPrenotazioniProposte()) {
            assertEquals(idSerie, p.getIdSerie());
            assertEquals(this.aulaPiccola, p.getAula());
        }

        // Conflitto docente su una delle 4 date -> CONFLITTO_DOCENTE bloccante
        Prenotazione conflittoDoc = creaSingola("P-DOC", this.aulaGrande, this.docenteRossi,
                this.lunediBase.plusWeeks(1), nove, undici);
        this.gestore.inizializza(Collections.singletonList(conflittoDoc));

        EsitoPrenotazione esitoDoc = this.gestore.valutaPrenotazioneRicorrente(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Corso IS",
                this.lunediBase, fineQuattroSettimane, soloLunedi, nove, undici, this.tutteAule);
        assertEquals(StatoEsito.CONFLITTO_DOCENTE, esitoDoc.getStato());
        assertEquals(Collections.singletonList(this.lunediBase.plusWeeks(1)), esitoDoc.getDateConflitto());

        // Caso B (boundary esatto: 3 conflitti == DEFAULT_MAX_CONFLITTI_RICORRENZA): sostituzioni puntuali su aulaMedia
        this.gestore.inizializza(Arrays.asList(
                creaSingola("C-1", this.aulaPiccola, this.docenteBianchi, this.lunediBase, nove, undici),
                creaSingola("C-2", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(1), nove, undici),
                creaSingola("C-3", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(2), nove, undici)
        ));

        EsitoPrenotazione esitoSostPuntuali = this.gestore.valutaPrenotazioneRicorrente(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Corso IS",
                this.lunediBase, fineQuattroSettimane, soloLunedi, nove, undici, this.tutteAule);
        assertEquals(StatoEsito.ALTERNATIVA_PROPOSTA, esitoSostPuntuali.getStato());
        assertEquals(3, esitoSostPuntuali.getDateConflitto().size());
        assertEquals(4, esitoSostPuntuali.getPrenotazioniProposte().size());
        assertEquals(this.aulaMedia, esitoSostPuntuali.getPrenotazioniProposte().get(0).getAula());
        assertEquals(this.aulaPiccola, esitoSostPuntuali.getPrenotazioniProposte().get(3).getAula());

        // Caso B fallito: aulaGrande senza alternative disponibili sulla data occupata -> NESSUNA_ALTERNATIVA
        this.gestore.inizializza(Collections.singletonList(
                creaSingola("C-G1", this.aulaGrande, this.docenteBianchi, this.lunediBase, nove, undici)));

        EsitoPrenotazione esitoBNoAlt = this.gestore.valutaPrenotazioneRicorrente(
                this.aulaGrande, this.docenteRossi, this.tipoLezione, "Lab IS",
                this.lunediBase, fineQuattroSettimane, soloLunedi, nove, undici, this.tutteAule);
        assertEquals(StatoEsito.NESSUNA_ALTERNATIVA, esitoBNoAlt.getStato());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testValutaPrenotazioneRicorrenteCasoC_CambioAulaSerie_ENessunaAlternativa() throws Exception {
        LocalDate fineQuattroSettimane = this.lunediBase.plusWeeks(3); // 4 lunedì
        Set<DayOfWeek> soloLunedi = EnumSet.of(DayOfWeek.MONDAY);
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        // Boundary sopra soglia: 4 conflitti (> 3) su aulaPiccola + 1 conflitto residuo su aulaMedia
        this.gestore.inizializza(Arrays.asList(
                creaSingola("C-1", this.aulaPiccola, this.docenteBianchi, this.lunediBase, nove, undici),
                creaSingola("C-2", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(1), nove, undici),
                creaSingola("C-3", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(2), nove, undici),
                creaSingola("C-4", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(3), nove, undici),
                creaSingola("C-M1", this.aulaMedia, this.docenteBianchi, this.lunediBase.plusWeeks(1), nove, undici)
        ));

        // Caso C con sostituzione residua: adotta aulaMedia come nuova aula base e usa aulaGrande per la settimana 2
        EsitoPrenotazione esitoCambioSerie = this.gestore.valutaPrenotazioneRicorrente(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Corso Algoritmi",
                this.lunediBase, fineQuattroSettimane, soloLunedi, nove, undici, this.tutteAule);
        assertEquals(StatoEsito.ALTERNATIVA_PROPOSTA, esitoCambioSerie.getStato());
        assertEquals(4, esitoCambioSerie.getDateConflitto().size());
        assertEquals(this.aulaMedia, esitoCambioSerie.getPrenotazioniProposte().get(0).getAula());
        assertEquals(this.aulaGrande, esitoCambioSerie.getPrenotazioniProposte().get(1).getAula());
        assertEquals(this.aulaMedia, esitoCambioSerie.getPrenotazioniProposte().get(2).getAula());

        // Caso C senza alcuna aula alternativa idonea (tutte le aule elettrificate occupate nelle 4 date) -> NESSUNA_ALTERNATIVA
        this.gestore.inizializza(Arrays.asList(
                creaSingola("P1", this.aulaPiccola, this.docenteBianchi, this.lunediBase, nove, undici),
                creaSingola("P2", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(1), nove, undici),
                creaSingola("P3", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(2), nove, undici),
                creaSingola("P4", this.aulaPiccola, this.docenteBianchi, this.lunediBase.plusWeeks(3), nove, undici),
                creaSingola("M1", this.aulaMedia, this.docenteBianchi, this.lunediBase, nove, undici),
                creaSingola("M2", this.aulaMedia, this.docenteBianchi, this.lunediBase.plusWeeks(1), nove, undici),
                creaSingola("M3", this.aulaMedia, this.docenteBianchi, this.lunediBase.plusWeeks(2), nove, undici),
                creaSingola("M4", this.aulaMedia, this.docenteBianchi, this.lunediBase.plusWeeks(3), nove, undici),
                creaSingola("G1", this.aulaGrande, this.docenteBianchi, this.lunediBase, nove, undici),
                creaSingola("G2", this.aulaGrande, this.docenteBianchi, this.lunediBase.plusWeeks(1), nove, undici),
                creaSingola("G3", this.aulaGrande, this.docenteBianchi, this.lunediBase.plusWeeks(2), nove, undici),
                creaSingola("G4", this.aulaGrande, this.docenteBianchi, this.lunediBase.plusWeeks(3), nove, undici)
        ));

        EsitoPrenotazione esitoNessunaSerie = this.gestore.valutaPrenotazioneRicorrente(
                this.aulaPiccola, this.docenteRossi, this.tipoLezione, "Corso Algoritmi",
                this.lunediBase, fineQuattroSettimane, soloLunedi, nove, undici, this.tutteAule);
        assertEquals(StatoEsito.NESSUNA_ALTERNATIVA, esitoNessunaSerie.getStato());
    }

    @Test
    public void testRegistraPrenotazioniAtomicitaEControlliConflitto() throws Exception {
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        assertThrows(ValidazioneException.class, () -> this.gestore.registraPrenotazioni(null));
        assertThrows(ValidazioneException.class, () -> this.gestore.registraPrenotazioni(Collections.emptyList()));
        assertThrows(ValidazioneException.class, () -> this.gestore.registraPrenotazioni(Collections.singletonList(null)));

        Prenotazione p1 = creaSingola("P-1", this.aulaMedia, this.docenteRossi, this.lunediBase, nove, undici);
        this.gestore.registraPrenotazioni(Collections.singletonList(p1));
        assertEquals(1, this.gestore.getPrenotazioniOrdinate().size());

        // Verifica atomicità: batch con una prenotazione valida e una in conflitto -> nessuna aggiunta
        Prenotazione valida = creaSingola("P-2", this.aulaGrande, this.docenteBianchi,
                this.lunediBase.plusDays(1), nove, undici);
        Prenotazione conflittoAula = creaSingola("P-3", this.aulaMedia, this.docenteBianchi,
                this.lunediBase, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.registraPrenotazioni(Arrays.asList(valida, conflittoAula)));
        assertEquals(1, this.gestore.getPrenotazioniOrdinate().size());

        // Conflitto docente contro archivio esistente
        Prenotazione conflittoDocente = creaSingola("P-4", this.aulaGrande, this.docenteRossi,
                this.lunediBase, nove, undici);
        assertThrows(ValidazioneException.class, () ->
                this.gestore.registraPrenotazioni(Collections.singletonList(conflittoDocente)));

        // ID duplicato contro archivio esistente
        Prenotazione idDuplicato = creaSingola("P-1", this.aulaGrande, this.docenteBianchi,
                this.lunediBase.plusDays(2), nove, undici);
        assertThrows(ValidazioneException.class, () ->
                this.gestore.registraPrenotazioni(Collections.singletonList(idDuplicato)));

        // Sovrapposizione interna tra due elementi dello stesso batch
        Prenotazione batchA = creaSingola("P-5", this.aulaGrande, this.docenteRossi,
                this.lunediBase.plusDays(3), nove, undici);
        Prenotazione batchB = creaSingola("P-6", this.aulaGrande, this.docenteBianchi,
                this.lunediBase.plusDays(3), LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.registraPrenotazioni(Arrays.asList(batchA, batchB)));
    }

    @Test
    public void testFiltriOrdinamentoECancellazioniSingolaESerieFutura() throws Exception {
        Set<DayOfWeek> lunedi = EnumSet.of(DayOfWeek.MONDAY);
        LocalDate fine = this.lunediBase.plusWeeks(2);
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        Prenotazione singola = creaSingola("P-SING", this.aulaGrande, this.docenteBianchi,
                this.lunediBase.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione ser1 = new Prenotazione("S-1", this.aulaMedia, this.docenteRossi, this.tipoLezione,
                "Corso", this.lunediBase, nove, undici, "SERIE-A", lunedi, fine);
        Prenotazione ser2 = new Prenotazione("S-2", this.aulaMedia, this.docenteRossi, this.tipoLezione,
                "Corso", this.lunediBase.plusWeeks(1), nove, undici, "SERIE-A", lunedi, fine);
        Prenotazione ser3 = new Prenotazione("S-3", this.aulaMedia, this.docenteRossi, this.tipoLezione,
                "Corso", this.lunediBase.plusWeeks(2), nove, undici, "SERIE-A", lunedi, fine);

        this.gestore.inizializza(Arrays.asList(ser3, singola, ser1, ser2));

        // Ordinamento cronologico e filtri case-insensitive
        List<Prenotazione> ordinate = this.gestore.getPrenotazioniOrdinate();
        assertEquals(Arrays.asList(ser1, singola, ser2, ser3), ordinate);
        assertEquals(3, this.gestore.filtraPerAula(" f2-m1 ").size());
        assertEquals(1, this.gestore.filtraPerDocente(" A.BIANCHI@UNISA.IT ").size());
        assertEquals(4, this.gestore.filtraPerAula(null).size());
        assertEquals(4, this.gestore.filtraPerDocente(" ").size());

        // Cancellazione serie futura da S-2: rimuove S-2 e S-3 (2 occorrenze), conserva S-1 (passata) e singola
        assertThrows(ValidazioneException.class, () -> this.gestore.cancellaSerieFutura("P-SING"));
        assertThrows(ElementoNonTrovatoException.class, () -> this.gestore.cancellaSerieFutura("INESISTENTE"));
        assertThrows(ValidazioneException.class, () -> this.gestore.cancellaSerieFutura("  "));

        int rimosse = this.gestore.cancellaSerieFutura("S-2");
        assertEquals(2, rimosse);
        assertEquals(Arrays.asList(ser1, singola), this.gestore.getPrenotazioniOrdinate());

        // Cancellazione singola
        assertThrows(ValidazioneException.class, () -> this.gestore.cancellaSingola(null));
        assertThrows(ElementoNonTrovatoException.class, () -> this.gestore.cancellaSingola("S-2"));

        this.gestore.cancellaSingola("P-SING");
        assertEquals(Collections.singletonList(ser1), this.gestore.getPrenotazioniOrdinate());
    }

    @Test
    public void testContaERimuoviCollegateAulaEDocente() throws Exception {
        Prenotazione p1 = creaSingola("P-1", this.aulaMedia, this.docenteRossi,
                this.lunediBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p2 = creaSingola("P-2", this.aulaMedia, this.docenteBianchi,
                this.lunediBase.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p3 = creaSingola("P-3", this.aulaGrande, this.docenteRossi,
                this.lunediBase.plusDays(2), LocalTime.of(9, 0), LocalTime.of(11, 0));

        this.gestore.inizializza(Arrays.asList(p1, p2, p3));

        assertEquals(0, this.gestore.contaCollegateAula(null));
        assertEquals(0, this.gestore.contaCollegateDocente("  "));

        assertEquals(2, this.gestore.contaCollegateAula("f2-m1"));
        assertEquals(2, this.gestore.rimuoviCollegateAula("F2-M1"));
        assertEquals(0, this.gestore.contaCollegateAula("F2-M1"));

        assertEquals(1, this.gestore.contaCollegateDocente("M.ROSSI@UNISA.IT"));
        assertEquals(1, this.gestore.rimuoviCollegateDocente("m.rossi@unisa.it"));
        assertEquals(0, this.gestore.contaCollegateDocente("m.rossi@unisa.it"));
        assertTrue(this.gestore.getPrenotazioniOrdinate().isEmpty());
    }

    private Prenotazione creaSingola(String id, Aula aula, Docente docente, LocalDate data,
                                     LocalTime inizio, LocalTime fine) throws ValidazioneException {
        return new Prenotazione(id, aula, docente, this.tipoLezione, "Lezione Test", data, inizio, fine);
    }
}