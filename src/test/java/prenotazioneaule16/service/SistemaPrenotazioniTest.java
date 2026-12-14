package prenotazioneaule16.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ArchivioIOException;
import prenotazioneaule16.exception.DuplicatoException;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.ArchivioDati;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.EsitoPrenotazione;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.StatoEsito;
import prenotazioneaule16.model.TipoAttivita;
import prenotazioneaule16.persistence.ArchivioRepository;

public class SistemaPrenotazioniTest {

    /**
     * Test Stub di ArchivioRepository per isolare la facciata applicativa dal file system.
     */
    private static class ArchivioRepositoryStub implements ArchivioRepository {
        private ArchivioDati archivioCorrente;
        private int conteggioSalvataggi;
        private boolean simulaErroreCaricamento;
        private boolean simulaErroreSalvataggio;

        public ArchivioRepositoryStub() {
            this.archivioCorrente = new ArchivioDati();
            this.conteggioSalvataggi = 0;
            this.simulaErroreCaricamento = false;
            this.simulaErroreSalvataggio = false;
        }

        public void setArchivioIniziale(ArchivioDati archivio) {
            this.archivioCorrente = archivio;
        }

        public ArchivioDati getUltimoArchivioSalvato() {
            return this.archivioCorrente;
        }

        public int getConteggioSalvataggi() {
            return this.conteggioSalvataggi;
        }

        public void setSimulaErroreCaricamento(boolean simulaErroreCaricamento) {
            this.simulaErroreCaricamento = simulaErroreCaricamento;
        }

        public void setSimulaErroreSalvataggio(boolean simulaErroreSalvataggio) {
            this.simulaErroreSalvataggio = simulaErroreSalvataggio;
        }

        @Override
        public ArchivioDati carica() throws ArchivioIOException {
            if (this.simulaErroreCaricamento) {
                throw new ArchivioIOException("Errore simulato in lettura archivio.");
            }
            return this.archivioCorrente;
        }

        @Override
        public void salva(ArchivioDati archivio) throws ArchivioIOException {
            if (this.simulaErroreSalvataggio) {
                throw new ArchivioIOException("Errore simulato in scrittura archivio.");
            }
            this.archivioCorrente = archivio;
            this.conteggioSalvataggi++;
        }
    }

    private ArchivioRepositoryStub repositoryStub;
    private SistemaPrenotazioni sistema;
    private Aula aulaF2;
    private Aula aulaF3;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private TipoAttivita tipoLezione;
    private LocalDate dataBase;

    @BeforeEach
    public void setUp() throws Exception {
        this.repositoryStub = new ArchivioRepositoryStub();
        this.sistema = new SistemaPrenotazioni(this.repositoryStub);

        this.aulaF2 = new Aula("F2-A1", "Aula Magna", "Edificio F2", 1, 120, true, false);
        this.aulaF3 = new Aula("F3-L1", "Laboratorio Info", "Edificio F3", 0, 50, true, true);
        this.docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        this.docenteBianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        this.tipoLezione = TipoAttivita.values()[0];
        this.dataBase = LocalDate.of(2026, 12, 21);
    }

