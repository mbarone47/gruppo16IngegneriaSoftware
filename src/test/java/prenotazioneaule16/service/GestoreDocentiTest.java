package prenotazioneaule16.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule16.exception.DuplicatoException;
import prenotazioneaule16.exception.ElementoNonTrovatoException;
import prenotazioneaule16.exception.ValidazioneException;
import prenotazioneaule16.model.Docente;

public class GestoreDocentiTest {

    private GestoreDocenti gestore;

    @BeforeEach
    public void setUp() {
        this.gestore = new GestoreDocenti();
    }

    @Test
    public void testInserisciDocenteValidoEOrdinamento() throws Exception {
        Docente d1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");

        gestore.inserisciDocente(d1);
        gestore.inserisciDocente(d2);

        List<Docente> ordinati = gestore.getDocentiOrdinati();
        assertEquals(2, ordinati.size());
        assertEquals("Bianchi", ordinati.get(0).getCognome());
        assertEquals("Rossi", ordinati.get(1).getCognome());
    }

    @Test
    public void testInserisciDocenteNulloSollevaValidazione() {
        assertThrows(ValidazioneException.class, () -> gestore.inserisciDocente(null));
    }

    @Test
    public void testInserisciDocenteDuplicatoCaseInsensitive() throws Exception {
        gestore.inserisciDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        assertThrows(DuplicatoException.class, () ->
                gestore.inserisciDocente(new Docente("M.ROSSI@UNISA.IT", "Marco", "Rossi")));
    }

    @Test
    public void testModificaDocenteInPlaceECambioEmail() throws Exception {
        Docente originale = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        gestore.inserisciDocente(originale);

        Docente aggiornato = new Docente("mario.rossi@unisa.it", "Mariano", "Rossi");
        gestore.modificaDocente("m.rossi@unisa.it", aggiornato);

        Optional<Docente> trovato = gestore.cercaPerEmail("mario.rossi@unisa.it");
        assertTrue(trovato.isPresent());
        assertSame(originale, trovato.get()); // verifica aggiornamento in-place
        assertEquals("Mariano", trovato.get().getNome());
        assertFalse(gestore.cercaPerEmail("m.rossi@unisa.it").isPresent());
    }

    @Test
    public void testModificaDocenteVersoEmailGiaEsistenteSollevaDuplicato() throws Exception {
        gestore.inserisciDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        gestore.inserisciDocente(new Docente("a.bianchi@unisa.it", "Anna", "Bianchi"));

        Docente conflitto = new Docente("a.bianchi@unisa.it", "Mario", "Rossi");
        assertThrows(DuplicatoException.class, () ->
                gestore.modificaDocente("m.rossi@unisa.it", conflitto));
    }

    @Test
    public void testModificaDocenteInesistenteSollevaElementoNonTrovato() throws Exception {
        Docente aggiornato = new Docente("nuovo@unisa.it", "Luca", "Verdi");
        assertThrows(ElementoNonTrovatoException.class, () ->
                gestore.modificaDocente("assente@unisa.it", aggiornato));
    }

    @Test
    public void testCercaPerCognomeParzialeEAssente() throws Exception {
        gestore.inserisciDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        gestore.inserisciDocente(new Docente("l.rossini@unisa.it", "Luca", "Rossini"));
        gestore.inserisciDocente(new Docente("a.bianchi@unisa.it", "Anna", "Bianchi"));

        assertEquals(2, gestore.cercaPerCognome("ross").size());
        assertTrue(gestore.cercaPerCognome("Zeta").isEmpty());
    }

    @Test
    public void testRimuoviDocenteEsistenteEInesistente() throws Exception {
        gestore.inserisciDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        gestore.rimuoviDocente("m.rossi@unisa.it");

        assertTrue(gestore.getDocentiOrdinati().isEmpty());
        assertThrows(ElementoNonTrovatoException.class, () ->
                gestore.rimuoviDocente("m.rossi@unisa.it"));
    }
}