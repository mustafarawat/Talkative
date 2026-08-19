package com.mustafa.chatapp.Service.ServiceImpl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TextBeeSmsService {

    @Value("${textbee.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendSms(String phone, String message) {
        String url = "https://api.textbee.dev/api/v1/gateway/send-sms";

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-api-key", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("recipients", List.of("+91" + phone));
        body.put("message", message);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            System.out.println("✅ TextBee SMS sent: " + response.getStatusCode());
        } catch (Exception e) {
            System.err.println("❌ TextBee SMS failed: " + e.getMessage());
            throw new RuntimeException("Failed to send OTP SMS");
        }
    }
}