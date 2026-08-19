package com.mustafa.chatapp.Service.ServiceImpl;

import com.mustafa.chatapp.DTO.RequestDto.SendOtpRequest;
import com.mustafa.chatapp.DTO.RequestDto.VerifyOtpRequest;
import com.mustafa.chatapp.DTO.ResponseDto.AuthResponse;
import com.mustafa.chatapp.Entity.Otp;
import com.mustafa.chatapp.Entity.RefreshToken;
import com.mustafa.chatapp.Entity.User;
import com.mustafa.chatapp.Repository.OtpRepository;
import com.mustafa.chatapp.Repository.RefreshTokenRepository;
import com.mustafa.chatapp.Repository.UserRepository;
import com.mustafa.chatapp.Security.JwtUtil;
import com.mustafa.chatapp.Service.ServiceImpl.TextBeeSmsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TextBeeSmsService textBeeSmsService;

    private final long jwtExpirationSeconds;
    private final long refreshTtlSeconds;

    private final SecureRandom secureRandom = new SecureRandom();
    private final int otpLength = 6;
    private final int otpTtlMinutes = 5;

    public AuthService(OtpRepository otpRepository,
                       UserRepository userRepository,
                       JwtUtil jwtUtil,
                       RefreshTokenRepository refreshTokenRepository,
                       TextBeeSmsService textBeeSmsService,
                       @Value("${jwt.expirationSeconds}") long jwtExpirationSeconds,
                       @Value("${jwt.refreshExpiration}") long refreshTtlSeconds) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.refreshTokenRepository = refreshTokenRepository;
        this.textBeeSmsService = textBeeSmsService;
        this.jwtExpirationSeconds = jwtExpirationSeconds;
        this.refreshTtlSeconds = refreshTtlSeconds;
    }

    // ===================== SEND OTP =====================
    @Transactional
    public void sendOtp(SendOtpRequest request) {
        String phone = request.getPhoneNumber(); // 10 digits only

        // 1. Generate 6-digit OTP
        String code = generateNumericOtp(otpLength);

        // 2. Save OTP in database (valid for 5 minutes)
        Otp otp = new Otp();
        otp.setPhoneNumber(phone);
        otp.setCode(code);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(otpTtlMinutes));
        otp.setUsed(false);

        userRepository.findByPhoneNumber(phone).ifPresent(otp::setUser);
        otpRepository.save(otp);

        // 3. Send SMS using TextBee
        String message = "Your Talkative OTP is " + code + ". Valid for 5 minutes.";
        textBeeSmsService.sendSms(phone, message);

        System.out.println("✅ OTP sent to " + phone + " → " + code);
    }

    // ===================== VERIFY OTP =====================
    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        String phone = request.getPhoneNumber();
        String code = request.getCode();

        Optional<Otp> otpOpt = otpRepository.findByPhoneNumberAndCode(phone, code);
        if (otpOpt.isEmpty()) {
            return null; // Wrong OTP
        }

        Otp otp = otpOpt.get();

        if (otp.isExpired()) {
            return null; // Expired
        }

        if (otp.isUsed()) {
            return null; // Already used
        }

        // Mark OTP as used
        otp.setUsed(true);
        otpRepository.save(otp);

        // Find or create user
        // Find or create user
        Optional<User> userOpt = userRepository.findByPhoneNumber(phone);
        User user;

        if (userOpt.isPresent()) {
            user = userOpt.get();
            user.setVerified(true);

            // Update name only if user currently has no name
            if ((user.getName() == null || user.getName().isBlank() || user.getName().equals("User"))
                    && request.getName() != null && !request.getName().isBlank()) {
                user.setName(request.getName().trim());
            }
        } else {
            user = new User();
            user.setPhoneNumber(phone);

            // Use the name coming from frontend
            if (request.getName() != null && !request.getName().isBlank()) {
                user.setName(request.getName().trim());
            } else {
                user.setName("User"); // only as last fallback
            }
            user.setVerified(true);
        }

        userRepository.save(user);

        // Generate tokens
        var claims = Collections.<String, Object>singletonMap("phone", user.getPhoneNumber());
        String accessToken = jwtUtil.generateToken(claims, user.getId().toString());

        String refreshTokenStr = UUID.randomUUID().toString();
        LocalDateTime refreshExpiry = LocalDateTime.now().plusSeconds(refreshTtlSeconds);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(refreshTokenStr);
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(refreshExpiry);
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(
                accessToken,
                jwtExpirationSeconds,
                refreshTokenStr,
                refreshTtlSeconds,
                user.getId(),
                user.getPhoneNumber(),
                user.getName()
        );
    }

    // ===================== REFRESH TOKEN =====================
    public AuthResponse refreshAccessToken(String refreshTokenStr) {
        var opt = refreshTokenRepository.findByToken(refreshTokenStr);
        if (opt.isEmpty()) return null;

        var rt = opt.get();
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(LocalDateTime.now())) return null;

        rt.setRevoked(true);
        refreshTokenRepository.save(rt);

        User user = rt.getUser();
        var claims = Collections.<String, Object>singletonMap("phone", user.getPhoneNumber());
        String accessToken = jwtUtil.generateToken(claims, user.getId().toString());

        String newRefresh = UUID.randomUUID().toString();
        LocalDateTime newRefreshExpiry = LocalDateTime.now().plusSeconds(refreshTtlSeconds);

        RefreshToken newRt = new RefreshToken();
        newRt.setToken(newRefresh);
        newRt.setUser(user);
        newRt.setExpiresAt(newRefreshExpiry);
        newRt.setRevoked(false);
        refreshTokenRepository.save(newRt);

        return new AuthResponse(
                accessToken,
                jwtExpirationSeconds,
                newRefresh,
                refreshTtlSeconds,
                user.getId(),
                user.getPhoneNumber(),
                user.getName()
        );
    }

    private String generateNumericOtp(int length) {
        int max = (int) Math.pow(10, length);
        int num = secureRandom.nextInt(max - (max / 10)) + (max / 10);
        String s = Integer.toString(num);
        if (s.length() > length) s = s.substring(0, length);
        return s;
    }
}