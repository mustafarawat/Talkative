package com.mustafa.chatapp.Repository;

import com.mustafa.chatapp.Entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface  OtpRepository extends JpaRepository<Otp, Long> {

    // get latest OTP for a phone number
    Optional<Otp> findTopByPhoneNumberOrderByCreatedAtDesc(String phoneNumber);

    // verify by exact code & phone
    Optional<Otp> findByPhoneNumberAndCode(String phoneNumber, String code);
}
