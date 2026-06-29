# Phần 1 Tái cấu trúc hệ thống để dễ mở rộng
```
prompt:
VAI TRÒ
Bạn là một Senior Java Developer / Solution Architect có hơn 10 năm kinh nghiệm, chuyên sâu về SOLID Principles và Design Patterns trong các hệ thống doanh nghiệp (Enterprise System), thành thạo Spring Boot. Bạn đang tham gia buổi "Code Review & Refactoring" cho dự án "Hệ thống Nông nghiệp thông minh" (Smart Agriculture Platform) của một hợp tác xã nông nghiệp công nghệ cao.

BỐI CẢNH NGHIỆP VỤ
Hệ thống quản lý nhiều loại hình canh tác khác nhau (ruộng bậc thang, nhà kính, vườn cây ăn quả...), mỗi loại có đặc thù chi phí bảo trì hệ thống tưới tiêu và giám sát IoT riêng biệt. Hợp tác xã liên tục mở rộng và bổ sung các mô hình canh tác mới (ví dụ: Vườn sâm thung lũng, Nhà màng thuỷ canh, Trang trại trồng nấm công nghệ cao...).

VẤN ĐỀ HIỆN TẠI
Đoạn code dưới đây đang vi phạm nghiêm trọng nguyên tắc Open/Closed Principle (OCP) trong SOLID. Mỗi khi có loại hình canh tác mới, lập trình viên buộc phải sửa trực tiếp vào hàm 
`calculateMaintenanceCost`, chèn thêm nhánh `if-else`, dẫn đến:
- Code ngày càng phình to, khó kiểm soát.
- Rủi ro phá vỡ logic tính chi phí của các loại hình canh tác cũ khi sửa code.
- Khó viết unit test độc lập cho từng loại hình canh tác.
- Vi phạm Single Responsibility Principle vì class `FarmMaintenanceService` vừa biết "điều phối" 
  vừa biết "công thức tính toán" của từng loại địa hình.
- Dùng `String` để so sánh loại địa hình (`farmType.equals("RICE_TERRACES")`) tiềm ẩn rủi ro 
  runtime error do sai chính tả, không có gợi ý của compiler (type-safety kém).


YÊU CẦU TÁI CẤU TRÚC (BẮT BUỘC)

1. Design Pattern: Áp dụng Strategy Pattern, kết hợp Spring Boot Dependency Injection để tự động đăng ký các strategy — không dùng if-else hay Map đăng ký thủ công trong Factory.

2. Tiêu chí Open/Closed Principle (quan trọng nhất): 
Khi hợp tác xã bổ sung một loại hình canh tác mới (ví dụ: `GINSENG_VALLEY_FARM`, `HYDROPONIC_GREENHOUSE`), lập trình viên chỉ cần:
   - Thêm 1 giá trị mới vào `enum TerrainType`.
   - Tạo 1 class mới, đánh dấu `@Component`, implement interface chiến lược tính chi phí.
   - Tuyệt đối không chạm/sửa code bên trong `FarmMaintenanceService` hoặc Factory 
     (không thêm if-else, không sửa vòng lặp, không sửa logic điều phối/đăng ký hiện có).

3. Cấu trúc bắt buộc:
   - Enum `TerrainType`: thay cho `String` hiện tại, chứa các giá trị 
     `RICE_TERRACES`, `STRAWBERRY_GREENHOUSE`, `FRUIT_ORCHARD`. Giả định `FarmArea.getTerrainType()` 
     trả về kiểu `TerrainType` (nêu rõ giả định này, hoặc đề xuất cách chuyển đổi nếu hiện tại 
     đang là String trong entity).
   - Interface `MaintenanceCostStrategy`: định nghĩa method tính chi phí, ví dụ 
     `double calculate(FarmArea farm, int durationInMonths)`, và method 
     `TerrainType getSupportedTerrainType()` để mỗi strategy tự khai báo nó phụ trách loại hình nào.
   - Các class strategy cụ thể, mỗi class đánh dấu `@Component`, implement interface trên, 
     giữ đúng công thức tính + log message gốc:
     - `RiceTerracesCostStrategy`
     - `StrawberryGreenhouseCostStrategy`
     - `FruitOrchardCostStrategy`
   - Class `MaintenanceCostStrategyFactory`** (đánh dấu `@Component`): 
     - Constructor nhận `List<MaintenanceCostStrategy> strategies` (Spring tự động inject tất cả 
       bean implement interface).
     - Tự build `Map<TerrainType, MaintenanceCostStrategy>` trong constructor bằng cách gọi 
       `getSupportedTerrainType()` của từng strategy — đây là điểm then chốt đảm bảo Factory 
       cũng tuân thủ OCP, không cần biết trước danh sách class cụ thể.
     - Method `getStrategy(TerrainType type)` trả về strategy tương ứng, throw exception nếu 
       không tìm thấy.
   - `FarmMaintenanceService` sau refactor: inject `MaintenanceCostStrategyFactory`, 
     lấy strategy phù hợp, gọi tính chi phí, áp dụng logic thuế VAT/chiết khấu chung, trả về 
     `Invoice`. Service này không biết chi tiết công thức của từng loại hình.

4. Xử lý trường hợp không hỗ trợ: Tạo custom exception 
   `UnsupportedTerrainTypeException extends RuntimeException`, throw khi Factory không tìm thấy 
   strategy phù hợp với `TerrainType` (thay cho `RuntimeException` chung như code gốc).

YÊU CẦU OUTPUT
1. Giải thích ngắn gọn (3-5 câu) vì sao thiết kế cũ vi phạm OCP, vì sao Strategy Pattern kết hợp 
   Spring DI là lựa chọn phù hợp, và vì sao đổi từ String sang Enum giúp tăng an toàn kiểu dữ liệu.
2. Đưa ra toàn bộ source code Java đã refactor, theo đúng cấu trúc đã liệt kê ở mục 3 phần 
   "Yêu cầu tái cấu trúc" (Enum, Interface, 3 class strategy, Factory, Service, Custom Exception).
3. Viết thêm 1 ví dụ minh họa cách hợp tác xã bổ sung loại hình canh tác mới 
   (`GINSENG_VALLEY_FARM` - Vườn sâm thung lũng): chỉ cần thêm 1 dòng vào enum + tạo 1 class 
   `@Component` mới, để chứng minh `FarmMaintenanceService` và `Factory` không bị sửa đổi.
4. Comment giải thích rõ trong code tại các điểm thể hiện nguyên tắc OCP được tuân thủ 
   (đặc biệt ở Factory — nơi dễ bị hiểu lầm là vẫn phải sửa khi thêm loại hình mới).

RÀNG BUỘC
- Dùng Spring Boot (annotation `@Component`, dependency injection qua constructor).
- Dùng `enum TerrainType` thay cho `String` để định danh loại hình canh tác.
- Toàn bộ giải thích và comment trong code viết bằng tiếng Việt; tên biến/method/class giữ 
  tiếng Anh theo convention Java.
- Không tự ý đổi domain/bối cảnh nghiệp vụ đã cho.
- Nếu phát sinh điểm nào khác chưa rõ ngoài 2 điểm đã chốt (Spring Boot + Enum), hãy hỏi lại 
  trước khi code, không tự quyết định thay tôi.
```

