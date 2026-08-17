
package com.example.otp.service;
import java.io.*;
public class FileNotificationService {
    public void saveCodeToFile(String dest, String code) {
        try (PrintWriter out = new PrintWriter(new FileWriter("otp_codes_log.txt", true))) {
            out.println("Dest: " + dest + " | Code: " + code);
        } catch(Exception e){}
    }
}