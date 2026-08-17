
package com.example.otp.service;
import com.example.otp.dao.*;
import com.example.otp.model.*;
import java.time.LocalDateTime;
import java.util.Random;
public class OtpService {
    private final OtpDao otpDao = new OtpDao();
    private final EmailNotificationService email = new EmailNotificationService();
    private final SmsNotificationService sms = new SmsNotificationService();
    private final TelegramNotificationService tg = new TelegramNotificationService();
    private final FileNotificationService file = new FileNotificationService();
    public void generateAndSend(Long uid, String opId, String channel, String dest) {
        OtpConfig cfg = otpDao.getConfig();
        StringBuilder code = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < cfg.getCodeLength(); i++) code.append(r.nextInt(10));
        LocalDateTime exp = LocalDateTime.now().plusSeconds(cfg.getTtlSeconds());
        otpDao.saveOtp(uid, opId, code.toString(), exp);
        switch (channel.toLowerCase()) {
            case "email": email.sendCode(dest, code.toString()); break;
            case "sms": sms.sendCode(dest, code.toString()); break;
            case "telegram": tg.sendCode(dest, code.toString()); break;
            default: file.saveCodeToFile(dest, code.toString()); break;
        }
    }
    public boolean validateCode(Long uid, String opId, String inputCode) {
        OtpCode otp = otpDao.findActiveByOperation(uid, opId);
        if (otp != null && otp.getCode().equals(inputCode)) {
            otpDao.updateStatus(otp.getId(), "USED");
            return true;
        }
        return false;
    }
}