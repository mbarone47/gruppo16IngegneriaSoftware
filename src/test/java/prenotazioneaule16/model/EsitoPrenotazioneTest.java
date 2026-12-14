package prenotazioneaule16.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class EsitoPrenotazioneTest {

    private Prenotazione prenotazione;
    private LocalDate dataTest;

    @BeforeEach
    public void setUp() throws Exception {
        Aula aula = new Aula("A1", "Aula 1", "Edificio F2", 1, 80, true, false);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        this.dataTest = LocalDate.of(2026, 12, 20);
        this.prenotazione = new Prenotazione(
                "P-001",
                aula,
                docente,
                TipoAttivita.values()[0],
                "Ingegneria del Software",
                this.dataTest,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0));
    }

    @Test
    public void testCostruttoreValidoImmutabilitaENormalizzazione() {
        List<Prenotazione> proposte = new ArrayList<>();
        proposte.add(this.prenotazione);
        List<LocalDate> conflitti = new ArrayList<>();
        conflitti.add(this.dataTest);

        EsitoPrenotazione esito = new EsitoPrenotazione(
                StatoEsito.ALTERNATIVA_PROPOSTA,
                proposte,
                conflitti,
                "  Proposta aula alternativa disponibile  ");

        // Modifica delle liste esterne (verifica copia difensiva in ingresso)
        proposte.clear();
        conflitti.clear();

        assertEquals(StatoEsito.ALTERNATIVA_PROPOSTA, esito.getStato());
        assertEquals("Proposta aula alternativa disponibile", esito.getMessaggio());
        assertEquals(1, esito.getPrenotazioniProposte().size());
        assertEquals(1, esito.getDateConflitto().size());

        // Verifica non modificabilità delle liste restituite dai getter
        assertThrows(UnsupportedOperationException.class, () -> esito.getPrenotazioniProposte().clear());
        assertThrows(UnsupportedOperationException.class, () -> esito.getDateConflitto().add(this.dataTest));
    }

    @Test
    public void testCostruttoreConListeNullInizializzaListeVuote() {
        EsitoPrenotazione esito = new EsitoPrenotazione(StatoEsito.OK, null, null, "Prenotazione confermabile");

        assertNotNull(esito.getPrenotazioniProposte());
        assertNotNull(esito.getDateConflitto());
        assertTrue(esito.getPrenotazioniProposte().isEmpty());
        assertTrue(esito.getDateConflitto().isEmpty());
    }

    @Test
    public void testCostruttoreParametriInvalidiSollevaEccezione() {
        // Precondizione stato != null
        assertThrows(NullPointerException.class, () ->
                new EsitoPrenotazione(null, null, null, "Messaggio valido"));

        // Precondizione messaggio != null && !messaggio.trim().isEmpty()
        assertThrows(IllegalArgumentException.class, () ->
                new EsitoPrenotazione(StatoEsito.OK, null, null, null));
        assertThrows(IllegalArgumentException.class, () ->
                new EsitoPrenotazione(StatoEsito.OK, null, null, "   "));
    }

    @Test
    public void testIsConfermabileCoperturaDiramazioniSuTuttiGliStati() {
        for (StatoEsito stato : StatoEsito.values()) {
            EsitoPrenotazione esito = new EsitoPrenotazione(stato, null, null, "Verifica stato " + stato);
            boolean atteso = (stato == StatoEsito.OK || stato == StatoEsito.ALTERNATIVA_PROPOSTA);
            assertEquals(atteso, esito.isConfermabile(),
                    "Esito inatteso per StatoEsito." + stato);
        }
    }

    @Test
    public void testToString() {
        EsitoPrenotazione esito = new EsitoPrenotazione(StatoEsito.OK, null, null, "Tutto ok");
        assertEquals("EsitoPrenotazione{stato=OK, proposte=0, conflitti=0, messaggio='Tutto ok'}",
                esito.toString());
    }
}