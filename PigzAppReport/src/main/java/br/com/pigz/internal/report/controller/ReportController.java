package br.com.pigz.internal.report.controller;

import br.com.pigz.internal.report.exception.ReportException;
import br.com.pigz.internal.report.model.ReportRequest;
import br.com.pigz.internal.report.service.ReportService;
import javafx.concurrent.Task;

public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    public Task<Void> generateReport(ReportRequest request) {

        return new Task<>() {
            @Override
            protected Void call() {
                try {
                    service.generateReport(request);
                } catch (Exception e) {
                    throw new ReportException(e.getMessage());
                }
                return null;
            }
        };
    }
}