AI lên plan:
# Kế hoạch tái cấu trúc FarmMaintenanceService (Strategy Pattern & Spring DI)

Kế hoạch này mô tả chi tiết các bước tái cấu trúc dịch vụ tính chi phí bảo trì nông trại nhằm tuân thủ nguyên tắc Open/Closed Principle (OCP) và nâng cao tính an toàn kiểu dữ liệu (Type-Safety).

## Yêu cầu nghiệp vụ & Phân tích thiết kế

- **Vấn đề thiết kế cũ**: Vi phạm OCP nghiêm trọng do sử dụng chuỗi câu lệnh `if-else` so sánh chuỗi (String) để phân chia logic tính phí cho từng địa hình. Khi có loại địa hình mới, bắt buộc phải thay đổi trực tiếp code trong `FarmMaintenanceService`.
- **Giải pháp tái cấu trúc**: 
  - Đổi kiểu dữ liệu của Terrain Type từ `String` sang `enum TerrainType`.
  - Sử dụng **Strategy Pattern** phối hợp với **Spring Dependency Injection (DI)** để tự động đăng ký các strategy vào Factory.
  - Tách biệt logic tính toán của mỗi loại địa hình ra một class chiến lược riêng biệt, thực thi interface `MaintenanceCostStrategy`.
  - Khi thêm loại địa hình mới, chỉ cần thêm phần tử vào `enum` và tạo 1 class strategy mới (được đánh dấu `@Component`), hoàn toàn không chỉnh sửa `FarmMaintenanceService` hay `MaintenanceCostStrategyFactory`.

