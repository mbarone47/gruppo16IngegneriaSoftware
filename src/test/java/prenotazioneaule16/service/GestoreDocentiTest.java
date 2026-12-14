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
import prenotazioneaule16.model.Docente;

public class GestoreDocentiTest {

    private GestoreDocenti gestore;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private Docente docenteRossiAlberto;

    @BeforeEach
    public void setUp() throws Exception {
        this.gestore = new GestoreDocenti();
        this.docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        this.docenteBianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        this.docenteRossiAlberto = new Docente("a.rossi@unisa.it", "Alberto", "Rossi");
    }

    @Test
    public void testCostruttoreEInizializzaCoperturaDiramazioni() {
        assertTrue(this.gestore.getDocentiOrdinati().isEmpty());

        // Popolamento iniziale con elemento nullo intercalato (deve essere ignorato)
        this.gestore.inizializza(Arrays.asList(this.docenteRossi, null, this.docenteBianchi));
        assertEquals(2, this.gestore.getDocentiOrdinati().size());

        // Re-inizializzazione con lista null svuota l'archivio in memoria
        this.gestore.inizializza(null);
        assertTrue(this.gestore.getDocentiOrdinati().isEmpty());
    }

    @Test
    public void testInserisciDocenteOrdinamentoEDuplicatiCaseInsensitive() throws Exception {
        this.gestore.inserisciDocente(this.docenteRossi);
        this.gestore.inserisciDocente(this.docenteBianchi);
        this.gestore.inserisciDocente(this.docenteRossiAlberto);

        // Verifica ordinamento alfabetico per cognome e poi per nome:
        // Bianchi Anna -> Rossi Alberto -> Rossi Mario
        List<Docente> ordinati = this.gestore.getDocentiOrdinati();
        assertEquals(3, ordinati.size());
        assertEquals(this.docenteBianchi, ordinati.get(0));
        assertEquals(this.docenteRossiAlberto, ordinati.get(1));
        assertEquals(this.docenteRossi, ordinati.get(2));

        // Precondizione docente != null
        assertThrows(ValidazioneException.class, () -> this.gestore.inserisciDocente(null));

        // Univocità case-insensitive dell'e-mail istituzionale
        Docente duplicato = new Docente("  M.ROSSI@UNISA.IT ", "Marco", "Rossi");
        assertThrows(DuplicatoException.class, () -> this.gestore.inserisciDocente(duplicato));
    }

    @Test
    public void testModificaDocenteStessaEmailECambioEmail() throws Exception {
        this.gestore.inserisciDocente(this.docenteRossi);
        this.gestore.inserisciDocente(this.docenteBianchi);

        // Ramo 1: modifica anagrafica mantenendo la stessa chiave e-mail (solo cambio maiuscole/minuscole)
        Docente aggiornaAnagrafica = new Docente("M.ROSSI@UNISA.IT", "Mariano", "Rossi-Verdi");
        this.gestore.modificaDocente(" m.rossi@unisa.it ", aggiornaAnagrafica);

        Optional<Docente> trovatoStessaChiave = this.gestore.cercaPerEmail("m.rossi@unisa.it");
        assertTrue(trovatoStessaChiave.isPresent());
        // Verifica aggiornamento in-place dell'istanza esistente (preserva i riferimenti nelle prenotazioni)
        assertSame(this.docenteRossi, trovatoStessaChiave.get());
        assertEquals("Mariano", trovatoStessaChiave.get().getNome());
        assertEquals("Rossi-Verdi", trovatoStessaChiave.get().getCognome());
        assertEquals("M.ROSSI@UNISA.IT", trovatoStessaChiave.get().getEmailIstituzionale());

        // Ramo 2: modifica con cambio effettivo dell'e-mail istituzionale
        Docente aggiornaEmail = new Docente("mariano.rossiverdi@unisa.it", "Mariano", "Rossi-Verdi");
        this.gestore.modificaDocente("m.rossi@unisa.it", aggiornaEmail);

        assertFalse(this.gestore.cercaPerEmail("m.rossi@unisa.it").isPresent());
        Optional<Docente> trovatoNuovaChiave = this.gestore.cercaPerEmail("mariano.rossiverdi@unisa.it");
        assertTrue(trovatoNuovaChiave.isPresent());
        assertSame(this.docenteRossi, trovatoNuovaChiave.get());
    }

