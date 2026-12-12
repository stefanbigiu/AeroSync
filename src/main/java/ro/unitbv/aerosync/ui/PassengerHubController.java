package ro.unitbv.aerosync.ui;

import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import ro.unitbv.aerosync.domain.*;

public class PassengerHubController {
    private final ObservableList<Flight> flights;
    private final BorderPane root = new BorderPane();
    private final TableView<Flight> flightTable = FlightTableFactory.createFlightTable();

    private final Label flightHeaderLabel = new Label("Selectați un zbor din tabel pentru detalii live");
    private final Label gateValueLabel = new Label("-");
    private final Label statusValueLabel = new Label("-");
    private final Label delayValueLabel = new Label("-");
    private final Label extraInfoLabel = new Label("-");

    public PassengerHubController(ObservableList<Flight> flights) {
        this.flights = flights;
        buildUI();
    }

    public Parent getView() {
        return root;
    }

    private void buildUI() {
        root.setPadding(new Insets(12));

        Label title = new Label("PANOUL PASAGERILOR (Live Airport Info Hub)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0b4f6c;");
        root.setTop(title);
        BorderPane.setMargin(title, new Insets(0, 0, 10, 0));

        flightTable.setItems(flights);
        root.setCenter(flightTable);

        VBox detailsBox = new VBox(8);
        detailsBox.setPadding(new Insets(12));
        detailsBox.setStyle("-fx-background-color: #f4f6f9; -fx-border-color: #b0c4de; -fx-border-radius: 6;");
        BorderPane.setMargin(detailsBox, new Insets(10, 0, 0, 0));

        flightHeaderLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        gateValueLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1b6ca8;");
        statusValueLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(6);
        grid.addRow(0, new Label("Poartă îmbarcare:"), gateValueLabel);
        grid.addRow(1, new Label("Stare curentă:"), statusValueLabel);
        grid.addRow(2, new Label("Întârziere estimată:"), delayValueLabel);
        grid.addRow(3, new Label("Capacitate / Detalii:"), extraInfoLabel);

        detailsBox.getChildren().addAll(flightHeaderLabel, new Separator(), grid);
        root.setBottom(detailsBox);

        flightTable.getSelectionModel().selectedItemProperty().addListener((_, _, selectedFlight) -> {
            bindFlightDetails(selectedFlight);
        });

        if (!flights.isEmpty()) {
            flightTable.getSelectionModel().selectFirst();
        }
    }

    private void bindFlightDetails(Flight flight) {
        gateValueLabel.textProperty().unbind();
        statusValueLabel.textProperty().unbind();
        delayValueLabel.textProperty().unbind();
        extraInfoLabel.textProperty().unbind();

        if (flight == null) {
            flightHeaderLabel.setText("Selectați un zbor din tabel pentru detalii live");
            gateValueLabel.setText("-");
            statusValueLabel.setText("-");
            delayValueLabel.setText("-");
            extraInfoLabel.setText("-");
            return;
        }

        flightHeaderLabel.setText("Zbor " + flight.getFlightCode() + " -> " + flight.getDestination());

        gateValueLabel.textProperty().bind(flight.gateProperty());
        statusValueLabel.textProperty().bind(flight.statusProperty().asString());
        delayValueLabel.textProperty().bind(Bindings.concat(flight.delayMinutesProperty(), " minute"));

        switch (flight) {
            case CommercialFlight cf -> extraInfoLabel.textProperty().bind(
                    Bindings.concat("Locuri disponibile: ", cf.availableSeatsProperty(),
                            " / ", cf.getMaxCapacity(), " (Îmbarcați: ", cf.boardedCountProperty(), ")")
            );
            case CargoFlight cg -> extraInfoLabel.setText(
                    String.format("Zbor Cargo | Capacitate max: %.1f tone", cg.getMaxCargoWeightTons())
            );
            case EmergencyFlight ef -> extraInfoLabel.setText(
                    "Zbor Special / Urgență (" + ef.getPriority() + "): " + ef.getEmergencyReason()
            );
        }
    }
}