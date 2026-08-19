package com.mustafa.chatapp.Service.ServiceImpl;
import com.mustafa.chatapp.Service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SimulatedSmsService implements SmsService {
    private static final Logger logger = LoggerFactory.getLogger(SimulatedSmsService.class);
    @Override
    public void sendOtp(String phoneNumber, String code) {
        // In production replace with real SMS provider (Twilio, AWS SNS, etc.)
        logger.info("[SIM SMS] Sending OTP {} to {}", code, phoneNumber);
        // For local dev we can also print to stdout if needed
        System.out.println("[SIM SMS] OTP for " + phoneNumber + " is: " + code);
    }
}