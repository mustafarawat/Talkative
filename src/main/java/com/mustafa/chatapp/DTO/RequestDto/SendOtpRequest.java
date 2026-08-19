package com.mustafa.chatapp.DTO.RequestDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendOtpRequest {
    @NotBlank(message = "phoneNumber is required")
    // exact 10 digits (e.g., 9876543210). No +, no spaces.
    @Pattern(regexp = "^[0-9]{10}$", message = "phone number must be exactly 10 digits")
    private String phoneNumber;
    // optional display name provided during registration
    private String name;
}