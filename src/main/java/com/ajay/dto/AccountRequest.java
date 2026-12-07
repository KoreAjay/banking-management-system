package com.ajay.dto;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccountRequest(

        @NotBlank(message = "Account holder name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Account number is required")
        @Size(max = 20)
        String accountNumber

) {
}