---

## Các thay đổi đề xuất

### 1. Tạo các kiểu dữ liệu và Interface mới

#### [NEW] [TerrainType.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/TerrainType.java)
- Khai báo enum chứa các loại địa hình hiện tại: `RICE_TERRACES`, `STRAWBERRY_GREENHOUSE`, `FRUIT_ORCHARD` và loại hình mới để minh họa `GINSENG_VALLEY_FARM`.

#### [NEW] [MaintenanceCostStrategy.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/MaintenanceCostStrategy.java)
- Định nghĩa interface cho các chiến lược tính chi phí bảo trì.

#### [NEW] [UnsupportedTerrainTypeException.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/UnsupportedTerrainTypeException.java)
- Custom exception khi loại địa hình không được hỗ trợ.

#### [NEW] [FarmArea.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/FarmArea.java) (Mock Entity)
- Lớp dữ liệu mô phỏng khu vực nông trại để code compile được.

#### [NEW] [Invoice.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/Invoice.java) (Mock Entity)
- Lớp dữ liệu mô phỏng hóa đơn bảo trì.

---

### 2. Triển khai các Strategy cụ thể

#### [NEW] [RiceTerracesCostStrategy.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/RiceTerracesCostStrategy.java)
- Chiến lược cho Ruộng bậc thang (`RICE_TERRACES`).

#### [NEW] [StrawberryGreenhouseCostStrategy.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/StrawberryGreenhouseCostStrategy.java)
- Chiến lược cho Nhà kính trồng dâu (`STRAWBERRY_GREENHOUSE`).

#### [NEW] [FruitOrchardCostStrategy.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/FruitOrchardCostStrategy.java)
- Chiến lược cho Vườn cây ăn quả (`FRUIT_ORCHARD`).

---

### 3. Triển khai Factory & Cập nhật Service

#### [NEW] [MaintenanceCostStrategyFactory.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/MaintenanceCostStrategyFactory.java)
- Tạo registry map tự động từ danh sách các Bean `MaintenanceCostStrategy` được Spring tự động inject.

#### [MODIFY] [FarmMaintenanceService.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/FarmMaintenanceService.java)
- Cập nhật để sử dụng Factory, loại bỏ hoàn toàn các cấu trúc rẽ nhánh `if-else`.

---

### 4. Minh họa mở rộng (Ví dụ GINSENG_VALLEY_FARM)

#### [NEW] [GinsengValleyCostStrategy.java](file:///d:/Rikkei/AI-Application/hackathon/HN-KS24-CNTT2_PhamVIetAn_010/src/GinsengValleyCostStrategy.java)
- Minh họa cách mở rộng mà không sửa đổi code lõi hiện có.

---

## Kế hoạch kiểm tra (Verification Plan)
- Đảm bảo tất cả các file Java được viết chính xác cú pháp và cấu trúc Spring Boot.
- Đọc lại toàn bộ mã nguồn của các file vừa tạo để xác nhận tính chính xác và tuân thủ OCP.


tôi trả lời:
```
hệ thống dùng Spring Boot (dùng @Component tự quét).
terrainType nên đổi sang Enum cho an toàn
```

