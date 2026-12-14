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
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
public class AgendamentoService {

    // Formato de data do iCalendar (RFC 5545): horário local "flutuante" e horário UTC com sufixo Z
    private static final DateTimeFormatter ICS_LOCAL = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private static final DateTimeFormatter ICS_UTC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");
    private static final String CRLF = "\r\n"; // o padrão exige CRLF entre as linhas

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;

    public AgendamentoService(AgendamentoRepository agendamentoRepository, ClienteRepository clienteRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.clienteRepository = clienteRepository;
    }

    public void criarAgendamento(AgendamentoDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.idCliente())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));

        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(dto.dataHora());
        agendamento.setObservacao(dto.observacao());
        agendamento.setCliente(cliente);

        agendamentoRepository.save(agendamento);
    }

    public byte[] gerarArquivoIcs(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));

        return montarIcs(agendamento, Instant.now()).getBytes(StandardCharsets.UTF_8);
    }

    // Separado do acesso ao banco para ser testado sem Spring (o "agora" entra como parametro)
    static String montarIcs(Agendamento agendamento, Instant agora) {
        String resumo = agendamento.getObservacao() + " - Cliente: " + agendamento.getCliente().getNome();

        return String.join(CRLF,
                "BEGIN:VCALENDAR",
                "VERSION:2.0",
                "PRODID:-//Agendamento API//PT",
                "BEGIN:VEVENT",
                "UID:" + agendamento.getId() + "@agendamento-api",
                "DTSTAMP:" + ICS_UTC.format(agora.atZone(ZoneOffset.UTC)),
                "DTSTART:" + ICS_LOCAL.format(agendamento.getDataHora()),
                "SUMMARY:" + escaparTexto(resumo),
                "DESCRIPTION:Agendamento confirmado via API.",
                "END:VEVENT",
                "END:VCALENDAR") + CRLF;
    }

    // Em campos de texto do iCalendar, \ ; , e quebra de linha precisam de escape
    static String escaparTexto(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n");
    }
}
