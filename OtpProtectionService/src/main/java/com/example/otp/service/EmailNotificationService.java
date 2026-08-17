
package com.example.otp.service;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
public class EmailNotificationService {
    private final Session session; private final String fromEmail;
    public EmailNotificationService() {
        Properties p = new Properties();
        try { p.load(EmailNotificationService.class.getClassLoader().getResourceAsStream("email.properties")); } catch(Exception e){}
        String u = p.getProperty("email.username"); String pwd = p.getProperty("email.password");
        this.fromEmail = p.getProperty("email.from");
        this.session = Session.getInstance(p, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() { return new PasswordAuthentication(u, pwd); }
        });
    }
    public void sendCode(String to, String code) {
        try {
            Message m = new MimeMessage(session);
            m.setFrom(new InternetAddress(fromEmail));
            m.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
            m.setSubject("Your OTP Code");
            m.setText("Your code: " + code);
            Transport.send(m);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}