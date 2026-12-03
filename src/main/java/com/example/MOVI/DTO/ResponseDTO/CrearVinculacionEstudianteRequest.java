package com.example.MOVI.DTO.ResponseDTO;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearVinculacionEstudianteRequest(

        @NotBlank(message = "La universidad es obligatoria")
        @Size(max = 150)
        String universidad,

        @NotBlank(message = "El programa académico es obligatorio")
        @Size(max = 150)
        String programaAcademico

) {
}

