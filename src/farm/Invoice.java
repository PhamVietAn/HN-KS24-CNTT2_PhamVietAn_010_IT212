package farm;
public class Invoice {
    private String farmId;
    private double baseCost;
    private String status;

    public Invoice() {
    }

    public Invoice(String farmId, double baseCost, String status) {
        this.farmId = farmId;
        this.baseCost = baseCost;
        this.status = status;
    }

    public String getFarmId() {
        return farmId;
    }

    public void setFarmId(String farmId) {
        this.farmId = farmId;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(double baseCost) {
        this.baseCost = baseCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
