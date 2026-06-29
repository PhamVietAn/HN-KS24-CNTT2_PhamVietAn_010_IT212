package exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Bộ xử lý lỗi tập trung toàn cục (Global Exception Handler) cho ứng dụng.
 * Giúp bắt các ngoại lệ xảy ra trong Controller/Service và trả về định dạng JSON chuẩn cho client,
 * tránh lộ thông tin nhạy cảm của hệ thống ra bên ngoài.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Bắt tất cả các exception thuộc nhánh DataAccessException của Spring.
     * 
     * Tại sao lại bắt DataAccessException?
     * - Đây là lớp cha (Root Exception) cho toàn bộ các ngoại lệ liên quan đến truy xuất dữ liệu trong Spring.
     * - Khi JPA/Hibernate ném ra TransientPropertyValueException, JDBC Exception hay ConstraintViolationException,
     *   Spring Data JPA sẽ tự động wrap chúng lại thành các subclass của DataAccessException.
     * - Bắt lớp cha này giúp đảm bảo bắt được toàn bộ các sự cố liên quan đến tầng Database/ORM mà không cần
     *   khai báo thủ công từng exception nhỏ lẻ của nhà cung cấp (Hibernate/JPA).
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponseBody> handleDatabaseException(DataAccessException ex) {
        // Ghi nhận log chi tiết tại server để đội ngũ phát triển (Dev/Ops) có thể theo dõi kỹ thuật
        logger.error("Database connection or ORM mapping error occurred: ", ex);

        // Trả về JSON chuẩn hóa cho Client để tránh hiển thị màn hình trắng (White Screen of Death)
        // và giấu đi các chi tiết kỹ thuật nhạy cảm (tên bảng, câu lệnh SQL...)
        ErrorResponseBody errorResponse = new ErrorResponseBody(
                "DATABASE_ERROR",
                "Không thể lưu trữ dữ liệu đồng bộ"
        );

        // Sử dụng HttpStatus.INTERNAL_SERVER_ERROR (500) vì đây là lỗi hệ thống phía server không xử lý được
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * DTO đại diện cho định dạng phản hồi lỗi trả về cho client.
     */
    public static class ErrorResponseBody {
        private String error;
        private String message;

        public ErrorResponseBody() {
        }

        public ErrorResponseBody(String error, String message) {
            this.error = error;
            this.message = message;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