AI sinh code va trả lời:
```
I. GIẢI THÍCH KIẾN TRÚC & QUYẾT ĐỊNH TÁI CẤU TRÚC
Vì sao thiết kế cũ vi phạm OCP: Thiết kế cũ sử dụng một cấu trúc rẽ nhánh if-else so sánh chuỗi cứng (Hard-coded String) nằm trực tiếp trong FarmMaintenanceService. Khi hợp tác xã có thêm bất kỳ loại hình canh tác nào mới, nhà phát triển bắt buộc phải sửa đổi trực tiếp vào thân hàm này để thêm nhánh mới, trực tiếp vi phạm nguyên tắc Open/Closed (Đóng với việc sửa đổi, Mở với việc mở rộng) và làm tăng rủi ro phá vỡ code đang chạy ổn định của các loại hình cũ.

Vì sao Strategy Pattern kết hợp Spring DI là lựa chọn tối ưu: Strategy Pattern giúp cô lập thuật toán/công thức tính toán của từng loại địa hình vào các lớp chiến lược độc lập. Bằng cách sử dụng cơ chế Dependency Injection của Spring Boot (Inject một List các Interface), MaintenanceCostStrategyFactory có thể tự động thu thập và đăng ký tất cả các chiến lược hiện có vào Registry Map tại thời điểm runtime, giúp loại bỏ hoàn toàn việc đăng ký thủ công hoặc cấu trúc rẽ nhánh.

Vì sao chuyển từ String sang Enum tăng Type-Safety: Sử dụng String để phân loại rất dễ dẫn đến sai sót chính tả khi code (Runtime Error) và không được hỗ trợ nhắc mã (Autocomplete) bởi IDE. Việc chuyển sang enum TerrainType giúp bắt lỗi ngay tại thời điểm biên dịch (Compile-time), định nghĩa một tập hợp giới hạn các giá trị hợp lệ, và giúp mã nguồn tường minh hơn.

II. TOÀN BỘ SOURCE CODE ĐÃ REFACTOR

III. MINH HỌA CÁCH MỞ RỘNG LOẠI HÌNH MỚI (GINSENG_VALLEY_FARM)
Khi Hợp tác xã cần mở rộng thêm mô hình Vườn sâm thung lũng (Ginseng Valley Farm), nhà phát triển chỉ cần làm đúng 2 bước đơn giản sau:

Bước 1: Khai báo thêm phần tử trong Enum TerrainType:

public enum TerrainType {
    RICE_TERRACES,
    STRAWBERRY_GREENHOUSE,
    FRUIT_ORCHARD,
    GINSENG_VALLEY_FARM // <-- Chỉ thêm đúng 1 dòng này
}


Bước 2: Tạo duy nhất file class mới 
GinsengValleyCostStrategy.java mà không chạm vào bất kỳ file code cũ nào: 

import org.springframework.stereotype.Component;

/**
 * Lớp chiến lược mới độc lập được thêm vào hệ thống.
 * Spring sẽ tự động phát hiện annotation @Component, khởi tạo Bean, và tự động inject 
 * vào MaintenanceCostStrategyFactory thông qua Constructor.
 */
@Component
public class GinsengValleyCostStrategy implements MaintenanceCostStrategy {

    @Override
    public double calculate(FarmArea farm, int durationInMonths) {
        System.out.println("Đang tính phụ phí bảo trì cảm biến chuyên sâu và hệ thống che nắng cho vườn sâm thung lũng...");
        return durationInMonths * 6000000.0;
    }

    @Override
    public TerrainType getSupportedTerrainType() {
        return TerrainType.GINSENG_VALLEY_FARM;
    }
}


Với cấu trúc thiết kế này, logic cốt lõi trong FarmMaintenanceService và MaintenanceCostStrategyFactory hoàn toàn khép kín và an toàn trước mọi thay đổi mở rộng nghiệp vụ trong tương lai!
```

# Phần 2
### prompt:
**VAI TRÒ**
Bạn là một Senior Java Backend Engineer, chuyên gia về Spring Data JPA / Hibernate, có nhiều 
năm kinh nghiệm debug các lỗi vòng đời Entity (Entity Lifecycle) trong hệ thống production. 
Bạn đang hỗ trợ điều tra một sự cố (incident) nghiêm trọng trong dự án 
"Hệ thống Nông nghiệp thông minh" (Smart Agriculture Platform).

**BỐI CẢNH HỆ THỐNG**
Đây là một ứng dụng web nguyên khối (monolithic) viết bằng Java, sử dụng Spring Data JPA 
và MySQL. Tính năng đang gặp lỗi là "Đồng bộ dữ liệu cảm biến" (Sensor Data Sync) — nơi hệ 
thống nhận dữ liệu (nhiệt độ, độ ẩm...) từ các thiết bị IoT lắp đặt tại trang trại, sau đó 
lưu xuống database thông qua 2 entity có quan hệ `@ManyToOne`: `DailyReport` (báo cáo) 
tham chiếu đến `SensorDevice` (thiết bị cảm biến).

SỰ CỐ (INCIDENT)
Khi API tạo báo cáo hàng ngày được gọi, server trả về **HTTP 500**, kèm log lỗi: 
org.hibernate.TransientPropertyValueException: object references an unsaved transient instance - save the transient instance before flushing

