
package com.example.otp.service;
import org.jsmpp.bean.*;
import org.jsmpp.session.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
public class SmsNotificationService {
    private String host, systemId, password, systemType, sourceAddress; private int port;
    public SmsNotificationService() {
        Properties p = new Properties();
        try { p.load(SmsNotificationService.class.getClassLoader().getResourceAsStream("sms.properties")); } catch(Exception e){}
        this.host = p.getProperty("smpp.host"); this.port = Integer.parseInt(p.getProperty("smpp.port", "2775"));
        this.systemId = p.getProperty("smpp.system_id"); this.password = p.getProperty("smpp.password");
        this.systemType = p.getProperty("smpp.system_type"); this.sourceAddress = p.getProperty("smpp.source_addr");
    }
    public void sendCode(String dest, String code) {
        SMPPSession session = new SMPPSession();
        try {
            session.connectAndBind(host, port, new BindParameter(BindType.BIND_TX, systemId, password, systemType, TypeOfNumber.UNKNOWN, NumberingPlanIndicator.UNKNOWN, sourceAddress));
            session.submitShortMessage(systemType, TypeOfNumber.UNKNOWN, NumberingPlanIndicator.UNKNOWN, sourceAddress, TypeOfNumber.UNKNOWN, NumberingPlanIndicator.UNKNOWN, dest, new ESMClass(), (byte)0, (byte)1, null, null, new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT), (byte)0, new GeneralDataCoding(Alphabet.ALPHA_DEFAULT), (byte)0, ("Your code: " + code).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
        } finally { session.unbindAndClose(); }
    }
}