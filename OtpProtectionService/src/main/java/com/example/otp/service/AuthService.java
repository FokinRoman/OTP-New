
package com.example.otp.service;
import com.example.otp.dao.*;
import com.example.otp.model.User;
import java.time.LocalDateTime;
import java.util.UUID;
public class AuthService {
    private final UserDao userDao = new UserDao();
    private final SessionDao sessionDao = new SessionDao();
    public boolean register(String u, String p, String r) {
        if ("ADMIN".equalsIgnoreCase(r) && userDao.adminExists()) return false;
        return userDao.createUser(u, Integer.toString(p.hashCode()), r);
    }
    public String login(String u, String p) {
        User user = userDao.findByUsername(u);
        if (user != null && user.getPasswordHash().equals(Integer.toString(p.hashCode()))) {
            String token = UUID.randomUUID().toString();
            sessionDao.saveSession(token, user.getId(), LocalDateTime.now().plusHours(2));
            return token;
        }
        return null;
    }
    public User getUserByToken(String token) {
        if (token == null) return null;
        Long uid = sessionDao.getUserIdByToken(token);
        if (uid == null) return null;
        for (User u : userDao.findAllNonAdmins()) if (u.getId().equals(uid)) return u;
        User admin = userDao.findByUsername("admin");
        if (admin != null && admin.getId().equals(uid)) return admin;
        return null;
    }
}