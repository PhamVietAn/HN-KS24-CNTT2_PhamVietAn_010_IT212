package exception;
public class ReportRequest {
    private String deviceCode;
    private Double temp;
    private Double humidity;

    public ReportRequest() {
    }

    public ReportRequest(String deviceCode, Double temp, Double humidity) {
        this.deviceCode = deviceCode;
        this.temp = temp;
        this.humidity = humidity;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public Double getTemp() {
        return temp;
    }

    public void setTemp(Double temp) {
        this.temp = temp;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }
}
