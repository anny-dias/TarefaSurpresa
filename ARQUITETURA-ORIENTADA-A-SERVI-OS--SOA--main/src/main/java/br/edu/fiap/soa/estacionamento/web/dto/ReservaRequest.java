package br.edu.fiap.soa.estacionamento.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Schema(description = "Dados para reservar uma vaga de estacionamento")
public class ReservaRequest {
    @Schema(example = "ABC-1D23")
    @NotBlank
    private String placa;

    @Schema(example = "Fiat Argo 1.3")
    private String modelo;

    @Schema(example = "Preto")
    private String cor;

    @Schema(example = "A12")
    @NotBlank
    private String vaga;

    @Schema(example = "2025-09-02T10:00:00", description = "Data/hora desejada para utilização da vaga")
    @NotNull
    private LocalDateTime dataReserva;
}