**Hậu quả thực tế**:
- Dữ liệu báo cáo từ thiết bị IoT bị mất hoàn toàn (không lưu được).
- Frontend nhận về trang lỗi trắng (white screen of death) vì server trả lỗi 500 dạng 
  HTML mặc định của Spring Boot, không phải JSON có cấu trúc.

(Giả định `DailyReport` có field `@ManyToOne private SensorDevice sensorDevice;` chưa khai 
báo `cascade`, và `SensorDeviceRepository` đã tồn tại sẵn trong project nhưng chưa được 
inject/sử dụng trong service này.)

**YÊU CẦU ĐIỀU TRA & PHÂN TÍCH (BẮT BUỘC PHẢI CÓ TRƯỚC KHI ĐƯA GIẢI PHÁP)**

Trước khi đưa code sửa, hãy trình bày phần **phân tích nguyên nhân gốc rễ (Root Cause Analysis)** 
rõ ràng, bao gồm:

1. Giải thích 3 trạng thái vòng đời của Entity trong Hibernate: **Transient, Managed (Persistent), 
   Detached** — đặc điểm của mỗi trạng thái, và Hibernate phân biệt chúng dựa vào yếu tố gì 
   (gợi ý: dựa vào giá trị của trường khóa chính/identifier).
2. Chỉ rõ trong đoạn code trên, đối tượng `newSensor` đang ở trạng thái nào tại thời điểm 
   được gán vào `report.setSensorDevice(newSensor)`, và vì sao.
3. Giải thích cơ chế **Cascade** trong JPA hoạt động như thế nào khi entity cha (`DailyReport`) 
   được lưu (`save`) nhưng entity con/liên kết (`SensorDevice`) đang ở trạng thái Transient và 
   quan hệ `@ManyToOne` **không** có khai báo cascade phù hợp — đây chính là lý do Hibernate 
   throw `TransientPropertyValueException` tại thời điểm flush.
4. Nêu rõ: lỗi này xảy ra ở pha **flush** (không phải lúc gọi `save()` ngay lập tức) — giải 
   thích ngắn gọn vì sao điều này quan trọng để hiểu bản chất lỗi (liên quan đến cách Hibernate 
   quản lý Session/Persistence Context và thời điểm đồng bộ hóa với DB).

**YÊU CẦU GIẢI PHÁP (BẮT BUỘC)**

Đưa ra **2 phương án khắc phục**, phân tích ưu/nhược điểm của từng phương án, rồi đề xuất 
phương án nên dùng cho bối cảnh nghiệp vụ này (thiết bị IoT có thể là thiết bị đã tồn tại 
hoặc thiết bị mới lần đầu gửi dữ liệu):

**Phương án A — Cấu hình `CascadeType.PERSIST` tại Entity**:
- Sửa khai báo quan hệ `@ManyToOne` trong `DailyReport` để thêm `cascade = CascadeType.PERSIST` 
  (hoặc cascade phù hợp khác nếu bạn thấy cần, kèm giải thích vì sao).
- Nêu rõ rủi ro: nếu `newSensor` vô tình trùng `deviceCode` với thiết bị đã tồn tại trong DB, 
  cascade persist có thể tạo ra **dữ liệu trùng lặp (duplicate)** vì Hibernate không tự kiểm 
  tra tồn tại trước, nó chỉ insert mới theo trạng thái Transient.

**Phương án B — Sửa logic trong `SensorDataService` (kiểm tra tồn tại trước khi gán quan hệ)**:
- Inject thêm `SensorDeviceRepository`.
- Trước khi gán vào `report.setSensorDevice(...)`, kiểm tra thiết bị đã tồn tại trong DB 
  theo `deviceCode` chưa (ví dụ dùng `findByDeviceCode` + `Optional`):
  - Nếu đã tồn tại → lấy entity ở trạng thái Managed/Detached từ DB ra để gán (tránh tạo 
    instance Transient mới).
  - Nếu chưa tồn tại → lưu (`save`) thiết bị mới trước để nó trở thành Managed, sau đó mới 
    gán vào `report`.
- Đây là giải pháp đúng về mặt nghiệp vụ hơn vì tránh trùng lặp thiết bị.

