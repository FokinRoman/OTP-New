
package com.example.otp.model;
import java.time.LocalDateTime;
public class OtpCode {
    private Long id; private Long userId; private String operationId; private String code; private String status; private LocalDateTime expiresAt;
    public OtpCode(Long id, Long userId, String operationId, String code, String status, LocalDateTime expiresAt) {
        this.id = id; this.userId = userId; this.operationId = operationId; this.code = code; this.status = status; this.expiresAt = expiresAt;
    }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getOperationId() { return operationId; }
    public String getCode() { return code; }
    public String getStatus() { return status; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}