package com.placement.tracker.service;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RegisterForm {
    @NotBlank(message = "Full name is required")
    private String fullName;
    @NotBlank(message = "Email is required") @Email(message = "Enter a valid email")
    private String email;
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    @NotBlank(message = "Branch is required")
    private String branch;
    @NotNull(message = "CGPA is required") @DecimalMin(value = "0.0", message = "CGPA must be 0-10") @DecimalMax(value = "10.0", message = "CGPA must be 0-10")
    private Double cgpa;
    @NotNull(message = "Graduation year is required") @Min(2000) @Max(2100)
    private Integer graduationYear;
}
