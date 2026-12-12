package ro.unitbv.aerosync.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import ro.unitbv.aerosync.domain.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public final class FlightTableFactory {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private FlightTableFactory() {}

    public static TableView<Flight> createFlightTable() {
        TableView<Flight> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Flight, String> codeCol = new TableColumn<>("Cod Zbor");
        codeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFlightCode()));

        TableColumn<Flight, String> typeCol = new TableColumn<>("Tip");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(switch (c.getValue()) {
            case CommercialFlight _ -> "Comercial";
            case CargoFlight _ -> "Cargo";
            case EmergencyFlight _ -> "Urgență";
        }));

        TableColumn<Flight, String> destCol = new TableColumn<>("Destinație");
        destCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestination()));

        TableColumn<Flight, String> timeCol = new TableColumn<>("Ora");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScheduledTime().format(TIME_FMT)));

        TableColumn<Flight, String> gateCol = new TableColumn<>("Poartă");
        gateCol.setCellValueFactory(c -> c.getValue().gateProperty());

        TableColumn<Flight, FlightStatus> statusCol = new TableColumn<>("Stare");
        statusCol.setCellValueFactory(c -> c.getValue().statusProperty());

        TableColumn<Flight, Number> delayCol = new TableColumn<>("Întârziere (min)");
        delayCol.setCellValueFactory(c -> c.getValue().delayMinutesProperty());

        table.getColumns().addAll(List.of(codeCol, typeCol, destCol, timeCol, gateCol, statusCol, delayCol));
        return table;
    }
}