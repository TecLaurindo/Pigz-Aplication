package br.com.pigz.internal.report.service.impl;

import br.com.pigz.internal.report.model.ReportRequest;
import br.com.pigz.internal.report.service.ReportService;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ReportServiceImpl implements ReportService {

    @Override
    public void generateReport(ReportRequest request) throws Exception {

        String start = URLEncoder.encode(request.getStartDate(), StandardCharsets.UTF_8);
        String end = URLEncoder.encode(request.getEndDate(), StandardCharsets.UTF_8);

        String url = "https://merchant-api.pigz.com.br/admin/api/partner/merchant/"
                + request.getMerchant()
                + "/report/detailed?start=" + start
                + "&end=" + end
                + "&printType=pdf"
                + "&time_start=00:00"
                + "&time_end=23:59"
                + "&shippingType=" + request.getShippingType();

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + request.getToken())
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<InputStream> response =
                client.send(httpRequest, HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() == 200) {

            try (InputStream is = response.body();
                 FileOutputStream fos = new FileOutputStream(request.getDestination())) {

                is.transferTo(fos);
            }

        } else {
            throw new RuntimeException("Erro HTTP: " + response.statusCode());
        }
    }
}