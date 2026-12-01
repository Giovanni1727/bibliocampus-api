package com.labajos.bibliocampus_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LibroSolicitud(
    @NotBlank (message = "El titulo es obligatorio")
    @Size (max=150, message = "El titulo admite como máx 150 caracteres")
    String titulo,
    @NotBlank (message = "El autor es obligatorio") 
    @Size (max=150, message = "El autor admite como máx 120 caracteres")
    String autor, 
    @NotBlank (message = "La categoria es obligatoria") 
    @Size (max=150, message = "La categoria admite como máx 60 caracteres")
    String categoria, 
    @Min (value = 1450, message = "El año debe ser 1450 o superior")
    @Max (value= 2100, message = "El año es inválido")
    int anio,
    @Size (max = 500, message = "La url de la portada adminte como máximo 500 car")
    String portadaUrl, 
    @Min (value = 0, message = "Las copias no pueden ser negativas")
    int copiasDisponibles) {}