    @Test
    public void testModificaDocenteErroriValidazioneNonTrovatoEDuplicato() throws Exception {
        this.gestore.inserisciDocente(this.docenteRossi);
        this.gestore.inserisciDocente(this.docenteBianchi);

        // Parametri nulli o vuoti
        assertThrows(ValidazioneException.class, () ->
                this.gestore.modificaDocente(null, this.docenteRossi));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.modificaDocente("   ", this.docenteRossi));
        assertThrows(ValidazioneException.class, () ->
                this.gestore.modificaDocente("m.rossi@unisa.it", null));

        // Docente originale inesistente
        Docente nuovo = new Docente("nuovo@unisa.it", "Luca", "Verdi");
        assertThrows(ElementoNonTrovatoException.class, () ->
                this.gestore.modificaDocente("inesistente@unisa.it", nuovo));

        // Nuova e-mail già assegnata a un altro docente (case-insensitive)
        Docente conflittoEmail = new Docente("A.BIANCHI@UNISA.IT", "Mario", "Rossi");
        assertThrows(DuplicatoException.class, () ->
                this.gestore.modificaDocente("m.rossi@unisa.it", conflittoEmail));
    }

    @Test
    public void testRimuoviDocenteValidaEErrori() throws Exception {
        this.gestore.inserisciDocente(this.docenteRossi);
        this.gestore.inserisciDocente(this.docenteBianchi);

        // Rimozione case-insensitive con spazi
        this.gestore.rimuoviDocente("  M.ROSSI@UNISA.IT ");
        assertFalse(this.gestore.cercaPerEmail("m.rossi@unisa.it").isPresent());
        assertEquals(1, this.gestore.getDocentiOrdinati().size());

        // Parametri nulli o vuoti
        assertThrows(ValidazioneException.class, () -> this.gestore.rimuoviDocente(null));
        assertThrows(ValidazioneException.class, () -> this.gestore.rimuoviDocente("  "));

        // Rimozione di e-mail già eliminata o inesistente
        assertThrows(ElementoNonTrovatoException.class, () -> this.gestore.rimuoviDocente("m.rossi@unisa.it"));
    }

    @Test
    public void testCercaPerEmail() throws Exception {
        this.gestore.inserisciDocente(this.docenteRossi);

        assertFalse(this.gestore.cercaPerEmail(null).isPresent());
        assertFalse(this.gestore.cercaPerEmail("   ").isPresent());
        assertFalse(this.gestore.cercaPerEmail("sconosciuto@unisa.it").isPresent());

        Optional<Docente> trovato = this.gestore.cercaPerEmail("  M.ROSSI@UNISA.IT ");
        assertTrue(trovato.isPresent());
        assertEquals(this.docenteRossi, trovato.get());
    }

    @Test
    public void testCercaPerCognomeEImmutabilitaCollezioni() throws Exception {
        this.gestore.inizializza(Arrays.asList(
                this.docenteRossi, this.docenteBianchi, this.docenteRossiAlberto));

        // Filtro null o vuoto -> restituisce tutti i docenti ordinati
        assertEquals(3, this.gestore.cercaPerCognome(null).size());
        assertEquals(3, this.gestore.cercaPerCognome("   ").size());

        // Filtro sottostringa case-insensitive con spazi -> ordina per nome (Alberto poi Mario)
        List<Docente> rossiTrovati = this.gestore.cercaPerCognome("  ross ");
        assertEquals(Arrays.asList(this.docenteRossiAlberto, this.docenteRossi), rossiTrovati);

        // Nessuna corrispondenza
        assertEquals(Collections.emptyList(), this.gestore.cercaPerCognome("Neri"));

        // Verifica non modificabilità delle liste restituite
        assertThrows(UnsupportedOperationException.class, () ->
                this.gestore.getDocentiOrdinati().clear());
        assertThrows(UnsupportedOperationException.class, () ->
                this.gestore.cercaPerCognome("Rossi").add(this.docenteBianchi));
    }
}