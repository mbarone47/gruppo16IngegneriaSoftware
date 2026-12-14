package prenotazioneaule16.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.ValidazioneException;

public class DocenteTest {

    private Docente docenteStandard;

    @BeforeEach
    public void setUp() throws Exception {
        this.docenteStandard = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCostruttoreValidoENormalizzazioneTrim() throws Exception {
        Docente d1 = new Docente("  a.bianchi@studenti.unisa.it ", " Anna ", " Bianchi ");
        assertEquals("a.bianchi@studenti.unisa.it", d1.getEmailIstituzionale());
        assertEquals("Anna", d1.getNome());
        assertEquals("Bianchi", d1.getCognome());

        // Formato minimo utente@dominio previsto dalla specifica
        Docente d2 = new Docente("lverdi@unisa", "Luca", "Verdi");
        assertEquals("lverdi@unisa", d2.getEmailIstituzionale());
    }

    @Test
    public void testCostruttoreCampiNulliOVuotiSollevaValidazione() {
        assertThrows(ValidazioneException.class, () -> new Docente(null, "Mario", "Rossi"));
        assertThrows(ValidazioneException.class, () -> new Docente("   ", "Mario", "Rossi"));

        assertThrows(ValidazioneException.class, () -> new Docente("m.rossi@unisa.it", null, "Rossi"));
        assertThrows(ValidazioneException.class, () -> new Docente("m.rossi@unisa.it", "  ", "Rossi"));

        assertThrows(ValidazioneException.class, () -> new Docente("m.rossi@unisa.it", "Mario", null));
        assertThrows(ValidazioneException.class, () -> new Docente("m.rossi@unisa.it", "Mario", ""));
    }

    @Test
    public void testCostruttoreEmailFormatoNonValidoSollevaValidazione() {
        String[] emailNonValide = {
            "m.rossi.unisa.it",       // manca '@'
            "@unisa.it",              // parte locale assente
            "m.rossi@",               // dominio assente
            "m. rossi@unisa.it",      // spazio interno
            "m.rossi@unisa.",         // punto finale nel dominio
            "m.rossi@unisa..it",      // doppio punto consecutivo
            "m@rossi@unisa.it"        // doppia '@'
        };

        for (String email : emailNonValide) {
            assertThrows(ValidazioneException.class,
                    () -> new Docente(email, "Mario", "Rossi"),
                    "Doveva sollevare ValidazioneException per: " + email);
        }
    }

    @Test
    public void testSettersValidiEInvalidi() throws Exception {
        this.docenteStandard.setNome("  Mariano ");
        this.docenteStandard.setCognome(" Russo ");
        this.docenteStandard.setEmailIstituzionale(" m.russo@unisa.it ");

        assertEquals("Mariano", this.docenteStandard.getNome());
        assertEquals("Russo", this.docenteStandard.getCognome());
        assertEquals("m.russo@unisa.it", this.docenteStandard.getEmailIstituzionale());

        assertThrows(ValidazioneException.class, () -> this.docenteStandard.setNome(" "));
        assertThrows(ValidazioneException.class, () -> this.docenteStandard.setCognome(null));
        assertThrows(ValidazioneException.class, () -> this.docenteStandard.setEmailIstituzionale("non-valida"));
    }

    @Test
    public void testCompareToOrdinamentoCompletoECasiLimite() throws Exception {
        Docente altroCognome = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        Docente stessoCognomeAltroNome = new Docente("a.rossi@unisa.it", "Alberto", "rossi");
        Docente stessoNomeCognomeAltraEmail = new Docente("a.m.rossi@unisa.it", "mario", "ROSSI");
        Docente identico = new Docente("M.ROSSI@UNISA.IT", "MARIO", "rossi");

        // Ramo 1: cognome diverso
        assertTrue(altroCognome.compareTo(this.docenteStandard) < 0);
        assertTrue(this.docenteStandard.compareTo(altroCognome) > 0);

        // Ramo 2: stesso cognome, nome diverso (case-insensitive)
        assertTrue(stessoCognomeAltroNome.compareTo(this.docenteStandard) < 0);

        // Ramo 3: stesso cognome e nome, email diversa (case-insensitive)
        assertTrue(stessoNomeCognomeAltraEmail.compareTo(this.docenteStandard) < 0);

        // Parità completa
        assertEquals(0, this.docenteStandard.compareTo(identico));

        // Precondizione altro != null
        assertThrows(NullPointerException.class, () -> this.docenteStandard.compareTo(null));
    }

    @Test
    public void testEqualsEHashCodeCaseInsensitive() throws Exception {
        Docente stessaEmailMaiuscolo = new Docente("M.ROSSI@UNISA.IT", "Marco", "Verdi");
        Docente emailDiversa = new Docente("m.rossi2@unisa.it", "Mario", "Rossi");

        assertEquals(this.docenteStandard, this.docenteStandard);
        assertEquals(this.docenteStandard, stessaEmailMaiuscolo);
        assertEquals(this.docenteStandard.hashCode(), stessaEmailMaiuscolo.hashCode());
        assertNotEquals(this.docenteStandard, emailDiversa);
        assertNotEquals(this.docenteStandard, null);
        assertNotEquals(this.docenteStandard, "m.rossi@unisa.it");
    }

    @Test
    public void testToString() {
        assertEquals("Rossi Mario (m.rossi@unisa.it)", this.docenteStandard.toString());
    }
}