**Yêu cầu kết luận**: Đề xuất dùng **kết hợp cả 2** — vẫn nên khai báo cascade hợp lý ở mức 
entity như một lớp bảo vệ, NHƯNG logic chính để chống trùng lặp dữ liệu phải nằm ở Service 
(kiểm tra tồn tại trước khi insert). Giải thích ngắn gọn vì sao chỉ dựa vào cascade là không 
đủ an toàn cho bài toán nghiệp vụ này.

**YÊU CẦU XỬ LÝ LỖI TOÀN CỤC (BẮT BUỘC)**

Bổ sung thêm cơ chế xử lý lỗi tập trung bằng `@RestControllerAdvice`, đáp ứng các tiêu chí sau:

1. Tạo class `GlobalExceptionHandler` (hoặc tên tương đương) đánh dấu `@RestControllerAdvice`.
2. Viết handler bắt các exception liên quan đến lỗi tầng Database/JPA (tối thiểu phải bắt được: 
   `DataAccessException` của Spring — lớp cha của hầu hết lỗi JPA/Hibernate runtime, bao gồm cả 
   `TransientPropertyValueException` khi nó được wrap lại; có thể bắt thêm 
   `TransientObjectException`, `ConstraintViolationException` nếu thấy cần thiết, kèm giải 
   thích ngắn vì sao chọn bắt ở mức class cha này thay vì bắt riêng từng loại exception cụ thể).
3. Khi bắt được lỗi, trả về response với:
   - HTTP Status: `500 Internal Server Error` (hoặc đề xuất status code phù hợp hơn nếu có 
     lý do, kèm giải thích).
   - Body JSON đúng format:
```json
     {
       "error": "DATABASE_ERROR",
       "message": "Không thể lưu trữ dữ liệu đồng bộ"
     }
```
1. Đảm bảo log lỗi gốc (`logger.error(...)` hoặc tương đương) ở phía server để team Dev vẫn 
   điều tra được chi tiết kỹ thuật, trong khi client chỉ nhận thông báo lỗi chung, không bị 
   lộ thông tin nhạy cảm (ví dụ: cấu trúc bảng, câu SQL...).

**YÊU CẦU OUTPUT**

Trình bày theo đúng thứ tự sau:

1. **Root Cause Analysis** — phân tích nguyên nhân gốc rễ theo đúng 4 điểm đã yêu cầu ở mục 
   "Yêu cầu điều tra & phân tích".
2. **So sánh 2 phương án khắc phục** (A và B) — ưu/nhược điểm, và kết luận phương án đề xuất.
3. **Toàn bộ code đã sửa**, bao gồm:
   - Entity `DailyReport` (phần khai báo quan hệ `@ManyToOne` với cascade phù hợp).
   - `SensorDataService` đã refactor theo phương án được chọn.
   - `GlobalExceptionHandler` với `@RestControllerAdvice`.
4. **Giải thích ngắn gọn ý nghĩa của `CascadeType.PERSIST`** (đặt ở cuối, như một đoạn tổng 
   kết kiến thức) — nó làm gì, áp dụng khi nào, khác gì với các loại cascade khác như 
   `MERGE`, `ALL`, `REMOVE` (chỉ cần nêu khác biệt ngắn, không cần đi sâu).

**RÀNG BUỘC**
- Toàn bộ giải thích và comment trong code viết bằng tiếng Việt; tên biến/method/class giữ 
  tiếng Anh theo convention Java.
- Giữ nguyên cấu trúc nghiệp vụ đã cho (entity `DailyReport`, `SensorDevice`, các field 
  `temperature`, `humidity`, `deviceCode`, `status`...), không tự ý đổi domain.
- Không bỏ qua phần Root Cause Analysis để nhảy thẳng vào code — đây là yêu cầu bắt buộc vì 
  mục tiêu là giúp team Dev hiểu bản chất lỗi, không chỉ copy-paste fix.
- Nếu có giả định nào về cấu trúc entity/repository chưa được cung cấp rõ trong đề bài 
  (ví dụ: `SensorDeviceRepository` đã có sẵn method `findByDeviceCode` hay chưa), hãy nêu rõ 
  giả định đó trong câu trả lời, hoặc hỏi lại trước khi code nếu giả định đó ảnh hưởng lớn 
  đến giải pháp.


### AI trả lời:
**I. ROOT CAUSE ANALYSIS (PHÂN TÍCH NGUYÊN NHÂN GỐC RỄ)**

