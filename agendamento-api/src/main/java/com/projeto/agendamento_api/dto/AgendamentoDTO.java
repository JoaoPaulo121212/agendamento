package com.projeto.agendamento_api.dto;

import java.time.LocalDateTime;

// Record: Novidade do Java 14+, perfeito para DTOs (imutável e limpo)
public record AgendamentoDTO(
    LocalDateTime dataHora,
    String observacao,
    Long idCliente // Recebemos só o ID, não o objeto Cliente inteiro
) {
}