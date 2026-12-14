package prenotazioneaule16.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.DuplicatoException;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.Aula;

public class GestoreAuleTest {

    private GestoreAule gestore;
    private Aula aulaMagna;
    private Aula laboratorio;
    private Aula aulaStudio;

    @BeforeEach
    public void setUp() throws Exception {
        this.gestore = new GestoreAule();
        this.aulaMagna = new Aula("F2-A1", "Aula Magna", "Edificio F2", 1, 150, true, false);
        this.laboratorio = new Aula("F3-L1", "Laboratorio Informatico", "Edificio F3", 0, 40, true, true);
        this.aulaStudio = new Aula("E-10", "Aula Studio", "Edificio E", 2, 80, false, false);
    }

    @Test
    public void testCostruttoreEInizializzaCoperturaDiramazioni() throws Exception {
        assertTrue(this.gestore.getTutteAule().isEmpty());

        // Popolamento iniziale con elemento nullo intercalato (deve essere ignorato)
        this.gestore.inizializza(Arrays.asList(this.aulaMagna, null, this.laboratorio));
        assertEquals(2, this.gestore.getTutteAule().size());

        // Re-inizializzazione con lista null svuota l'archivio in memoria
        this.gestore.inizializza(null);
        assertTrue(this.gestore.getTutteAule().isEmpty());
    }

    @Test
    public void testInserisciAulaOrdinamentoEDuplicatiCaseInsensitive() throws Exception {
        this.gestore.inserisciAula(this.aulaMagna);   // 150 posti
        this.gestore.inserisciAula(this.laboratorio); // 40 posti
        this.gestore.inserisciAula(this.aulaStudio);  // 80 posti

        // Verifica ordinamento naturale crescente per capienza: 40 -> 80 -> 150
        List<Aula> tutte = this.gestore.getTutteAule();
        assertEquals(3, tutte.size());
        assertEquals(this.laboratorio, tutte.get(0));
        assertEquals(this.aulaStudio, tutte.get(1));
        assertEquals(this.aulaMagna, tutte.get(2));

        // Precondizione aula != null
        assertThrows(ValidazioneException.class, () -> this.gestore.inserisciAula(null));

        // Univocità case-insensitive con spazi
        Aula duplicata = new Aula("  f2-a1 ", "Altra Aula", "Edificio F2", 2, 60, false, false);
        assertThrows(DuplicatoException.class, () -> this.gestore.inserisciAula(duplicata));
    }

    @Test
    public void testModificaAulaValidaEErrori() throws Exception {
        this.gestore.inserisciAula(this.aulaMagna);

        Aula aggiornata = new Aula("f2-a1", "Aula Magna Rinnovata", "Edificio F2", 1, 180, true, true);
        this.gestore.modificaAula(aggiornata);

        Optional<Aula> trovata = this.gestore.cercaPerCodice("F2-A1");
        assertTrue(trovata.isPresent());
        assertEquals("Aula Magna Rinnovata", trovata.get().getNome());
        assertEquals(180, trovata.get().getCapienza());
        assertTrue(trovata.get().isPostazioniHardware());

        // Casi di errore
        assertThrows(ValidazioneException.class, () -> this.gestore.modificaAula(null));

        Aula inesistente = new Aula("X-99", "Aula Inesistente", "Edificio X", 0, 30, false, false);
        assertThrows(ElementoNonTrovatoException.class, () -> this.gestore.modificaAula(inesistente));
    }

    @Test
    public void testRimuoviAulaValidaEErrori() throws Exception {
        this.gestore.inserisciAula(this.aulaMagna);
        this.gestore.inserisciAula(this.laboratorio);

        // Rimozione case-insensitive con spazi
        this.gestore.rimuoviAula("  f2-a1 ");
        assertFalse(this.gestore.cercaPerCodice("F2-A1").isPresent());
        assertEquals(1, this.gestore.getTutteAule().size());

        // Parametri nulli o vuoti
        assertThrows(ValidazioneException.class, () -> this.gestore.rimuoviAula(null));
        assertThrows(ValidazioneException.class, () -> this.gestore.rimuoviAula("   "));

        // Rimozione di codice già rimosso o inesistente
        assertThrows(ElementoNonTrovatoException.class, () -> this.gestore.rimuoviAula("F2-A1"));
    }

    @Test
    public void testCercaPerCodice() throws Exception {
        this.gestore.inserisciAula(this.aulaMagna);

        assertFalse(this.gestore.cercaPerCodice(null).isPresent());
        assertFalse(this.gestore.cercaPerCodice("  ").isPresent());
        assertFalse(this.gestore.cercaPerCodice("NON-ESISTE").isPresent());

        Optional<Aula> esito = this.gestore.cercaPerCodice(" f2-a1 ");
        assertTrue(esito.isPresent());
        assertEquals(this.aulaMagna, esito.get());
    }

    @Test
    public void testCercaAuleFiltriMultipliEValoriLimite() throws Exception {
        this.gestore.inizializza(Arrays.asList(this.aulaMagna, this.laboratorio, this.aulaStudio));

        // 1. Nessun filtro attivo (null, stringhe vuote, capienza <= 0) -> tutte le aule ordinate
        List<Aula> tutte = this.gestore.cercaAule(null, "   ", 0, null, false);
        assertEquals(Arrays.asList(this.laboratorio, this.aulaStudio, this.aulaMagna), tutte);

        // 2. Filtro sottostringa codice (case-insensitive)
        List<Aula> perCodice = this.gestore.cercaAule(" f3 ", null, null, null, null);
        assertEquals(Collections.singletonList(this.laboratorio), perCodice);

        // 3. Filtro sottostringa nome (case-insensitive) -> restituisce Aula Studio (80) e Aula Magna (150)
        List<Aula> perNome = this.gestore.cercaAule(null, "AULA", null, null, null);
        assertEquals(Arrays.asList(this.aulaStudio, this.aulaMagna), perNome);

        // 4. Boundary sulla capienza minima: 80 include aulaStudio, 81 la esclude
        assertEquals(Arrays.asList(this.aulaStudio, this.aulaMagna),
                this.gestore.cercaAule(null, null, 80, null, null));
        assertEquals(Collections.singletonList(this.aulaMagna),
                this.gestore.cercaAule(null, null, 81, null, null));

        // 5. Filtri dotazioni (elettrificata e postazioni hardware)
        assertEquals(Arrays.asList(this.laboratorio, this.aulaMagna),
                this.gestore.cercaAule(null, null, null, true, null));
        assertEquals(Collections.singletonList(this.laboratorio),
                this.gestore.cercaAule(null, null, null, true, true));

        // 6. Combinazione senza risultati
        assertTrue(this.gestore.cercaAule("E-10", null, null, true, null).isEmpty());
    }
}