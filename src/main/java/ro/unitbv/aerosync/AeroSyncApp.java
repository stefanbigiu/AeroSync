package ro.unitbv.aerosync;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ro.unitbv.aerosync.domain.*;
import ro.unitbv.aerosync.ui.PassengerHubController;
import ro.unitbv.aerosync.ui.StaffConsoleController;

import java.time.LocalDateTime;

public class AeroSyncApp extends Application {

    @Override
    public void start(Stage staffStage) {
        ObservableList<Flight> sharedFlights = FXCollections.observableArrayList(
                new CommercialFlight("RO301", "Viena", "A12", LocalDateTime.now().plusMinutes(50), 5),
                new CommercialFlight("LH1655", "Munchen", "B04", LocalDateTime.now().plusHours(2), 150),
                new CargoFlight("CG804", "Leipzig", "C03", LocalDateTime.now().plusHours(3), 45.0, 300.0),
                new EmergencyFlight("MED01", "București", "H01", LocalDateTime.now().plusMinutes(30),
                        "Transport medical", EmergencyPriority.ABSOLUTE)
        );

        StaffConsoleController staffController = new StaffConsoleController(sharedFlights);
        staffStage.setTitle("AeroSync - Consola Personalului");
        staffStage.setScene(new Scene(staffController.getView(), 920, 620));
        staffStage.setX(40);
        staffStage.setY(80);
        staffStage.setOnCloseRequest(_ -> {
            staffController.shutdown();
            Platform.exit();
        });
        staffStage.show();

        PassengerHubController passengerController = new PassengerHubController(sharedFlights);
        Stage passengerStage = new Stage();
        passengerStage.setTitle("AeroSync - Panoul Pasagerilor");
        passengerStage.setScene(new Scene(passengerController.getView(), 680, 620));
        passengerStage.setX(980);
        passengerStage.setY(80);
        passengerStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}