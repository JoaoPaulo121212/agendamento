package com.projeto.agendamento_api.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AgendamentoDTOValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void dtoValido_naoTemViolacoes() {
        var dto = new AgendamentoDTO(LocalDateTime.now().plusDays(1), "Corte", 1L);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void camposObrigatoriosNulos_geramViolacoes() {
        var dto = new AgendamentoDTO(null, "Corte", null);

        assertEquals(2, validator.validate(dto).size());
    }

    @Test
    void dataNoPassado_geraViolacao() {
        var dto = new AgendamentoDTO(LocalDateTime.now().minusDays(1), "Corte", 1L);

        assertEquals(1, validator.validate(dto).size());
    }

    @Test
    void observacaoMuitoLonga_geraViolacao() {
        var dto = new AgendamentoDTO(LocalDateTime.now().plusDays(1), "x".repeat(201), 1L);

        assertEquals(1, validator.validate(dto).size());
    }
}
