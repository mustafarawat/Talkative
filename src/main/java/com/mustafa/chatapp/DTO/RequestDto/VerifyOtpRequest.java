package com.mustafa.chatapp.DTO.RequestDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpRequest {

    @NotBlank(message = "phoneNumber is required")
    // exact 10 digits required (e.g., 9876543210)
    @Pattern(regexp = "^[0-9]{10}$", message = "phone number must be exactly 10 digits")
    private String phoneNumber;

    @NotBlank(message = "code is required")
    // allow 4-8 digit numeric OTPs
    @Pattern(regexp = "^[0-9]{4,8}$", message = "invalid code format")
    private String code;
    private String name;
}