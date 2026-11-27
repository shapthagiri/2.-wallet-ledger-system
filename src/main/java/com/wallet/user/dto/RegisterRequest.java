package com.wallet.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record RegisterRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "Password is required")  // max = 72 bcz bcrypt has 72-byte limit
        @Size(min = 8, max = 72, message = "Password must contain between 8 and 72 characters")
        String password

) {

}