    @Test
    public void testCostruttoreConRepositoryNullSollevaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> new SistemaPrenotazioni(null));
    }

    @Test
    public void testCaricaESalvaArchivioConStubEPropagazioneErroreIO() throws Exception {
        Prenotazione p = new Prenotazione("P-1", this.aulaF2, this.docenteRossi, this.tipoLezione,
                "Ingegneria del Software", this.dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        ArchivioDati iniziale = new ArchivioDati(
                Collections.singletonList(this.aulaF2),
                Collections.singletonList(this.docenteRossi),
                Collections.singletonList(p));
        this.repositoryStub.setArchivioIniziale(iniziale);

        // Caricamento iniziale
        this.sistema.caricaArchivio();
        assertEquals(1, this.sistema.getTutteAule().size());
        assertEquals(1, this.sistema.getDocentiOrdinati().size());
        assertEquals(1, this.sistema.getPrenotazioniOrdinate().size());

        // Salvataggio esplicito
        this.sistema.salvaArchivio();
        assertEquals(1, this.repositoryStub.getConteggioSalvataggi());
        assertEquals(1, this.repositoryStub.getUltimoArchivioSalvato().getPrenotazioni().size());

        // Simulazione errori I/O dal repository
        this.repositoryStub.setSimulaErroreCaricamento(true);
        assertThrows(ArchivioIOException.class, () -> this.sistema.caricaArchivio());

        this.repositoryStub.setSimulaErroreSalvataggio(true);
        assertThrows(ArchivioIOException.class, () -> this.sistema.salvaArchivio());
    }

    @Test
    public void testGestioneAnagraficaAuleEDocentiConPersistenzaAutomatica() throws Exception {
        // Inserimento aule e docenti -> ogni operazione invoca salvaArchivio()
        this.sistema.inserisciAula(this.aulaF2);
        this.sistema.inserisciAula(this.aulaF3);
        this.sistema.inserisciDocente(this.docenteRossi);
        this.sistema.inserisciDocente(this.docenteBianchi);

        assertEquals(4, this.repositoryStub.getConteggioSalvataggi());
        assertEquals(2, this.repositoryStub.getUltimoArchivioSalvato().getAule().size());
        assertEquals(2, this.repositoryStub.getUltimoArchivioSalvato().getDocenti().size());

        // Duplicati non salvano su persistenza
        assertThrows(DuplicatoException.class, () -> this.sistema.inserisciAula(this.aulaF2));
        assertThrows(DuplicatoException.class, () -> this.sistema.inserisciDocente(this.docenteRossi));
        assertEquals(4, this.repositoryStub.getConteggioSalvataggi());

        // Modifica aula e docente
        Aula aulaF2Aggiornata = new Aula("F2-A1", "Aula Magna Rinnovata", "Edificio F2", 1, 150, true, true);
        this.sistema.modificaAula(aulaF2Aggiornata);
        assertEquals("Aula Magna Rinnovata", this.sistema.cercaAulaPerCodice("f2-a1").get().getNome());
        assertEquals(1, this.sistema.cercaAule(null, "Rinnovata", 100, true, true).size());

        Docente rossiAggiornato = new Docente("m.rossi@unisa.it", "Mariano", "Rossi");
        this.sistema.modificaDocente("m.rossi@unisa.it", rossiAggiornato);
        assertEquals("Mariano", this.sistema.cercaDocentePerEmail("M.ROSSI@UNISA.IT").get().getNome());
        assertEquals(1, this.sistema.cercaDocentiPerCognome("Rossi").size());
        assertEquals(6, this.repositoryStub.getConteggioSalvataggi());
    }

    @Test
    public void testFlussoValutazioneConfermaRicorrenzaECancellazioni() throws Exception {
        this.sistema.inserisciAula(this.aulaF2);
        this.sistema.inserisciAula(this.aulaF3);
        this.sistema.inserisciDocente(this.docenteRossi);
        this.sistema.inserisciDocente(this.docenteBianchi);
        int salvataggiIniziali = this.repositoryStub.getConteggioSalvataggi();

        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        // Ricerca disponibilità e valutazione preventiva NON devono alterare l'archivio né salvare
        assertEquals(2, this.sistema.cercaAuleDisponibili(this.dataBase, nove, undici, 40, true, false).size());

        EsitoPrenotazione esitoSingola = this.sistema.valutaPrenotazioneSingola(
                this.aulaF2, this.docenteRossi, this.tipoLezione, "Seminario IS",
                this.dataBase, nove, undici);
        assertEquals(StatoEsito.OK, esitoSingola.getStato());
        assertTrue(this.sistema.getPrenotazioniOrdinate().isEmpty());
        assertEquals(salvataggiIniziali, this.repositoryStub.getConteggioSalvataggi());

        // Conferma prenotazione singola -> consolida in memoria e salva su stub
        this.sistema.confermaPrenotazioni(esitoSingola.getPrenotazioniProposte());
        assertEquals(1, this.sistema.getPrenotazioniOrdinate().size());
        assertEquals(salvataggiIniziali + 1, this.repositoryStub.getConteggioSalvataggi());

        // Valutazione e conferma serie ricorrente su 3 lunedì su aulaF3
        Set<DayOfWeek> lunedi = EnumSet.of(DayOfWeek.MONDAY);
        EsitoPrenotazione esitoRicorrente = this.sistema.valutaPrenotazioneRicorrente(
                this.aulaF3, this.docenteBianchi, this.tipoLezione, "Lab Algoritmi",
                this.dataBase, this.dataBase.plusWeeks(2), lunedi, nove, undici);
        assertEquals(StatoEsito.OK, esitoRicorrente.getStato());
        this.sistema.confermaPrenotazioni(esitoRicorrente.getPrenotazioniProposte());

        assertEquals(4, this.sistema.getPrenotazioniOrdinate().size());
        assertEquals(1, this.sistema.filtraPerAula("F2-A1").size());
        assertEquals(3, this.sistema.filtraPerDocente("a.bianchi@unisa.it").size());

        // Cancellazione serie futura dalla seconda occorrenza (elimina 2 occorrenze su 3)
        String idSecondaOccorrenza = this.sistema.filtraPerAula("F3-L1").get(1).getIdPrenotazione();
        int rimosseSerie = this.sistema.cancellaSerieFutura(idSecondaOccorrenza);
        assertEquals(2, rimosseSerie);
        assertEquals(2, this.sistema.getPrenotazioniOrdinate().size());

        // Cancellazione singola dell'occorrenza rimanente su F3-L1
        String idPrimaOccorrenza = this.sistema.filtraPerAula("F3-L1").get(0).getIdPrenotazione();
        this.sistema.cancellaSingola(idPrimaOccorrenza);
        assertEquals(1, this.sistema.getPrenotazioniOrdinate().size());
        assertEquals(1, this.repositoryStub.getUltimoArchivioSalvato().getPrenotazioni().size());
    }

    @Test
    public void testCancellaAulaEDocenteConEliminazioneACascataEPrecondizioni() throws Exception {
        this.sistema.inserisciAula(this.aulaF2);
        this.sistema.inserisciAula(this.aulaF3);
        this.sistema.inserisciDocente(this.docenteRossi);
        this.sistema.inserisciDocente(this.docenteBianchi);

        Prenotazione p1 = new Prenotazione("P-1", this.aulaF2, this.docenteRossi, this.tipoLezione,
                "Lezione 1", this.dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p2 = new Prenotazione("P-2", this.aulaF2, this.docenteBianchi, this.tipoLezione,
                "Lezione 2", this.dataBase.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p3 = new Prenotazione("P-3", this.aulaF3, this.docenteRossi, this.tipoLezione,
                "Lezione 3", this.dataBase.plusDays(2), LocalTime.of(9, 0), LocalTime.of(11, 0));
        this.sistema.confermaPrenotazioni(Arrays.asList(p1, p2, p3));

        // Precondizioni e rami di errore di cancellaAula
        assertThrows(ValidazioneException.class, () -> this.sistema.cancellaAula(null));
        assertThrows(ValidazioneException.class, () -> this.sistema.cancellaAula("   "));
        assertThrows(ElementoNonTrovatoException.class, () -> this.sistema.cancellaAula("INESISTENTE"));

        // Cancellazione aulaF2 con eliminazione a cascata di p1 e p2
        assertEquals(2, this.sistema.contaPrenotazioniCollegateAula("F2-A1"));
        int rimosseAula = this.sistema.cancellaAula("f2-a1");
        assertEquals(2, rimosseAula);
        assertFalse(this.sistema.cercaAulaPerCodice("F2-A1").isPresent());
        assertEquals(1, this.sistema.getPrenotazioniOrdinate().size());

        // Precondizioni e rami di errore di cancellaDocente
        assertThrows(ValidazioneException.class, () -> this.sistema.cancellaDocente(null));
        assertThrows(ValidazioneException.class, () -> this.sistema.cancellaDocente("  "));
        assertThrows(ElementoNonTrovatoException.class, () -> this.sistema.cancellaDocente("assente@unisa.it"));

        // Cancellazione docenteRossi con eliminazione a cascata di p3
        assertEquals(1, this.sistema.contaPrenotazioniCollegateDocente("m.rossi@unisa.it"));
        int rimosseDocente = this.sistema.cancellaDocente("M.ROSSI@UNISA.IT");
        assertEquals(1, rimosseDocente);
        assertFalse(this.sistema.cercaDocentePerEmail("m.rossi@unisa.it").isPresent());
        assertTrue(this.sistema.getPrenotazioniOrdinate().isEmpty());
        assertTrue(this.repositoryStub.getUltimoArchivioSalvato().getPrenotazioni().isEmpty());
    }
}