/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file DocentiController.java
 * @brief Specifica del controller della scheda grafica Gestione Docenti.
 * @author Gruppo 16
 */
package prenotazioneaule16.controller;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import prenotazioneaule16.model.Docente;
import prenotazioneaule16.service.SistemaPrenotazioni;

/**
 * @brief Gestisce interazioni, ricerca, tabella ordinata e modali della sezione Gestione Docenti (DocentiView.fxml).
 * @author Gruppo 16
 */
public class DocentiController {
    
    @FXML
    private TextField txtCognomeFiltro;

    @FXML
    private TableView<Docente> tabellaDocenti;
    @FXML
    private TableColumn<Docente, String> colCognome;
    @FXML
    private TableColumn<Docente, String> colNome;
    @FXML
    private TableColumn<Docente, String> colEmail;

    @FXML
    private Button btnModifica;
    @FXML
    private Button btnElimina;
    
    private Runnable onDatiModificati;
    private SistemaPrenotazioni sistema;
    private final ObservableList<Docente> datiDocenti = FXCollections.observableArrayList();
     
    /**
     * @brief Inizializza il controller collegandolo alla facciata applicativa e popolando la tabella docenti.
     * @param[in] sistema Facciata applicativa del sistema.
     * @pre sistema != null
     * @post Il controller è pronto a gestire gli eventi della vista Docenti.
     */
    public void init(SistemaPrenotazioni sistema) {
        this.sistema = sistema;

        tabellaDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colCognome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCognome()));
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmailIstituzionale()));

        tabellaDocenti.setItems(datiDocenti);

        btnModifica.disableProperty().bind(tabellaDocenti.getSelectionModel().selectedItemProperty().isNull());
        btnElimina.disableProperty().bind(tabellaDocenti.getSelectionModel().selectedItemProperty().isNull());

        aggiornaTabella(sistema.getDocentiOrdinati());
    }

    /**
     * @brief Inizializza il controller collegandolo alla facciata applicativa e al callback di sincronizzazione viste.
     * @param[in] sistema Facciata applicativa del sistema.
     * @param[in] onDatiModificati Azione da eseguire dopo ogni inserimento, modifica o eliminazione.
     * @pre sistema != null
     * @post Il controller è pronto a gestire gli eventi della vista Docenti e a notificare le altre viste.
     */
    public void init(SistemaPrenotazioni sistema, Runnable onDatiModificati) {
        this.onDatiModificati = onDatiModificati;
        init(sistema);
    }
    
    
    
    
    /**
     * @brief Avvia il flusso guidato di inserimento di un nuovo docente.
     * @post Se confermato e valido, il nuovo docente è salvato e visualizzato in ordine alfabetico.
     */
    @FXML
    public void onInserisciDocente() {
        mostraDialogDocente(null);
    }

    /**
     * @brief Avvia la modifica dei dati anagrafici e/o dell'e-mail del docente selezionato in tabella.
     * @post Se confermato e valido, il docente selezionato risulta aggiornato in tabella e su file.
     */
    @FXML
    public void onModificaDocente() {
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraAvviso("Nessun docente selezionato", "Seleziona un docente dalla tabella prima di modificarlo.");
            return;
        }
        mostraDialogDocente(selezionato);
    }

    /**
     * @brief Avvia l'eliminazione del docente selezionato previa conferma modale delle prenotazioni a cascata.
     * @post Se confermato, il docente e le prenotazioni collegate sono rimossi e la tabella è aggiornata.
     */
    @FXML
    public void onCancellaDocente() {
        Docente selezionato = tabellaDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraAvviso("Nessun docente selezionato", "Seleziona un docente dalla tabella prima di eliminarlo.");
            return;
    }
        
        int collegate = sistema.contaPrenotazioniCollegateDocente(selezionato.getEmailIstituzionale());
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma Eliminazione Docente");
        conferma.setHeaderText("Eliminare il docente " + selezionato.getCognome() + " " + selezionato.getNome() + "?");
        if (collegate > 0) {
            conferma.setContentText("Attenzione: verranno eliminate a cascata anche " + collegate + " prenotazioni collegate.");
        } else {
            conferma.setContentText("Non ci sono prenotazioni collegate a questo docente.");
        }
        
        Optional<ButtonType> scelta = conferma.showAndWait();
        if (scelta.isPresent() && scelta.get() == ButtonType.OK) {
            try {
                sistema.cancellaDocente(selezionato.getEmailIstituzionale());
                aggiornaTabella(sistema.getDocentiOrdinati());
                notificaModifica();
            } catch (Exception e) {
                mostraErrore("Errore eliminazione", e.getMessage());
            }
        }
    }


    /**
     * @brief Filtra l'anagrafica docenti per cognome o e-mail istituzionale in modalità case-insensitive.
     * @post La tabella visualizza in ordine alfabetico i docenti corrispondenti al criterio inserito.
     */
    @FXML
    public void onCercaDocenti() {
        String filtro = txtCognomeFiltro.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            aggiornaTabella(sistema.getDocentiOrdinati());
            return;
    }
        List<Docente> filtrati = sistema.getDocentiOrdinati().stream()
                .filter(d -> (d.getCognome() != null && d.getCognome().toLowerCase().contains(filtro))
                        || (d.getEmailIstituzionale() != null && d.getEmailIstituzionale().toLowerCase().contains(filtro)))
                .collect(Collectors.toList());

        aggiornaTabella(filtrati);
    }
        

    /**
     * @brief Svuota il campo di ricerca e ripristina l'elenco completo e ordinato dei docenti.
     * @post Il filtro è azzerato e la tabella mostra tutti i docenti censiti.
     */
    @FXML
    public void onResetFiltri() {
        txtCognomeFiltro.clear();
        aggiornaTabella(sistema.getDocentiOrdinati());
    }

    private void aggiornaTabella(Collection<Docente> docenti) {
        datiDocenti.setAll(docenti);
    }

    private void mostraDialogDocente(Docente docenteEsistente) {
        boolean modifica = (docenteEsistente != null);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(modifica ? "Modifica Docente" : "Nuovo Docente");
        dialog.setHeaderText(modifica ? "Modifica i dati di " + docenteEsistente.getCognome() + " " + docenteEsistente.getNome() : "Inserisci i dati del nuovo docente");

        ButtonType btnSalva = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalva, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField txtEmail = new TextField();
        TextField txtNome = new TextField();
        TextField txtCognome = new TextField();
        
        if (modifica) {
            txtEmail.setText(docenteEsistente.getEmailIstituzionale());
            txtNome.setText(docenteEsistente.getNome());
            txtCognome.setText(docenteEsistente.getCognome());
        }

        dialog.getDialogPane().lookupButton(btnSalva).disableProperty().bind(
                txtEmail.textProperty().isEmpty().or(txtNome.textProperty().isEmpty()).or(txtCognome.textProperty().isEmpty()));

        grid.add(new Label("E-mail Istituzionale:*"), 0, 0);
        grid.add(txtEmail, 1, 0);
        grid.add(new Label("Nome:*"), 0, 1);
        grid.add(txtNome, 1, 1);
        grid.add(new Label("Cognome:*"), 0, 2);
        grid.add(txtCognome, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnSalva) {
            try {
                Docente docente = new Docente(
                        txtEmail.getText().trim(),
                        txtNome.getText().trim(),
                        txtCognome.getText().trim()
                );

                if (modifica) {
                    sistema.modificaDocente(docenteEsistente.getEmailIstituzionale(), docente);
                } else {
                    sistema.inserisciDocente(docente);
                }
                aggiornaTabella(sistema.getDocentiOrdinati());
                notificaModifica();
            } catch (Exception e) {
                mostraErrore("Errore salvataggio docente", e.getMessage());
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