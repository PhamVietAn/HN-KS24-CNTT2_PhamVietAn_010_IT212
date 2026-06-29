package farm;
import org.springframework.stereotype.Component;

/**
 * Ví dụ minh họa mở rộng: Chiến lược tính chi phí bảo trì cho Vườn sâm thung lũng (GINSENG_VALLEY_FARM).
 * Khi thêm loại hình này:
 * 1. Chỉ cần thêm phần tử GINSENG_VALLEY_FARM vào enum TerrainType.
 * 2. Tạo duy nhất class này với annotation @Component.
 * 3. Hệ thống tự động nhận diện và tích hợp chiến lược mới vào Factory thông qua Spring DI,
 *    hoàn toàn không cần sửa đổi FarmMaintenanceService hay MaintenanceCostStrategyFactory.
 */
@Component
public class GinsengValleyCostStrategy implements MaintenanceCostStrategy {

    @Override
    public double calculate(FarmArea farm, int durationInMonths) {
        // Vườn sâm thung lũng: Yêu cầu cảm biến độ ẩm đất chuyên sâu, chi phí kiểm tra định kỳ cao
        System.out.println("Đang tính phụ phí bảo trì cảm biến chuyên sâu và hệ thống che nắng cho vườn sâm thung lũng...");
        return durationInMonths * 6000000.0;
    }

    @Override
    public TerrainType getSupportedTerrainType() {
        return TerrainType.GINSENG_VALLEY_FARM;
    }
}
