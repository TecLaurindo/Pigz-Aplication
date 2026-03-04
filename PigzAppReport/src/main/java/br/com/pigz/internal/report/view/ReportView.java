package br.com.pigz.internal.report.view;

import br.com.pigz.internal.report.controller.ReportController;
import br.com.pigz.internal.report.model.ReportRequest;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;

import java.io.File;

public class ReportView {

    private final GridPane root = new GridPane();

    private final TextField merchantField = new TextField();
    private final TextField startDateField = new TextField();
    private final TextField endDateField = new TextField();
    private final TextField tokenField = new TextField();
    private final TextField destinationField = new TextField();
    private final ComboBox<String> shippingBox = new ComboBox<>();
    private final ProgressBar progressBar = new ProgressBar();

    private final ReportController controller;

    public ReportView(ReportController controller) {

        this.controller = controller;

        root.setPadding(new Insets(15));
        root.setHgap(10);
        root.setVgap(10);

        shippingBox.getItems().addAll("DIGITAL_VOUCHER", "DELIVERY", "TAKE_AWAY");
        shippingBox.getSelectionModel().selectFirst();

        destinationField.setEditable(false);
        progressBar.setVisible(false);

        Button selectButton = new Button("Selecionar Destino");
        Button executeButton = new Button("Gerar Relatório");

        addField(0, "Merchant ID:", merchantField);
        addField(1, "Data Inicial:", startDateField);
        addField(2, "Data Final:", endDateField);
        addField(3, "Shipping Type:", shippingBox);
        addField(4, "Bearer Token:", tokenField);

        root.add(new Label("Salvar em:"), 0, 5);
        root.add(destinationField, 1, 5);
        root.add(selectButton, 2, 5);

        root.add(executeButton, 1, 6);
        root.add(progressBar, 1, 7);

        selectButton.setOnAction(e -> selecionarDestino());
        executeButton.setOnAction(e -> executar());
    }

    private void executar() {

        if (destinationField.getText().isEmpty()) {
            mostrarAlerta("Selecione o destino primeiro.");
            return;
        }

        ReportRequest request = new ReportRequest(
                merchantField.getText(),
                startDateField.getText(),
                endDateField.getText(),
                shippingBox.getValue(),
                tokenField.getText(),
                destinationField.getText()
        );

        var task = controller.generateReport(request);

        progressBar.setVisible(true);
        progressBar.setProgress(-1);

        task.setOnSucceeded(e -> {
            progressBar.setVisible(false);
            mostrarAlerta("Relatório salvo com sucesso!");
        });

        task.setOnFailed(e -> {
            progressBar.setVisible(false);
            mostrarAlerta("Erro: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private void selecionarDestino() {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("relatorio.pdf");
        File file = chooser.showSaveDialog(null);
        if (file != null) {
            destinationField.setText(file.getAbsolutePath());
        }
    }

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void addField(int row, String label, Control field) {
        root.add(new Label(label), 0, row);
        root.add(field, 1, row);
    }

    public Parent getRoot() {
        return root;
    }
}