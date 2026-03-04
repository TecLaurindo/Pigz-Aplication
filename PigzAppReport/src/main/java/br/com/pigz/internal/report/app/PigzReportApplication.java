package br.com.pigz.internal.report.app;

import br.com.pigz.internal.report.controller.ReportController;
import br.com.pigz.internal.report.service.ReportService;
import br.com.pigz.internal.report.service.impl.ReportServiceImpl;
import br.com.pigz.internal.report.view.ReportView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class PigzReportApplication extends Application {

    @Override
    public void start(Stage stage) {

        ReportService service = new ReportServiceImpl();
        ReportController controller = new ReportController(service);
        ReportView view = new ReportView(controller);

        Scene scene = new Scene(view.getRoot(), 700, 500);

        stage.setTitle("Pigz - Gerador de Relatório");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}