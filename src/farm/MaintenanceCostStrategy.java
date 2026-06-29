package farm;
/**
 * Interface đại diện cho chiến lược tính toán chi phí bảo trì (Strategy Pattern).
 * Mỗi lớp triển khai cụ thể sẽ tự quyết định công thức tính cho loại địa hình mà nó hỗ trợ.
 */
public interface MaintenanceCostStrategy {
    
    /**
     * Tính toán chi phí bảo trì cơ bản cho khu vực nông trại.
     * 
     * @param farm             Đối tượng chứa thông tin khu vực nông trại
     * @param durationInMonths Số tháng bảo trì
     * @return Chi phí bảo trì cơ bản
     */
    double calculate(FarmArea farm, int durationInMonths);

    /**
     * Xác định loại địa hình mà chiến lược này hỗ trợ.
     * Đây là thông tin để Factory tự động map chiến lược này với TerrainType tương ứng.
     * 
     * @return Loại địa hình được hỗ trợ (TerrainType)
     */
    TerrainType getSupportedTerrainType();
}
