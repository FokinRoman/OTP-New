
package com.example.otp.service;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
public class TelegramNotificationService {
    public void sendCode(String dest, String code) {
        try {
            String msg = URLEncoder.encode(dest + ", your code is: " + code, StandardCharsets.UTF_8);
            String url = "https://api.telegram.org/botTOKEN/sendMessage?chat_id=CHAT_ID&text=" + msg;
            HttpClient.newHttpClient().send(HttpRequest.newBuilder().uri(URI.create(url)).GET().build(), HttpResponse.BodyHandlers.ofString());
        } catch(Exception e){}
    }
}