package br.com.pigz.internal.report.model;

public class ReportRequest {

    private String merchant;
    private String startDate;
    private String endDate;
    private String shippingType;
    private String token;
    private String destination;

    public ReportRequest(String merchant, String startDate,
                         String endDate, String shippingType,
                         String token, String destination) {

        this.merchant = merchant;
        this.startDate = startDate;
        this.endDate = endDate;
        this.shippingType = shippingType;
        this.token = token;
        this.destination = destination;
    }

    public String getMerchant() { return merchant; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getShippingType() { return shippingType; }
    public String getToken() { return token; }
    public String getDestination() { return destination; }
}