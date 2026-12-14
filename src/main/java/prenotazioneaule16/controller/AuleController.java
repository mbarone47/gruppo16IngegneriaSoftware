/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file AuleController.java
 * @brief Specifica del controller della scheda grafica Gestione Aule.
 * @author Gruppo 16
 */
package prenotazioneaule16.controller;

import java.util.Collection;
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import prenotazioneaule16.model.Aula;
import prenotazioneaule16.service.SistemaPrenotazioni;
import javafx.scene.control.Button;
/**
 * @brief Gestisce interazioni, filtri, tabella e finestre modali della sezione Gestione Aule (AuleView.fxml).
 * @author Gruppo 16
 */
public class AuleController {
    private static final String TESTO_SI = "Sì";
    private static final String TESTO_NO = "No";
    @FXML
    private TextField txtCodiceFiltro;
    @FXML
    private TextField txtNomeFiltro;
    @FXML
    private TextField txtCapienzaFiltro;
    @FXML
    private CheckBox chkElettrificataFiltro;
    @FXML
    private CheckBox chkHardwareFiltro;

    @FXML
    private TableView<Aula> tabellaAule;
    @FXML
    private TableColumn<Aula, String> colCodice;
    @FXML
    private TableColumn<Aula, String> colNome;
    @FXML
    private TableColumn<Aula, String> colEdificio;
    @FXML
    private TableColumn<Aula, String> colPiano;
    @FXML
    private TableColumn<Aula, Number> colCapienza;
    @FXML
    private TableColumn<Aula, String> colElettrificata;
    @FXML
    private TableColumn<Aula, String> colHardware;
    @FXML
    private Button btnModifica;
    @FXML
    private Button btnElimina;

