package com.projeto.agendamento_api.service;

import com.projeto.agendamento_api.dto.AgendamentoDTO;
import com.projeto.agendamento_api.model.Agendamento;
import com.projeto.agendamento_api.model.Cliente;
import com.projeto.agendamento_api.repository.AgendamentoRepository;
import com.projeto.agendamento_api.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;

    public AgendamentoService(AgendamentoRepository agendamentoRepository, ClienteRepository clienteRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.clienteRepository = clienteRepository;
    }

    public void criarAgendamento(AgendamentoDTO dto) {
        // 1. Busca o cliente pelo ID. Se não achar, erro 404.
        Cliente cliente = clienteRepository.findById(dto.idCliente())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));

        // 2. Cria o objeto de agendamento
        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(dto.dataHora());
        agendamento.setObservacao(dto.observacao());
        agendamento.setCliente(cliente); // Associa o cliente recuperado

        // 3. Salva
        agendamentoRepository.save(agendamento);
    }

    public byte[] gerarArquivoIcs(Long id) {
        // 1. Busca o agendamento
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));

        // 2. Monta o texto no padrão VCALENDAR (Formato universal de agenda)
        String conteudo = "BEGIN:VCALENDAR\n" +
                "VERSION:2.0\n" +
                "PRODID:-//Seu Portfolio//Agendamento//PT\n" +
                "BEGIN:VEVENT\n" +
                "UID:" + agendamento.getId() + "\n" +
                "DTSTAMP:" + LocalDateTime.now().toString().replace("-", "").replace(":", "").split("\\.")[0] + "Z\n" +
                "DTSTART:" + agendamento.getDataHora().toString().replace("-", "").replace(":", "") + "\n" +
                "SUMMARY:" + agendamento.getObservacao() + " - Cliente: " + agendamento.getCliente().getNome() + "\n" +
                "DESCRIPTION:Agendamento confirmado via API.\n" +
                "END:VEVENT\n" +
                "END:VCALENDAR";

        // 3. Retorna como bytes (arquivo)
        return conteudo.getBytes(StandardCharsets.UTF_8);
    }
}