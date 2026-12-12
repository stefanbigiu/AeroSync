package ro.unitbv.aerosync.ui;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import ro.unitbv.aerosync.domain.*;
import ro.unitbv.aerosync.io.StorageService;
import ro.unitbv.aerosync.service.analytics.AirportAnalyticsService;
import ro.unitbv.aerosync.service.simulation.FlightSimulationEngine;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class StaffConsoleController {
    private static final Path SNAPSHOT_PATH = Path.of("data", "aerosync_snapshot.dat");
    private static final Path CSV_PATH = Path.of("data", "aerosync_report.csv");

    private final ObservableList<Flight> flights;
    private final FlightSimulationEngine simulationEngine;
    private final AirportAnalyticsService analyticsService = new AirportAnalyticsService();
    private final StorageService storageService = new StorageService();

    private final BorderPane root = new BorderPane();
    private final TableView<Flight> flightTable = FlightTableFactory.createFlightTable();
    private final Label feedbackLabel = new Label("Selectează un zbor pentru operațiuni.");

    public StaffConsoleController(ObservableList<Flight> flights) {
        this.flights = flights;
        this.simulationEngine = new FlightSimulationEngine(
                flights,
                LocalDateTime.now(),
                msg -> feedbackLabel.setText(msg)
        );
        buildUI();
    }

    public Parent getView() {
        return root;
    }

    public void shutdown() {
        simulationEngine.stop();
    }

    private void buildUI() {
        root.setPadding(new Insets(12));

        Label title = new Label("CONSOLA PERSONALULUI (Staff Dispatch Console)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label clockLabel = new Label();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        clockLabel.textProperty().bind(Bindings.createStringBinding(
                () -> "Ceas Simulat: " + simulationEngine.getSimulatedTime().format(fmt),
                simulationEngine.simulatedClockProperty()
        ));
        clockLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0b4f6c;");

        Button startSimBtn = new Button("Start Simulare");
        Button stopSimBtn = new Button("Stop Simulare");
        startSimBtn.disableProperty().bind(simulationEngine.runningProperty());
        stopSimBtn.disableProperty().bind(simulationEngine.runningProperty().not());

        startSimBtn.setOnAction(_ -> {
            simulationEngine.start(2, 10);
            feedbackLabel.setText("Simulare pornită (+10 min la fiecare 2 secunde).");
        });
        stopSimBtn.setOnAction(_ -> {
            simulationEngine.stop();
            feedbackLabel.setText("Simulare oprită.");
        });

        HBox topBar = new HBox(12, title, new Region(), clockLabel, startSimBtn, stopSimBtn);
        HBox.setHgrow(topBar.getChildren().get(1), Priority.ALWAYS);
        root.setTop(topBar);
        BorderPane.setMargin(topBar, new Insets(0, 0, 10, 0));

        flightTable.setItems(flights);
        root.setCenter(flightTable);

        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(0, 0, 0, 12));
        rightPanel.setPrefWidth(320);

        rightPanel.getChildren().addAll(
                createSelectedFlightControlBox(),
                createNewFlightFormBox(),
                createPersistenceAndAnalyticsBox(),
                feedbackLabel
        );
        feedbackLabel.setWrapText(true);
        feedbackLabel.setStyle("-fx-text-fill: #1a5fb4; -fx-font-weight: bold;");

        root.setRight(rightPanel);
    }

    private VBox createSelectedFlightControlBox() {
        Label sectionTitle = new Label("1. Administrare Zbor Selectat");
        sectionTitle.setStyle("-fx-font-weight: bold;");

        Label selectedInfoLabel = new Label("Niciun zbor selectat");
        selectedInfoLabel.textProperty().bind(Bindings.createStringBinding(() -> {
            Flight f = flightTable.getSelectionModel().getSelectedItem();
            return f == null ? "Zbor selectat: niciunul" : "Zbor selectat: " + f.getFlightCode();
        }, flightTable.getSelectionModel().selectedItemProperty()));

        TextField newGateField = new TextField();
        newGateField.setPromptText("Poartă nouă (ex. B3)");
        Button updateGateBtn = new Button("Schimbă Poarta");

        ComboBox<FlightStatus> statusCombo = new ComboBox<>();
        statusCombo.getItems().setAll(FlightStatus.values());
        statusCombo.setPromptText("Alege noua stare");
        Button updateStatusBtn = new Button("Actualizează Starea");

        TextField delayField = new TextField("15");
        delayField.setPrefWidth(60);
        Button addDelayBtn = new Button("+ Întârziere (min)");

        Button boardPassengerBtn = new Button("Îmbarcă Pasager (+1)");

        BooleanBinding noFlightSelected = flightTable.getSelectionModel().selectedItemProperty().isNull();
        ObjectProperty<FlightStatus> selectedStatus = new SimpleObjectProperty<>();
        IntegerProperty selectedSeats = new SimpleIntegerProperty(0);

        flightTable.getSelectionModel().selectedItemProperty().addListener((_, _, selected) -> {
            selectedStatus.unbind();
            selectedSeats.unbind();
            selectedStatus.set(null);
            selectedSeats.set(0);
            if (selected != null) {
                newGateField.setText(selected.getGate());
                statusCombo.setValue(selected.getStatus());
                selectedStatus.bind(selected.statusProperty());
                if (selected instanceof CommercialFlight cf) {
                    selectedSeats.bind(cf.availableSeatsProperty());
                }
            }
        });

        BooleanBinding finalState = selectedStatus.isEqualTo(FlightStatus.DEPARTED)
                .or(selectedStatus.isEqualTo(FlightStatus.CANCELLED));

        updateGateBtn.disableProperty().bind(
                noFlightSelected.or(finalState).or(newGateField.textProperty().isEmpty()));
        updateStatusBtn.disableProperty().bind(
                noFlightSelected.or(finalState).or(statusCombo.valueProperty().isNull()));
        addDelayBtn.disableProperty().bind(noFlightSelected.or(finalState));
        boardPassengerBtn.disableProperty().bind(finalState.or(selectedSeats.isEqualTo(0)));

        updateGateBtn.setOnAction(_ -> executeSafe(() -> {
            Flight selected = flightTable.getSelectionModel().getSelectedItem();
            selected.changeGate(newGateField.getText());
            feedbackLabel.setText("Poarta zborului " + selected.getFlightCode() + " schimbată în " + selected.getGate());
        }));

        updateStatusBtn.setOnAction(_ -> executeSafe(() -> {
            Flight selected = flightTable.getSelectionModel().getSelectedItem();
            selected.setStatus(statusCombo.getValue());
            feedbackLabel.setText("Starea zborului " + selected.getFlightCode() + " este acum " + selected.getStatus());
        }));

        addDelayBtn.setOnAction(_ -> executeSafe(() -> {
            Flight selected = flightTable.getSelectionModel().getSelectedItem();
            int mins = Integer.parseInt(delayField.getText().trim());
            selected.reportDelay(mins);
            statusCombo.setValue(selected.getStatus());
            feedbackLabel.setText("Întârziere adăugată: " + selected.getDelayMinutes() + " min total.");
        }));

        boardPassengerBtn.setOnAction(_ -> executeSafe(() -> {
            if (flightTable.getSelectionModel().getSelectedItem() instanceof CommercialFlight cf) {
                String uid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                Passenger p = new Passenger("ID-" + uid, "Pasager", uid, "RO");
                BoardingPass bp = new BoardingPass("BP-" + uid, p, cf.getFlightCode(), "S" + (cf.getBoardedCount() + 1), 1);
                cf.boardPassenger(bp);
                feedbackLabel.setText("Îmbarcat! Locuri disponibile rămase: " + cf.getAvailableSeats());
            }
        }));

        HBox gateRow = new HBox(6, newGateField, updateGateBtn);
        HBox statusRow = new HBox(6, statusCombo, updateStatusBtn);
        HBox delayRow = new HBox(6, delayField, addDelayBtn);

        VBox box = new VBox(6, sectionTitle, selectedInfoLabel, gateRow, statusRow, delayRow, boardPassengerBtn);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        return box;
    }

    private VBox createNewFlightFormBox() {
        Label sectionTitle = new Label("2. Adaugă Zbor Nou");
        sectionTitle.setStyle("-fx-font-weight: bold;");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Comercial", "Cargo", "Urgență");
        typeBox.setValue("Comercial");

        TextField codeField = new TextField();
        codeField.setPromptText("Cod (ex. RO405)");

        TextField destField = new TextField();
        destField.setPromptText("Destinație (ex. Paris)");

        TextField gateField = new TextField();
        gateField.setPromptText("Poartă (ex. A08)");

        TextField paramField = new TextField("120");
        paramField.setPromptText("Capacitate / Tonaj / Motiv");

        Button addFlightBtn = new Button("Adaugă în Sistem");
        addFlightBtn.disableProperty().bind(
                codeField.textProperty().isEmpty()
                        .or(destField.textProperty().isEmpty())
                        .or(gateField.textProperty().isEmpty())
        );

        addFlightBtn.setOnAction(_ -> executeSafe(() -> {
            String code = codeField.getText().trim().toUpperCase();
            boolean duplicate = flights.stream().anyMatch(f -> f.getFlightCode().equalsIgnoreCase(code));
            if (duplicate) {
                throw new IllegalArgumentException("Există deja un zbor cu codul " + code);
            }

            LocalDateTime departure = simulationEngine.getSimulatedTime().plusHours(1);
            Flight newFlight = switch (typeBox.getValue()) {
                case "Comercial" -> new CommercialFlight(code, destField.getText().trim(), gateField.getText().trim(),
                        departure, Integer.parseInt(paramField.getText().trim()));
                case "Cargo" -> new CargoFlight(code, destField.getText().trim(), gateField.getText().trim(),
                        departure, Double.parseDouble(paramField.getText().trim()), 250.0);
                case "Urgență" -> new EmergencyFlight(code, destField.getText().trim(), gateField.getText().trim(),
                        departure, paramField.getText().trim(), EmergencyPriority.ABSOLUTE);
                default -> throw new IllegalStateException("Tip necunoscut");
            };

            flights.add(newFlight);
            codeField.clear();
            destField.clear();
            gateField.clear();
            feedbackLabel.setText("Zborul " + code + " a fost adăugat!");
        }));

        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(5);
        grid.addRow(0, new Label("Tip:"), typeBox);
        grid.addRow(1, new Label("Cod:"), codeField);
        grid.addRow(2, new Label("Destinație:"), destField);
        grid.addRow(3, new Label("Poartă:"), gateField);
        grid.addRow(4, new Label("Parametru:"), paramField);

        VBox box = new VBox(6, sectionTitle, grid, addFlightBtn);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        return box;
    }

    private VBox createPersistenceAndAnalyticsBox() {
        Label sectionTitle = new Label("3. Persistență & Rapoarte");
        sectionTitle.setStyle("-fx-font-weight: bold;");

        Button saveBtn = new Button("Salvare Stare");
        Button loadBtn = new Button("Restaurare Stare");
        Button csvBtn = new Button("Export CSV");
        Button statsBtn = new Button("Statistici");

        saveBtn.setOnAction(_ -> executeSafe(() -> {
            try {
                storageService.saveSnapshot(flights, SNAPSHOT_PATH);
                feedbackLabel.setText("Snapshot salvat în " + SNAPSHOT_PATH);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }));

        loadBtn.setOnAction(_ -> executeSafe(() -> {
            try {
                List<Flight> restored = storageService.loadSnapshot(SNAPSHOT_PATH);
                flights.setAll(restored);
                if (!flights.isEmpty()) {
                    flightTable.getSelectionModel().selectFirst();
                }
                feedbackLabel.setText("Stare restaurată (" + restored.size() + " zboruri).");
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }));

        csvBtn.setOnAction(_ -> executeSafe(() -> {
            try {
                storageService.exportFlightsToCsv(flights, CSV_PATH);
                feedbackLabel.setText("Raport CSV exportat în " + CSV_PATH);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }));

        statsBtn.setOnAction(_ -> {
            String report = analyticsService.generateExecutiveReport(flights);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("AeroSync - Statistici Trafic");
            alert.setHeaderText("Raport Analitic (Stream API)");
            alert.setContentText(report);
            alert.showAndWait();
        });

        HBox row1 = new HBox(6, saveBtn, loadBtn);
        HBox row2 = new HBox(6, csvBtn, statsBtn);

        VBox box = new VBox(6, sectionTitle, row1, row2);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");
        return box;
    }

    private void executeSafe(Runnable action) {
        try {
            action.run();
            feedbackLabel.setStyle("-fx-text-fill: #1a5fb4; -fx-font-weight: bold;");
        } catch (Exception ex) {
            feedbackLabel.setText("EROARE: " + ex.getMessage());
            feedbackLabel.setStyle("-fx-text-fill: #c01c28; -fx-font-weight: bold;");
        }
    }
}