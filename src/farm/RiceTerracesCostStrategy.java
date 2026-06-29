package farm;
import org.springframework.stereotype.Component;

/**
 * Chiến lược tính chi phí bảo trì cho Ruộng bậc thang (RICE_TERRACES).
 * Đặc thù: Chi phí bơm nước cao, bảo trì rò rỉ nhiều.
 */
@Component
public class RiceTerracesCostStrategy implements MaintenanceCostStrategy {

    @Override
    public double calculate(FarmArea farm, int durationInMonths) {
        System.out.println("Đang tính phụ phí bảo trì trạm bơm áp suất cao cho ruộng bậc thang...");
        return durationInMonths * 2500000.0;
    }

    @Override
    public TerrainType getSupportedTerrainType() {
        return TerrainType.RICE_TERRACES;
    }
}
