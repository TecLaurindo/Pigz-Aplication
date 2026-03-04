module br.com.pigz.internal.report {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;

    exports br.com.pigz.internal.report.app;
    exports br.com.pigz.internal.report.controller;
    exports br.com.pigz.internal.report.view;
}