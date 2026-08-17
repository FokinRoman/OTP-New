
package com.example.otp.api;
import com.example.otp.dao.*;
import com.example.otp.model.User;
import com.example.otp.service.*;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.*;
public class MainApp {
    public static void main(String[] args) throws IOException {
        Database.initDatabase();
        ScheduledExecutorService sch = Executors.newScheduledThreadPool(1);
        sch.scheduleAtFixedRate(() -> new OtpDao().expireOldCodes(), 0, 1, TimeUnit.MINUTES);
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        AuthService auth = new AuthService();
        OtpService otp = new OtpService();
        UserDao ud = new UserDao();
        OtpDao od = new OtpDao();

        server.createContext("/api/auth/register", ex -> {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String[] p = new String(ex.getRequestBody().readAllBytes()).split("&");
                String u="", pw="", r="USER";
                for(String s : p) { String[] kv = s.split("="); if(kv.length==2){ if(kv[0].equals("username"))u=kv[1]; if(kv[0].equals("password"))pw=kv[1]; if(kv[0].equals("role"))r=kv[1]; } }
                boolean ok = auth.register(u, pw, r);
                send(ex, ok ? 200 : 400, ok ? "Registered" : "Failed");
            } else send(ex, 405, "Method Not Allowed");
        });

        server.createContext("/api/auth/login", ex -> {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String[] p = new String(ex.getRequestBody().readAllBytes()).split("&");
                String u="", pw="";
                for(String s : p) { String[] kv = s.split("="); if(kv.length==2){ if(kv[0].equals("username"))u=kv[1]; if(kv[0].equals("password"))pw=kv[1]; } }
                String token = auth.login(u, pw);
                send(ex, token != null ? 200 : 401, token != null ? "{\"token\":\"" + token + "\"}" : "Unauthorized");
            } else send(ex, 405, "Method Not Allowed");
        });

        server.createContext("/api/admin/config", ex -> {
            User user = auth.getUserByToken(ex.getRequestHeaders().getFirst("Authorization"));
            if (user == null || !"ADMIN".equals(user.getRole())) { send(ex, 403, "Forbidden"); return; }
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String[] p = new String(ex.getRequestBody().readAllBytes()).split("&");
                int ttl=300, len=6;
                for(String s : p) { String[] kv = s.split("="); if(kv.length==2){ if(kv[0].equals("ttl"))ttl=Integer.parseInt(kv[1]); if(kv[0].equals("length"))len=Integer.parseInt(kv[1]); } }
                od.updateConfig(ttl, len);
                send(ex, 200, "Updated");
            } else send(ex, 405, "Method Not Allowed");
        });

        server.createContext("/api/admin/users", ex -> {
            User user = auth.getUserByToken(ex.getRequestHeaders().getFirst("Authorization"));
            if (user == null || !"ADMIN".equals(user.getRole())) { send(ex, 403, "Forbidden"); return; }
            if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                List<User> list = ud.findAllNonAdmins();
                StringBuilder sb = new StringBuilder("[");
                for(int i=0; i<list.size(); i++){ User u = list.get(i); sb.append("{\"id\":").append(u.getId()).append(",\"username\":\"").append(u.getUsername()).append("\"}"); if(i<list.size()-1)sb.append(","); }
                sb.append("]");
                send(ex, 200, sb.toString());
            } else if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
                Long id = Long.parseLong(ex.getRequestURI().getQuery().split("=")[1]);
                ud.deleteUser(id);
                send(ex, 200, "Deleted");
            } else send(ex, 405, "Method Not Allowed");
        });

        server.createContext("/api/user/otp/generate", ex -> {
            User user = auth.getUserByToken(ex.getRequestHeaders().getFirst("Authorization"));
            if (user == null) { send(ex, 401, "Unauthorized"); return; }
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String[] p = new String(ex.getRequestBody().readAllBytes()).split("&");
                String opId="", ch="file", dest="";
                for(String s : p) { String[] kv = s.split("="); if(kv.length==2){ if(kv[0].equals("operationId"))opId=kv[1]; if(kv[0].equals("channel"))ch=kv[1]; if(kv[0].equals("destination"))dest=kv[1]; } }
                otp.generateAndSend(user.getId(), opId, ch, dest);
                send(ex, 200, "Generated");
            } else send(ex, 405, "Method Not Allowed");
        });

        server.createContext("/api/user/otp/validate", ex -> {
            User user = auth.getUserByToken(ex.getRequestHeaders().getFirst("Authorization"));
            if (user == null) { send(ex, 401, "Unauthorized"); return; }
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String[] p = new String(ex.getRequestBody().readAllBytes()).split("&");
                String opId="", code="";
                for(String s : p) { String[] kv = s.split("="); if(kv.length==2){ if(kv[0].equals("operationId"))opId=kv[1]; if(kv[0].equals("code"))code=kv[1]; } }
                boolean valid = otp.validateCode(user.getId(), opId, code);
                send(ex, valid ? 200 : 400, valid ? "Valid" : "Invalid");
            } else send(ex, 405, "Method Not Allowed");
        });

        server.setExecutor(null);
        server.start();
    }
    private static void send(HttpExchange ex, int code, String res) throws IOException {
        ex.sendResponseHeaders(code, res.getBytes().length);
        OutputStream os = ex.getResponseBody(); os.write(res.getBytes()); os.close();
    }
}