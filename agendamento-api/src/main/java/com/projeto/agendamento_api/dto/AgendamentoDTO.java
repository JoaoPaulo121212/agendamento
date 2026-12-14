package com.projeto.agendamento_api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Record: DTO imutável. Recebemos só o ID do cliente, nao o objeto inteiro.
public record AgendamentoDTO(
    @NotNull(message = "A data e hora são obrigatórias")
    @Future(message = "A data e hora devem ser futuras")
    LocalDateTime dataHora,

    @Size(max = 200, message = "A observação deve ter no máximo 200 caracteres")
    String observacao,

    @NotNull(message = "O id do cliente é obrigatório")
    Long idCliente
) {
}
