
package com.example.otp.model;
public class OtpConfig {
    private int ttlSeconds; private int codeLength;
    public OtpConfig(int ttlSeconds, int codeLength) { this.ttlSeconds = ttlSeconds; this.codeLength = codeLength; }
    public int getTtlSeconds() { return ttlSeconds; }
    public int getCodeLength() { return codeLength; }
}