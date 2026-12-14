package com.projeto.agendamento_api.controller;

import com.projeto.agendamento_api.dto.AgendamentoDTO;
import com.projeto.agendamento_api.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void agendar(@RequestBody @Valid AgendamentoDTO dto) {
        service.criarAgendamento(dto);
    }
    
    @GetMapping("/{id}/exportar")
    public ResponseEntity<byte[]> baixarCalendario(@PathVariable Long id) {
        byte[] arquivo = service.gerarArquivoIcs(id);

        HttpHeaders headers = new HttpHeaders();
        // Diz para o navegador: "Não abra na tela, baixe como arquivo"
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=agendamento.ics");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/calendar"))
                .body(arquivo);
    }
}