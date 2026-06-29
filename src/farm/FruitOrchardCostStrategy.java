package farm;
import org.springframework.stereotype.Component;

/**
 * Chiến lược tính chi phí bảo trì cho Vườn cây ăn quả truyền thống (FRUIT_ORCHARD).
 * Đặc thù: Kiểm tra đường ống tưới nhỏ giọt cơ bản.
 */
@Component
public class FruitOrchardCostStrategy implements MaintenanceCostStrategy {

    @Override
    public double calculate(FarmArea farm, int durationInMonths) {
        System.out.println("Đang tính chi phí kiểm tra đường ống tưới nhỏ giọt cơ bản...");
        return durationInMonths * 1000000.0;
    }

    @Override
    public TerrainType getSupportedTerrainType() {
        return TerrainType.FRUIT_ORCHARD;
    }
}
