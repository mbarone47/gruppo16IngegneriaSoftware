/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file PrenotazioniController.java
 * @brief Specifica del controller della scheda grafica Gestione Prenotazioni.
 * @author Gruppo 16
 */
package prenotazioneaule16.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.model.EsitoPrenotazione;
import prenotazioneaule16.model.Prenotazione;
import prenotazioneaule16.model.StatoEsito;
import prenotazioneaule16.model.TipoAttivita;
import prenotazioneaule16.service.SistemaPrenotazioni;

/**
 * @brief Gestisce ricerca aule disponibili, inserimento singolo/ricorrente, proposte alternative e cancellazioni.
 * @author Gruppo 16
 */
public class PrenotazioniController {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private DatePicker dpDataDisp;
    @FXML
    private TextField txtOraInizioDisp;
    @FXML
    private TextField txtOraFineDisp;
    @FXML
    private TextField txtCapienzaDisp;
    @FXML
    private CheckBox chkElettrificataDisp;
    @FXML
    private CheckBox chkHardwareDisp;

    @FXML
    private TableView<Aula> tabellaDisponibili;
    @FXML
    private TableColumn<Aula, String> colDispCodice;
    @FXML
    private TableColumn<Aula, String> colDispNome;
    @FXML
    private TableColumn<Aula, String> colDispEdificio;
    @FXML
    private TableColumn<Aula, Number> colDispPiano;
    @FXML
    private TableColumn<Aula, Number> colDispCapienza;
    @FXML
    private TableColumn<Aula, String> colDispDotazioni;

    @FXML
    private ComboBox<Aula> cbFiltroAula;
    @FXML
    private ComboBox<Docente> cbFiltroDocente;

    @FXML
    private TableView<Prenotazione> tabellaPrenotazioni;
    @FXML
    private TableColumn<Prenotazione, String> colData;
    @FXML
    private TableColumn<Prenotazione, String> colOrario;
    @FXML
    private TableColumn<Prenotazione, String> colAula;
    @FXML
    private TableColumn<Prenotazione, String> colDocente;
    @FXML
    private TableColumn<Prenotazione, String> colTipo;
    @FXML
    private TableColumn<Prenotazione, String> colDenominazione;
    @FXML
    private TableColumn<Prenotazione, String> colRicorrente;

    @FXML
    private Button btnCancellaSingola;
    @FXML
    private Button btnCancellaSerie;

