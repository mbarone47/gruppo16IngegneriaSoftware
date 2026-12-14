package prenotazioneaule16.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ValidazioneException;

public class AulaTest {

    private Aula aulaStandard;

    @BeforeEach
    public void setUp() throws Exception {
        this.aulaStandard = new Aula("F2-A1", "Aula Magna", "Edificio F2", 1, 100, true, false);
    }

    @Test
    public void testCostruttoreValidoENormalizzazioneTrim() throws Exception {
        Aula aula = new Aula("  LAB-1 ", " Laboratorio Info ", " Edificio F3 ", -1, 1, false, true);

        assertEquals("LAB-1", aula.getCodice());
        assertEquals("Laboratorio Info", aula.getNome());
        assertEquals("Edificio F3", aula.getEdificio());
        assertEquals(-1, aula.getPiano());
        assertEquals(1, aula.getCapienza());
        assertFalse(aula.isElettrificata());
        assertTrue(aula.isPostazioniHardware());
    }

    @Test
    public void testCostruttoreParametriInvalidiSollevaValidazione() {
        // Codice nullo o vuoto
        assertThrows(ValidazioneException.class, () ->
                new Aula(null, "Aula 1", "F2", 0, 50, false, false));
        assertThrows(ValidazioneException.class, () ->
                new Aula("   ", "Aula 1", "F2", 0, 50, false, false));

        // Nome nullo o vuoto
        assertThrows(ValidazioneException.class, () ->
                new Aula("A1", null, "F2", 0, 50, false, false));
        assertThrows(ValidazioneException.class, () ->
                new Aula("A1", "", "F2", 0, 50, false, false));

        // Edificio nullo o vuoto
        assertThrows(ValidazioneException.class, () ->
                new Aula("A1", "Aula 1", null, 0, 50, false, false));
        assertThrows(ValidazioneException.class, () ->
                new Aula("A1", "Aula 1", "  ", 0, 50, false, false));

        // Boundary capienza <= 0 (0 e valore negativo)
        assertThrows(ValidazioneException.class, () ->
                new Aula("A1", "Aula 1", "F2", 0, 0, false, false));
        assertThrows(ValidazioneException.class, () ->
                new Aula("A1", "Aula 1", "F2", 0, -10, false, false));
    }

    @Test
    public void testSoddisfaRequisitiCoperturaDiramazioniEBoundary() throws Exception {
        // Caso limite capienzaMin == capienza (100) e dotazioni compatibili -> true
        assertTrue(this.aulaStandard.soddisfaRequisiti(100, true, false));
        assertTrue(this.aulaStandard.soddisfaRequisiti(0, false, false));

        // Ramo 1: capienza insufficiente (boundary capienza + 1) -> false
        assertFalse(this.aulaStandard.soddisfaRequisiti(101, false, false));

        // Ramo 2: richiesta elettrificazione su aula non elettrificata -> false
        Aula nonElettrificata = new Aula("A2", "Aula 2", "F2", 0, 80, false, true);
        assertFalse(nonElettrificata.soddisfaRequisiti(50, true, false));

        // Ramo 3: richieste postazioni hardware su aula senza PC -> false
        assertFalse(this.aulaStandard.soddisfaRequisiti(50, false, true));
    }

    @Test
    public void testSettersValidiEInvalidi() throws Exception {
        this.aulaStandard.setNome("  Aula Sud ");
        this.aulaStandard.setEdificio(" Edificio E ");
        this.aulaStandard.setPiano(2);
        this.aulaStandard.setCapienza(1);
        this.aulaStandard.setElettrificata(false);
        this.aulaStandard.setPostazioniHardware(true);

        assertEquals("Aula Sud", this.aulaStandard.getNome());
        assertEquals("Edificio E", this.aulaStandard.getEdificio());
        assertEquals(2, this.aulaStandard.getPiano());
        assertEquals(1, this.aulaStandard.getCapienza());
        assertFalse(this.aulaStandard.isElettrificata());
        assertTrue(this.aulaStandard.isPostazioniHardware());

        assertThrows(ValidazioneException.class, () -> this.aulaStandard.setNome(" "));
        assertThrows(ValidazioneException.class, () -> this.aulaStandard.setEdificio(null));
        assertThrows(ValidazioneException.class, () -> this.aulaStandard.setCapienza(0));
    }

    @Test
    public void testCompareToOrdinamentoCapienzaECodice() throws Exception {
        Aula piccola = new Aula("Z9", "Piccola", "F2", 0, 40, false, false);
        Aula pariCapienzaPrima = new Aula("a1", "Prima", "F2", 0, 100, false, false);
        Aula pariCapienzaUguale = new Aula("f2-a1", "Duplicata", "F3", 2, 100, false, false);

        assertTrue(piccola.compareTo(this.aulaStandard) < 0);
        assertTrue(this.aulaStandard.compareTo(piccola) > 0);
        assertTrue(pariCapienzaPrima.compareTo(this.aulaStandard) < 0);
        assertEquals(0, this.aulaStandard.compareTo(pariCapienzaUguale));
        assertThrows(NullPointerException.class, () -> this.aulaStandard.compareTo(null));
    }

    @Test
    public void testEqualsEHashCodeCaseInsensitive() throws Exception {
        Aula stessaAulaMinuscolo = new Aula("f2-a1", "Altro Nome", "Altro Edificio", 3, 250, false, true);
        Aula aulaDiversa = new Aula("F2-A2", "Aula Magna", "Edificio F2", 1, 100, true, false);

        assertEquals(this.aulaStandard, this.aulaStandard);
        assertEquals(this.aulaStandard, stessaAulaMinuscolo);
        assertEquals(this.aulaStandard.hashCode(), stessaAulaMinuscolo.hashCode());
        assertNotEquals(this.aulaStandard, aulaDiversa);
        assertNotEquals(this.aulaStandard, null);
        assertNotEquals(this.aulaStandard, "F2-A1");
    }

    @Test
    public void testToString() {
        assertEquals("F2-A1 - Aula Magna (Edificio F2, piano 1, 100 posti)", this.aulaStandard.toString());
    }
}