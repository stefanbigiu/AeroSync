module ro.unitbv.aerosync {
    requires javafx.controls;
    requires javafx.fxml;

    exports ro.unitbv.aerosync;
    exports ro.unitbv.aerosync.domain;
    exports ro.unitbv.aerosync.io;
    exports ro.unitbv.aerosync.repository;
    exports ro.unitbv.aerosync.service;
    exports ro.unitbv.aerosync.service.analytics;
    exports ro.unitbv.aerosync.service.simulation;
    exports ro.unitbv.aerosync.ui;
}