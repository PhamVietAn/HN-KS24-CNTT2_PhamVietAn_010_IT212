package exception;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service xử lý lưu trữ báo cáo dữ liệu cảm biến hàng ngày.
 * Đã được refactor để giải quyết lỗi TransientPropertyValueException:
 * - Kiểm tra thiết bị đã tồn tại trong DB bằng deviceCode trước khi gán.
 * - Tránh tạo trùng lặp thiết bị và đảm bảo SensorDevice luôn ở trạng thái Managed trước khi liên kết.
 */
@Service
public class SensorDataService {
    private final DailyReportRepository reportRepo;
    private final SensorDeviceRepository deviceRepo; // Thêm Repository quản lý thiết bị cảm biến

    public SensorDataService(DailyReportRepository reportRepo, SensorDeviceRepository deviceRepo) {
        this.reportRepo = reportRepo;
        this.deviceRepo = deviceRepo;
    }

    @Transactional
    public ReportResponse createDailyReport(ReportRequest request) {
        System.out.println("Đang xử lý dữ liệu từ thiết bị: " + request.getDeviceCode());

        // Phân tích nghiệp vụ và xử lý chống trùng lặp thiết bị:
        // 1. Kiểm tra xem thiết bị cảm biến đã tồn tại trong Database chưa dựa vào deviceCode
        SensorDevice sensorDevice = deviceRepo.findByDeviceCode(request.getDeviceCode())
                .orElseGet(() -> {
                    // 2. Nếu chưa tồn tại, tạo mới thiết bị với thông tin ban đầu
                    SensorDevice newSensor = new SensorDevice();
                    newSensor.setDeviceCode(request.getDeviceCode());
                    newSensor.setStatus("ACTIVE");
                    
                    // 3. Persist (lưu) thiết bị mới ngay lập tức để chuyển nó sang trạng thái Managed
                    // Điều này ngăn chặn việc thiết bị ở trạng thái Transient khi liên kết với DailyReport
                    return deviceRepo.save(newSensor);
                });

        // 4. Khởi tạo báo cáo hàng ngày và liên kết với thiết bị (đã ở trạng thái Managed)
        DailyReport report = new DailyReport();
        report.setTemperature(request.getTemp());
        report.setHumidity(request.getHumidity());
        report.setSensorDevice(sensorDevice);

        // 5. Lưu báo cáo xuống DB
        reportRepo.save(report);

        return new ReportResponse(report.getId(), "SUCCESS");
    }
}