    private SistemaPrenotazioni sistema;
    private final ObservableList<Aula> datiDisponibili = FXCollections.observableArrayList();
    private final ObservableList<Prenotazione> datiPrenotazioni = FXCollections.observableArrayList();
    /**
     * @brief Inizializza il controller collegandolo alla facciata applicativa e popolando l'agenda prenotazioni.
     * @param[in] sistema Facciata applicativa del sistema.
     * @pre sistema != null
     * @post Il controller è pronto a gestire gli eventi della vista Prenotazioni.
     */
    public void init(SistemaPrenotazioni sistema) {
        this.sistema = sistema;

        tabellaDisponibili.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colDispCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colDispNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colDispEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colDispPiano.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPiano()));
        colDispCapienza.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapienza()));
        colDispDotazioni.setCellValueFactory(c -> new SimpleStringProperty(formattaDotazioni(c.getValue())));
        tabellaDisponibili.setItems(datiDisponibili);

        tabellaPrenotazioni.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().format(FORMATO_DATA)));
        colOrario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraInizio().format(FORMATO_ORA) + " - " + c.getValue().getOraFine().format(FORMATO_ORA)));
        colAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAula().getCodice() + " (" + c.getValue().getAula().getNome() + ")"));
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDocente().getCognome() + " " + c.getValue().getDocente().getNome()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAttivita().toString()));
        colDenominazione.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDenominazione()));
        colRicorrente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isRicorrente() ? c.getValue().getIdSerie() : "-"));
        tabellaPrenotazioni.setItems(datiPrenotazioni);

        btnCancellaSingola.disableProperty().bind(tabellaPrenotazioni.getSelectionModel().selectedItemProperty().isNull());
        btnCancellaSerie.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Prenotazione sel = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
            return sel == null || !sel.isRicorrente();
        }, tabellaPrenotazioni.getSelectionModel().selectedItemProperty()));

        dpDataDisp.setValue(LocalDate.now());
        aggiornaSelettoriFiltro();
        aggiornaAgenda(sistema.getPrenotazioniOrdinate());
    }

    /**
     * @brief Ricerca e mostra le aule disponibili nella data, fascia oraria e requisiti selezionati.
     * @post L'elenco delle aule disponibili è aggiornato in base ai parametri temporali e tecnici inseriti.
     */
    @FXML
    public void onCercaDisponibili() {
        try {
            LocalDate data = dpDataDisp.getValue();
            if (data == null) {
                mostraAvviso("Data mancante", "Seleziona una data per cercare le aule disponibili.");
                return;
            }
            LocalTime oraInizio = parseOra(txtOraInizioDisp.getText(), "Ora di inizio");
            LocalTime oraFine = parseOra(txtOraFineDisp.getText(), "Ora di fine");

            int capienzaMin = 0;
            String capText = txtCapienzaDisp.getText().trim();
            if (!capText.isEmpty()) {
                try {
                    capienzaMin = Integer.parseInt(capText);
                } catch (NumberFormatException ex) {
                    mostraAvviso("Capienza non valida", "Inserisci un numero intero valido per la capienza minima.");
                    return;
                }
            }

            boolean elettrificata = chkElettrificataDisp.isSelected();
            boolean hardware = chkHardwareDisp.isSelected();

            List<Aula> disponibili = sistema.cercaAuleDisponibili(data, oraInizio, oraFine, capienzaMin, elettrificata, hardware);
            datiDisponibili.setAll(disponibili);

            if (disponibili.isEmpty()) {
                mostraInfo("Nessuna aula disponibile", "Non ci sono aule libere con i requisiti specificati nella fascia richiesta.");
            }
        } catch (Exception e) {
            mostraErrore("Errore ricerca disponibilità", e.getMessage());
        }
    }

    /**
     * @brief Avvia il modulo guidato di inserimento prenotazione (singola o ricorrente) e gestisce l'esito.
     * @post Registra le prenotazioni confermate aggiornando l'agenda, oppure lascia l'archivio invariato.
     */
    @FXML
    public void onNuovaPrenotazione() {
    List<Aula> aule = sistema.getTutteAule();
        List<Docente> docenti = sistema.getDocentiOrdinati();

        if (aule.isEmpty() || docenti.isEmpty()) {
            mostraAvviso("Dati insufficienti", "Per inserire una prenotazione devono essere presenti almeno un'aula e un docente.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nuova Prenotazione");
        dialog.setHeaderText("Compila i dettagli della prenotazione (singola o ricorrente)");

        ButtonType btnVerifica = new ButtonType("Verifica e Prenota", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnVerifica, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        ComboBox<Aula> cbAula = new ComboBox<>(FXCollections.observableArrayList(aule));
        cbAula.setPrefWidth(260);
        Aula aulaPreselezionata = tabellaDisponibili.getSelectionModel().getSelectedItem();
        if (aulaPreselezionata != null) {
            cbAula.setValue(aulaPreselezionata);
        }

        ComboBox<Docente> cbDocente = new ComboBox<>(FXCollections.observableArrayList(docenti));
        cbDocente.setPrefWidth(260);

        ComboBox<TipoAttivita> cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
        cbTipo.setPrefWidth(260);
        if (TipoAttivita.values().length > 0) {
            cbTipo.setValue(TipoAttivita.values()[0]);
        }

        TextField txtDenominazione = new TextField();
        txtDenominazione.setPromptText("Es. Analisi Matematica I");

        DatePicker dpDataInizio = new DatePicker(dpDataDisp.getValue() != null ? dpDataDisp.getValue() : LocalDate.now());
        TextField txtOraInizio = new TextField(txtOraInizioDisp.getText().trim());
        txtOraInizio.setPromptText("HH:mm");
        TextField txtOraFine = new TextField(txtOraFineDisp.getText().trim());
        txtOraFine.setPromptText("HH:mm");

        CheckBox chkRicorrente = new CheckBox("Prenotazione ricorrente (periodica)");
        DatePicker dpDataFine = new DatePicker();
        dpDataFine.setDisable(true);

        CheckBox chkLun = new CheckBox("Lun");
        CheckBox chkMar = new CheckBox("Mar");
        CheckBox chkMer = new CheckBox("Mer");
        CheckBox chkGio = new CheckBox("Gio");
        CheckBox chkVen = new CheckBox("Ven");
        CheckBox chkSab = new CheckBox("Sab");
        HBox boxGiorni = new HBox(8, chkLun, chkMar, chkMer, chkGio, chkVen, chkSab);
        boxGiorni.setDisable(true);

        chkRicorrente.selectedProperty().addListener((obs, oldVal, isRic) -> {
            dpDataFine.setDisable(!isRic);
            boxGiorni.setDisable(!isRic);
        });

        dialog.getDialogPane().lookupButton(btnVerifica).disableProperty().bind(cbAula.valueProperty().isNull().or(cbDocente.valueProperty().isNull()).or(cbTipo.valueProperty().isNull()).or(txtDenominazione.textProperty().isEmpty()).or(dpDataInizio.valueProperty().isNull()).or(txtOraInizio.textProperty().isEmpty()).or(txtOraFine.textProperty().isEmpty()));

        grid.add(new Label("Aula:*"), 0, 0);
        grid.add(cbAula, 1, 0);
        grid.add(new Label("Docente:*"), 0, 1);
        grid.add(cbDocente, 1, 1);
        grid.add(new Label("Tipologia:*"), 0, 2);
        grid.add(cbTipo, 1, 2);
        grid.add(new Label("Denominazione:*"), 0, 3);
        grid.add(txtDenominazione, 1, 3);
        grid.add(new Label("Data (o inizio):*"), 0, 4);
        grid.add(dpDataInizio, 1, 4);
        grid.add(new Label("Ora inizio (HH:mm):*"), 0, 5);
        grid.add(txtOraInizio, 1, 5);
        grid.add(new Label("Ora fine (HH:mm):*"), 0, 6);
        grid.add(txtOraFine, 1, 6);
        grid.add(chkRicorrente, 1, 7);
        grid.add(new Label("Data fine ricorrenza:"), 0, 8);
        grid.add(dpDataFine, 1, 8);
        grid.add(new Label("Giorni settimana:"), 0, 9);
        grid.add(boxGiorni, 1, 9);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnVerifica) {
            try {
                LocalTime oraInizio = parseOra(txtOraInizio.getText(), "Ora di inizio");
                LocalTime oraFine = parseOra(txtOraFine.getText(), "Ora di fine");

                EsitoPrenotazione esito;
                if (!chkRicorrente.isSelected()) {
                    esito = sistema.valutaPrenotazioneSingola(cbAula.getValue(), cbDocente.getValue(), cbTipo.getValue(), txtDenominazione.getText().trim(), dpDataInizio.getValue(), oraInizio, oraFine);
                } else {
                    Set<DayOfWeek> giorni = EnumSet.noneOf(DayOfWeek.class);
                    if (chkLun.isSelected()) giorni.add(DayOfWeek.MONDAY);
                    if (chkMar.isSelected()) giorni.add(DayOfWeek.TUESDAY);
                    if (chkMer.isSelected()) giorni.add(DayOfWeek.WEDNESDAY);
                    if (chkGio.isSelected()) giorni.add(DayOfWeek.THURSDAY);
                    if (chkVen.isSelected()) giorni.add(DayOfWeek.FRIDAY);
                    if (chkSab.isSelected()) giorni.add(DayOfWeek.SATURDAY);

                    esito = sistema.valutaPrenotazioneRicorrente(cbAula.getValue(), cbDocente.getValue(), cbTipo.getValue(), txtDenominazione.getText().trim(), dpDataInizio.getValue(), dpDataFine.getValue(), giorni, oraInizio, oraFine);
                }
                gestisciEsitoPrenotazione(esito);
            } catch (Exception e) {
                mostraErrore("Errore prenotazione", e.getMessage());
            }
        }
    }

    /**
     * @brief Filtra l'agenda prenotazioni per aula e/o docente selezionati mantenendo l'ordine cronologico.
     * @post La tabella agenda mostra le sole prenotazioni compatibili con i filtri selezionati.
     */
    @FXML
    public void onFiltra() {
        Aula aulaFiltro = cbFiltroAula.getValue();
        Docente docenteFiltro = cbFiltroDocente.getValue();

        List<Prenotazione> filtrate = sistema.getPrenotazioniOrdinate().stream().filter(p -> aulaFiltro == null || p.getAula().equals(aulaFiltro)).filter(p -> docenteFiltro == null || p.getDocente().equals(docenteFiltro)).collect(Collectors.toList());

        aggiornaAgenda(filtrate);
    }

    /**
     * @brief Azzera i filtri dell'agenda e ripristina tutte le prenotazioni in ordine cronologico.
     * @post I selettori di filtro sono azzerati e la tabella visualizza l'intera agenda.
     */
    @FXML
    public void onResetFiltri() {
        aggiornaSelettoriFiltro();
        cbFiltroAula.setValue(null);
        cbFiltroDocente.setValue(null);
        aggiornaAgenda(sistema.getPrenotazioniOrdinate());
    }
    

    /**
     * @brief Elimina la singola occorrenza selezionata in agenda previa conferma modale.
     * @post Se confermato, la singola prenotazione è rimossa dall'agenda e salvata su file.
     */
    @FXML
    public void onCancellaSingola() {
        Prenotazione selezionata = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvviso("Nessuna prenotazione selezionata", "Seleziona una prenotazione dall'agenda prima di eliminarla.");
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma Eliminazione Occorrenza");
        conferma.setHeaderText("Eliminare la prenotazione selezionata?");
        conferma.setContentText(selezionata.toString());

        Optional<ButtonType> scelta = conferma.showAndWait();
        if (scelta.isPresent() && scelta.get() == ButtonType.OK) {
            try {
                sistema.cancellaSingola(selezionata.getIdPrenotazione());
                onFiltra();
            } catch (Exception e) {
                mostraErrore("Errore eliminazione", e.getMessage());
            }
        }
    }

    /**
     * @brief Elimina l'occorrenza selezionata e tutte quelle future della stessa serie ricorrente previa conferma.
     * @post Se confermato, le occorrenze future della serie (data >= dataP) sono rimosse e l'archivio è salvato.
     */
    @FXML
    public void onCancellaSerieFutura() {
        Prenotazione selezionata = tabellaPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null || !selezionata.isRicorrente()) {
            mostraAvviso("Selezione non valida", "Seleziona un'occorrenza appartenente a una serie ricorrente.");
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma Eliminazione Serie Futura");
        conferma.setHeaderText("Eliminare questa occorrenza e tutte quelle future della serie?");
        conferma.setContentText("Verranno eliminate tutte le occorrenze della serie '" + selezionata.getDenominazione() + "' a partire dal " + selezionata.getData().format(FORMATO_DATA) + ".");

        Optional<ButtonType> scelta = conferma.showAndWait();
        if (scelta.isPresent() && scelta.get() == ButtonType.OK) {
            try {
                int eliminate = sistema.cancellaSerieFutura(selezionata.getIdPrenotazione());
                onFiltra();
                mostraInfo("Serie aggiornata", "Sono state eliminate " + eliminate + " occorrenze della serie.");
            } catch (Exception e) {
                mostraErrore("Errore eliminazione serie", e.getMessage());
            }
        }
    }
    private void gestisciEsitoPrenotazione(EsitoPrenotazione esito) throws Exception {
        if (!esito.isConfermabile()) {
            mostraErrore("Prenotazione non disponibile", esito.getMessaggio());
            return;
        }

        if (esito.getStato() == StatoEsito.OK) {
            sistema.confermaPrenotazioni(esito.getPrenotazioniProposte());
            aggiornaSelettoriFiltro();
            onFiltra();
            datiDisponibili.clear();
            mostraInfo("Prenotazione confermata", esito.getMessaggio());
        } else if (esito.getStato() == StatoEsito.ALTERNATIVA_PROPOSTA) {
            Alert confermaAlt = new Alert(Alert.AlertType.CONFIRMATION);
            confermaAlt.setTitle("Proposta Alternativa");
            confermaAlt.setHeaderText("L'aula richiesta presenta conflitti in alcune date. Accettare la proposta alternativa?");
            confermaAlt.setContentText(esito.getMessaggio());

            Optional<ButtonType> scelta = confermaAlt.showAndWait();
            if (scelta.isPresent() && scelta.get() == ButtonType.OK) {
                sistema.confermaPrenotazioni(esito.getPrenotazioniProposte());
                aggiornaSelettoriFiltro();
                onFiltra();
                datiDisponibili.clear();
                mostraInfo("Prenotazione confermata", "La proposta alternativa è stata registrata in agenda.");
            }
        }
    }

    private void aggiornaSelettoriFiltro() {
        Aula aulaCorrente = cbFiltroAula.getValue();
        Docente docenteCorrente = cbFiltroDocente.getValue();

        cbFiltroAula.setItems(FXCollections.observableArrayList(sistema.getTutteAule()));
        cbFiltroDocente.setItems(FXCollections.observableArrayList(sistema.getDocentiOrdinati()));

        if (aulaCorrente != null && cbFiltroAula.getItems().contains(aulaCorrente)) {
            cbFiltroAula.setValue(aulaCorrente);
        }
        if (docenteCorrente != null && cbFiltroDocente.getItems().contains(docenteCorrente)) {
            cbFiltroDocente.setValue(docenteCorrente);
        }
    }

    private void aggiornaAgenda(Collection<Prenotazione> prenotazioni) {
        datiPrenotazioni.setAll(prenotazioni);
    }

    private LocalTime parseOra(String testo, String nomeCampo) {
        if (testo == null || testo.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " obbligatoria (formato HH:mm).");
        }
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(nomeCampo + " non valida: usare il formato HH:mm (es. 09:00).");
        }
    }

    private String formattaDotazioni(Aula aula) {
        boolean el = aula.isElettrificata();
        boolean hw = aula.isPostazioniHardware();
        if (el && hw) {
            return "Elettrificata, Pos. Hardware";
        } else if (el) {
            return "Elettrificata";
        } else if (hw) {
            return "Pos. Hardware";
        }
        return "Nessuna";
    }

    private void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    private void mostraAvviso(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}