1. Ba trạng thái vòng đời của Entity trong Hibernate
   
   Hibernate quản lý các thực thể (Entities) qua 3 trạng thái vòng đời dựa trên hai yếu tố chính: Sự tồn tại của giá trị Khóa chính (Identifier/ID) và Sự liên kết với Persistence Context (Session/EntityManager):
   **Transient (Tạm thời):**

    - Đặc điểm: Đối tượng Java được tạo bằng từ khóa new. Đối tượng này chưa từng được liên kết với bất kỳ Hibernate Session nào và chưa có bản ghi tương ứng nào dưới Database.
   
   - Identifier: Trường Khóa chính (id) thường là null.

   **Managed (Persistent - Đang quản lý):**
   
   - Đặc điểm: Đối tượng đã được liên kết với Hibernate Session hiện hành (Persistence Context). Bất kỳ thay đổi nào trên các trường dữ liệu của đối tượng trong trạng thái này sẽ tự động được Hibernate theo dõi và đồng bộ xuống Database ở pha flush (Dirty Checking).
   - 
   - Identifier: Đã có Khóa chính hợp lệ (do DB sinh ra hoặc được gán thủ công).
  
   **Detached (Bị ngắt liên kết):**
   - Đặc điểm: Đối tượng đã từng ở trạng thái Managed và đã có bản ghi dưới Database, nhưng Session quản lý nó đã bị đóng lại (session.close()) hoặc đối tượng bị đẩy ra khỏi Session (session.evict() hoặc session.clear()). Các thay đổi trên đối tượng này sẽ không còn được Hibernate theo dõi tự động nữa.
  
   - Identifier: Có Khóa chính hợp lệ.

2. Trạng thái của newSensor trong code gốc
Tại dòng code:
``` java
SensorDevice newSensor = new SensorDevice();
newSensor.setDeviceCode(request.getDeviceCode());
newSensor.setStatus("ACTIVE");
```
Đối tượng newSensor được khởi tạo trực tiếp qua từ khóa new và chưa qua bất kỳ thao tác lưu trữ nào (save hoặc persist). Do đó, tại thời điểm gọi report.setSensorDevice(newSensor), đối tượng newSensor đang ở trạng thái Transient.

3. Cơ chế hoạt động của Cascade khi ném ngoại lệ

Khi một Entity cha (DailyReport) giữ tham chiếu đến một Entity con (SensorDevice) thông qua quan hệ @ManyToOne, và quan hệ này không cấu hình bất kỳ cơ chế cascade nào (mặc định của JPA là không có cascade):

- Khi ta gọi reportRepo.save(report), Hibernate nhận diện được đối tượng report và đưa nó vào trạng thái Managed.
- Tuy nhiên, tại thời điểm đồng bộ dữ liệu xuống database (pha flush), Hibernate duyệt qua các liên kết của DailyReport và phát hiện ra trường sensorDevice của nó đang chứa newSensor ở trạng thái Transient (chưa được persist vào DB, chưa có ID).
- Vì không có cấu hình cascade để lan truyền hành vi persist từ cha sang con, Hibernate không thể tự ý lưu newSensor. Hibernate rơi vào trạng thái mâu thuẫn: Không thể insert bản ghi daily_report với khóa ngoại trỏ tới một bản ghi sensor_device chưa hề tồn tại. Do đó, Hibernate lập tức ném ra ngoại lệ TransientPropertyValueException để ngăn chặn việc vi phạm ràng buộc toàn vẹn dữ liệu.

4. Ý nghĩa quan trọng của việc lỗi xảy ra tại pha "flush"
Hibernate sử dụng cơ chế Write-Behind (trì hoãn ghi). Khi ta gọi reportRepo.save(report), Hibernate không lập tức thực thi câu lệnh SQL INSERT ngay xuống Database mà chỉ đưa entity vào Persistence Context (bộ nhớ cache cấp 1). Các truy vấn SQL chỉ thực sự được gửi đi và thực thi dưới Database tại pha flush (khi giao dịch kết thúc do @Transactional commit, hoặc khi ta gọi flush() thủ công, hoặc trước khi thực hiện một câu truy vấn SELECT liên quan). Hiểu được lỗi xảy ra ở pha flush rất quan trọng vì:

