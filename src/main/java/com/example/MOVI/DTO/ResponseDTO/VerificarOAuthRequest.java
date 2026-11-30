package com.example.MOVI.DTO.ResponseDTO;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerificarOAuthRequest(
        @NotBlank String challenge,

        @NotBlank
        @Pattern(regexp = "\\d{6}")
        String codigo
) {
}

