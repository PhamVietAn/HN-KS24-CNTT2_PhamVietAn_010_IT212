package exception;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SensorDeviceRepository extends JpaRepository<SensorDevice, Long> {
    
    /**
     * Tìm kiếm thiết bị cảm biến dựa vào mã thiết bị.
     * 
     * @param deviceCode Mã thiết bị cảm biến (unique)
     * @return Optional chứa thiết bị cảm biến nếu tìm thấy
     */
    Optional<SensorDevice> findByDeviceCode(String deviceCode);
}
