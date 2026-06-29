package farm;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Factory quản lý và phân phối các chiến lược tính chi phí bảo trì.
 * Thiết kế này hoàn toàn tuân thủ nguyên tắc Open/Closed Principle (OCP):
 * - Khi có thêm một TerrainType mới và một class chiến lược mới triển khai MaintenanceCostStrategy,
 *   Spring sẽ tự động quét bean (@Component) và truyền nó vào constructor List<MaintenanceCostStrategy> này.
 * - Khởi tạo Factory sẽ tự động thêm chiến lược mới vào map mà không cần chỉnh sửa bất kỳ dòng code nào ở đây.
 */
@Component
public class MaintenanceCostStrategyFactory {

    private final Map<TerrainType, MaintenanceCostStrategy> strategyMap = new HashMap<>();

    // Spring Boot tự động Inject tất cả các implementation của MaintenanceCostStrategy
    public MaintenanceCostStrategyFactory(List<MaintenanceCostStrategy> strategies) {
        for (MaintenanceCostStrategy strategy : strategies) {
            strategyMap.put(strategy.getSupportedTerrainType(), strategy);
        }
    }

    /**
     * Lấy chiến lược tính chi phí tương ứng với loại địa hình.
     * 
     * @param type Loại địa hình
     * @return Chiến lược tương ứng
     * @throws UnsupportedTerrainTypeException nếu không tìm thấy chiến lược phù hợp
     */
    public MaintenanceCostStrategy getStrategy(TerrainType type) {
        MaintenanceCostStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            // Thể hiện tính chất bảo vệ hệ thống: ném ngoại lệ tùy chỉnh có ý nghĩa nghiệp vụ rõ ràng
            throw new UnsupportedTerrainTypeException("Loại hình canh tác này chưa được hệ thống IoT hỗ trợ: " + type);
        }
        return strategy;
    }
}
