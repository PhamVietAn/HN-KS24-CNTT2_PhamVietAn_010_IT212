package farm;
/**
 * Custom Exception được ném ra khi hệ thống không tìm thấy
 * Chiến lược tính chi phí bảo trì (MaintenanceCostStrategy) phù hợp với loại địa hình (TerrainType).
 */
public class UnsupportedTerrainTypeException extends RuntimeException {
    public UnsupportedTerrainTypeException(String message) {
        super(message);
    }
}