    private Runnable onDatiModificati;
    private SistemaPrenotazioni sistema;
    private final ObservableList<Aula> datiAule = FXCollections.observableArrayList();
    /**
     * @brief Inizializza il controller collegandolo alla facciata applicativa e popolando la tabella aule.
     * @param[in] sistema Facciata applicativa del sistema.
     * @pre sistema != null
     * @post Il controller è pronto a gestire gli eventi della vista Aule.
     */
    public void init(SistemaPrenotazioni sistema) {
      this.sistema = sistema;

        tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colCodice.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodice()));
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colEdificio.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEdificio()));
        colPiano.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getPiano())));
        colCapienza.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getCapienza()));
        colElettrificata.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isElettrificata() ? TESTO_SI : TESTO_NO));
        colHardware.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isPostazioniHardware() ? TESTO_SI : TESTO_NO));

        tabellaAule.setItems(datiAule);

        btnModifica.disableProperty().bind(tabellaAule.getSelectionModel().selectedItemProperty().isNull());
        btnElimina.disableProperty().bind(tabellaAule.getSelectionModel().selectedItemProperty().isNull());

        aggiornaTabella(sistema.getTutteAule());
    }
    
    
    /**
     * @brief Inizializza il controller collegandolo alla facciata applicativa e al callback di sincronizzazione viste.
     * @param[in] sistema Facciata applicativa del sistema.
     * @param[in] onDatiModificati Azione da eseguire dopo ogni inserimento, modifica o eliminazione.
     * @pre sistema != null
     * @post Il controller è pronto a gestire gli eventi della vista Aule e a notificare le altre viste.
     */
    public void init(SistemaPrenotazioni sistema, Runnable onDatiModificati) {
        this.onDatiModificati = onDatiModificati;
        init(sistema);
    }

    /**
     * @brief Avvia il flusso guidato di inserimento di una nuova aula.
     * @post Se confermato e valido, la nuova aula è salvata e visualizzata in tabella.
     */
    @FXML
    public void onInserisciAula() {
        mostraDialogAula(null);
    }

    /**
     * @brief Avvia la modifica dei dati dell'aula selezionata in tabella (mantenendo il codice immutabile).
     * @post Se confermato e valido, l'aula selezionata risulta aggiornata in tabella e su file.
     */
    @FXML
    public void onModificaAula() {
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvviso("Nessuna aula selezionata", "Seleziona un'aula dalla tabella prima di modificarla.");
            return;
        }
        mostraDialogAula(selezionata);
    }

    /**
     * @brief Avvia l'eliminazione dell'aula selezionata previa conferma modale del numero di prenotazioni a cascata.
     * @post Se confermato, l'aula e le prenotazioni collegate sono rimosse e la tabella è aggiornata.
     */
    @FXML
    public void onCancellaAula() {
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraAvviso("Nessuna aula selezionata", "Seleziona un'aula dalla tabella prima di eliminarla.");
            return;
        }

        int collegate = sistema.contaPrenotazioniCollegateAula(selezionata.getCodice());
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma Eliminazione Aula");
        conferma.setHeaderText("Eliminare l'aula " + selezionata.getCodice() + " (" + selezionata.getNome() + ")?");
        if (collegate > 0) {
            conferma.setContentText("Attenzione: verranno eliminate a cascata anche " + collegate + " prenotazioni collegate.");
        } else {
            conferma.setContentText("Non ci sono prenotazioni collegate a questa aula.");
        }

        Optional<ButtonType> scelta = conferma.showAndWait();
        if (scelta.isPresent() && scelta.get() == ButtonType.OK) {
            try {
                sistema.cancellaAula(selezionata.getCodice());
                aggiornaTabella(sistema.getTutteAule());
                notificaModifica();
            } catch (Exception e) {
                mostraErrore("Errore eliminazione", e.getMessage());
            }
        }
    }

    /**
     * @brief Filtra l'elenco delle aule in base ai criteri inseriti nella barra di ricerca.
     * @post La tabella mostra le sole aule compatibili con i filtri attivi.
     */
    @FXML
    public void onCercaAule() {
        String codice = txtCodiceFiltro.getText().trim();
        String nome = txtNomeFiltro.getText().trim();
        String capStr = txtCapienzaFiltro.getText().trim();

        Integer capienzaMin = null;
        if (!capStr.isEmpty()) {
            try {
                capienzaMin = Integer.parseInt(capStr);
                if (capienzaMin < 0) {
                    mostraErrore("Filtro non valido", "La capienza minima deve essere un numero positivo.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Filtro non valido", "Inserisci un numero intero valido per la capienza minima.");
                return;
            }
        }

        Boolean elettrificata = chkElettrificataFiltro.isSelected() ? Boolean.TRUE : null;
        Boolean hardware = chkHardwareFiltro.isSelected() ? Boolean.TRUE : null;

        aggiornaTabella(sistema.cercaAule(codice, nome, capienzaMin, elettrificata, hardware));
    }

    /**
     * @brief Azzera tutti i filtri di ricerca e ripristina l'elenco completo delle aule.
     * @post I campi filtro sono svuotati e la tabella visualizza tutte le aule censite.
     */
    @FXML
    public void onResetFiltri() {
        txtCodiceFiltro.clear();
        txtNomeFiltro.clear();
        txtCapienzaFiltro.clear();
        chkElettrificataFiltro.setSelected(false);
        chkHardwareFiltro.setSelected(false);
        aggiornaTabella(sistema.getTutteAule());
    }
    
    
    private void aggiornaTabella(Collection<Aula> aule) {
        datiAule.setAll(aule);
    }
    
    private void mostraDialogAula(Aula aulaEsistente) {
       boolean modifica = (aulaEsistente != null);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(modifica ? "Modifica Aula" : "Nuova Aula");
        dialog.setHeaderText(modifica ? "Modifica i dati dell'aula " + aulaEsistente.getCodice() : "Inserisci i dati della nuova aula");

        ButtonType btnSalva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalva, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField txtCodice = new TextField();
        TextField txtNome = new TextField();
        TextField txtEdificio = new TextField();
        TextField txtPiano = new TextField();
        TextField txtCapienza = new TextField();
        CheckBox chkElettrificata = new CheckBox("Aula elettrificata");
        CheckBox chkHardware = new CheckBox("Postazioni hardware");

        if (modifica) {
            txtCodice.setText(aulaEsistente.getCodice());
            txtCodice.setDisable(true);
            txtNome.setText(aulaEsistente.getNome());
            txtEdificio.setText(aulaEsistente.getEdificio());
            txtPiano.setText(String.valueOf(aulaEsistente.getPiano()));
            txtCapienza.setText(String.valueOf(aulaEsistente.getCapienza()));
            chkElettrificata.setSelected(aulaEsistente.isElettrificata());
            chkHardware.setSelected(aulaEsistente.isPostazioniHardware());
        }

        dialog.getDialogPane().lookupButton(btnSalva).disableProperty().bind(
                txtCodice.textProperty().isEmpty()
                        .or(txtNome.textProperty().isEmpty())
                        .or(txtEdificio.textProperty().isEmpty())
                        .or(txtPiano.textProperty().isEmpty())
                        .or(txtCapienza.textProperty().isEmpty())
        );

        grid.add(new Label("Codice:*"), 0, 0);
        grid.add(txtCodice, 1, 0);
        grid.add(new Label("Nome:*"), 0, 1);
        grid.add(txtNome, 1, 1);
        grid.add(new Label("Edificio:*"), 0, 2);
        grid.add(txtEdificio, 1, 2);
        grid.add(new Label("Piano:*"), 0, 3);
        grid.add(txtPiano, 1, 3);
        grid.add(new Label("Capienza:*"), 0, 4);
        grid.add(txtCapienza, 1, 4);
        grid.add(chkElettrificata, 1, 5);
        grid.add(chkHardware, 1, 6);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnSalva) {
            try {
                String codice = modifica ? aulaEsistente.getCodice() : txtCodice.getText().trim();
                int piano = Integer.parseInt(txtPiano.getText().trim());
                int capienza = Integer.parseInt(txtCapienza.getText().trim());

                Aula aula = new Aula(
                        codice,
                        txtNome.getText().trim(),
                        txtEdificio.getText().trim(),
                        piano,
                        capienza,
                        chkElettrificata.isSelected(),
                        chkHardware.isSelected()
                );

                if (modifica) {
                    sistema.modificaAula(aula);
                } else {
                    sistema.inserisciAula(aula);
                }
                aggiornaTabella(sistema.getTutteAule());
                notificaModifica();
            } catch (NumberFormatException e) {
                mostraErrore("Dato non valido", "Piano e capienza devono essere numeri interi.");
            } catch (Exception e) {
                mostraErrore("Errore salvataggio aula", e.getMessage());
            }
        }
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
    private void notificaModifica() {
        if (onDatiModificati != null) {
            onDatiModificati.run();
        }
    }
}
    
