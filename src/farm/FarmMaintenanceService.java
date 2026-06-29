package farm;
import org.springframework.stereotype.Service;

/**
 * Dịch vụ điều phối tính toán chi phí bảo trì nông trại.
 * Đã được tái cấu trúc tuân thủ Single Responsibility Principle (SRP) và Open/Closed Principle (OCP):
 * - Service này không còn chứa chi tiết công thức tính của từng loại địa hình (đã giao cho các Strategy).
 * - Khi có loại địa hình mới, service này hoàn toàn không thay đổi.
 */
@Service
public class FarmMaintenanceService {

    private final MaintenanceCostStrategyFactory strategyFactory;

    // Constructor Injection được khuyên dùng trong Spring Boot
    public FarmMaintenanceService(MaintenanceCostStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    public Invoice calculateMaintenanceCost(FarmArea farm, int durationInMonths) {
        System.out.println("Bắt đầu tính toán chi phí bảo trì hệ thống cho khu vực: " + farm.getName());

        // Lấy chiến lược xử lý tương ứng thông qua Factory
        MaintenanceCostStrategy strategy = strategyFactory.getStrategy(farm.getTerrainType());

        // Tính toán chi phí cơ bản theo chiến lược tương ứng
        double baseCost = strategy.calculate(farm, durationInMonths);

        // Logic tính thuế VAT và chiết khấu chung cho tất cả các loại hình (nếu có sau này)
        
        return new Invoice(farm.getId(), baseCost, "CALCULATED");
    }
}