- Nó giúp dev nhận ra việc gọi save() thành công không đồng nghĩa với việc dữ liệu đã được ghi xuống DB an toàn.
- Nó giải thích tại sao ngoại lệ không ném ra ngay dòng reportRepo.save(report) mà ném ra khi kết thúc method/transaction.
- Nó giúp ta định hướng được các giải pháp xử lý: Đảm bảo toàn bộ đồ thị thực thể (Entity Graph) phải ở trạng thái Managed trước khi Session tiến hành flush.

**II. SO SÁNH PHƯƠNG ÁN KHẮC PHỤC**

| Tiêu chí | Phương án A (Chỉ cấu hình CascadeType.PERSIST ở Entity) | Phương án B (Kiểm tra và lưu ở Service trước khi gán) |
| :---- | :---- | :---- |
| **Cách triển khai** | Thêm thuộc tính cascade \= CascadeType.PERSIST vào @ManyToOne trong class DailyReport. | Inject SensorDeviceRepository, viết logic tìm kiếm theo deviceCode. Nếu chưa có thì lưu rồi mới gán. |
| **Ưu điểm** | \- Code ngắn gọn, không cần sửa đổi logic ở Service. \- Tận dụng tính năng ORM tự động của JPA. | \- **Chống trùng lặp dữ liệu**: Kiểm soát được luồng nghiệp vụ dựa vào mã thiết bị IoT. \- Tránh lỗi Duplicate Key nếu deviceCode là cột Unique. |
| **Nhược điểm** | \- **Nguy cơ trùng dữ liệu**: Nếu thiết bị đã tồn tại trong DB, Hibernate vẫn cố gắng tạo mới (insert) do đối tượng truyền vào là Transient, dẫn đến lỗi trùng lặp khóa hoặc trùng dữ liệu nghiệp vụ. | \- Phải viết thêm logic ở Service và truy vấn thêm DB (đọc trước khi ghi). |

#### ĐỀ XUẤT GIẢI PHÁP: KẾT HỢP CẢ 2 PHƯƠNG ÁN

* **Ở tầng Entity (DailyReport)**: Vẫn giữ cascade \= CascadeType.PERSIST (hoặc CascadeType.MERGE) đóng vai trò như một lớp phòng vệ (Guard-rail) ở tầng cấu hình ORM, đảm bảo tính toàn vẹn và ngăn chặn lỗi TransientPropertyValueException.  
* **Ở tầng Service (SensorDataService)**: Thực hiện logic kiểm tra tồn tại của thiết bị thông qua SensorDeviceRepository bằng deviceCode trước khi gán. Chỉ sử dụng cascade để tự động lưu khi chắc chắn đây là thiết bị mới. Việc chỉ dựa vào cascade là **không đủ an toàn** vì cascade không có trí thông minh nghiệp vụ để biết thiết bị đó đã tồn tại trong DB hay chưa (nó chỉ nhìn vào trạng thái của object Java hiện tại).

**III. TOÀN BỘ MÃ NGUỒN ĐÃ SỬA ĐỔI**

**IV. TỔNG KẾT KIẾN THỨC VỀ CascadeType.PERSIST**

* **CascadeType.PERSIST làm gì?** Nó quy định rằng khi thực thể cha được lưu (persist() hoặc save()), hành động lưu này sẽ được lan truyền (cascade) tự động đến các thực thể con đang liên kết với nó. Nếu thực thể con ở trạng thái Transient, Hibernate sẽ tự động lưu nó trước khi lưu thực thể cha.  
* **Khi nào áp dụng?** Thường áp dụng trong các mối quan hệ cha \- con chặt chẽ (như Order và OrderLine). Khi bạn muốn tạo đồng thời cả cha lẫn con trong cùng một yêu cầu mà không muốn gọi lưu thủ công từng đối tượng một.  
* **Khác biệt ngắn gọn với các CascadeType khác**:  
  * PERSIST: Chỉ lan truyền hành động thêm mới (persist).  
  * MERGE: Chỉ lan truyền hành động cập nhật/hợp nhất một thực thể Detached quay lại Session (merge).  
  * REMOVE: Lan truyền hành động xóa thực thể con khi thực thể cha bị xóa.  
  * ALL: Lan truyền tất cả các hành động trên (PERSIST, MERGE, REMOVE, REFRESH, DETACH) từ cha sang con.  


