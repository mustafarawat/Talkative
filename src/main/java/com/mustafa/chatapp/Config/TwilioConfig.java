//package com.mustafa.chatapp.Config;
//
//import com.twilio.Twilio;
//import jakarta.annotation.PostConstruct;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class TwilioConfig {
//
//    @Value("${twilio.account.sid}")
//    private String accountSid;
//
//    @Value("${twilio.auth.token}")
//    private String authToken;
//
//    @Value("${twilio.phone.number}")
//    private String fromNumber;
//
//    @Value("${twilio.verify.service-sid}")
//    private String verifyServiceSid;
//
//    @PostConstruct
//    public void init() {
//        Twilio.init(accountSid, authToken);
//    }
//
//    public String getVerifyServiceSid() {
//        return verifyServiceSid;
//    }
//
//}