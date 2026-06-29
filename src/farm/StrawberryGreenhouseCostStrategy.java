package farm;
import org.springframework.stereotype.Component;

/**
 * Chiến lược tính chi phí bảo trì cho Nhà kính trồng dâu (STRAWBERRY_GREENHOUSE).
 * Đặc thù: Chi phí sensor nhiệt độ, độ ẩm.
 */
@Component
public class StrawberryGreenhouseCostStrategy implements MaintenanceCostStrategy {

    @Override
    public double calculate(FarmArea farm, int durationInMonths) {
        System.out.println("Đang tính chi phí hiệu chuẩn cảm biến nhiệt đới và hệ thống phun sương...");
        return durationInMonths * 4000000.0;
    }

    @Override
    public TerrainType getSupportedTerrainType() {
        return TerrainType.STRAWBERRY_GREENHOUSE;
    }
}
