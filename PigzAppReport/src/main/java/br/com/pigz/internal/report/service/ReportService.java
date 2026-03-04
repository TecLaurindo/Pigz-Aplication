package br.com.pigz.internal.report.service;

import br.com.pigz.internal.report.model.ReportRequest;

public interface ReportService {
    void generateReport(ReportRequest request) throws Exception;
}