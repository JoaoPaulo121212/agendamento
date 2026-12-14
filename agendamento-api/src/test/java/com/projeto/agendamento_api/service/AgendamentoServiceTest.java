package com.projeto.agendamento_api.service;

import com.projeto.agendamento_api.dto.AgendamentoDTO;
import com.projeto.agendamento_api.model.Agendamento;
import com.projeto.agendamento_api.model.Cliente;
import com.projeto.agendamento_api.repository.AgendamentoRepository;
import com.projeto.agendamento_api.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private AgendamentoService service;

    private Cliente clienteComNome(String nome) {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome(nome);
        return cliente;
    }

    @Test
    void criarAgendamento_associaOClienteESalva() {
        Cliente cliente = clienteComNome("João Silva");
        LocalDateTime dataHora = LocalDateTime.of(2099, 12, 25, 14, 0);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        service.criarAgendamento(new AgendamentoDTO(dataHora, "Corte de cabelo", 1L));

        ArgumentCaptor<Agendamento> captor = ArgumentCaptor.forClass(Agendamento.class);
        verify(agendamentoRepository).save(captor.capture());
        assertEquals(cliente, captor.getValue().getCliente());
        assertEquals(dataHora, captor.getValue().getDataHora());
        assertEquals("Corte de cabelo", captor.getValue().getObservacao());
    }

    @Test
    void criarAgendamento_clienteInexistente_retorna404ENaoSalva() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.criarAgendamento(new AgendamentoDTO(LocalDateTime.of(2099, 1, 1, 9, 0), "x", 99L)));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void gerarArquivoIcs_agendamentoInexistente_retorna404() {
        when(agendamentoRepository.findById(7L)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class, () -> service.gerarArquivoIcs(7L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void montarIcs_usaFormatoValidoDeDataMesmoQuandoOsSegundosSaoZero() {
        Agendamento agendamento = new Agendamento();
        agendamento.setId(5L);
        agendamento.setDataHora(LocalDateTime.of(2026, 12, 25, 14, 0)); // LocalDateTime.toString() daria "14:00"
        agendamento.setObservacao("Corte");
        agendamento.setCliente(clienteComNome("João"));

        String ics = AgendamentoService.montarIcs(agendamento, Instant.parse("2026-12-14T10:15:30Z"));

        assertTrue(ics.contains("DTSTART:20261225T140000\r\n"), ics);
        assertTrue(ics.contains("DTSTAMP:20261214T101530Z\r\n"), ics);
        assertTrue(ics.contains("UID:5@agendamento-api\r\n"), ics);
        assertTrue(ics.startsWith("BEGIN:VCALENDAR\r\n"));
        assertTrue(ics.endsWith("END:VCALENDAR\r\n"));
    }

    @Test
    void montarIcs_escapaCaracteresEspeciaisDoTexto() {
        Agendamento agendamento = new Agendamento();
        agendamento.setId(1L);
        agendamento.setDataHora(LocalDateTime.of(2026, 12, 25, 14, 30, 15));
        agendamento.setObservacao("Corte, barba; sobrancelha");
        agendamento.setCliente(clienteComNome("João"));

        String ics = AgendamentoService.montarIcs(agendamento, Instant.parse("2026-12-14T10:15:30Z"));

        assertTrue(ics.contains("SUMMARY:Corte\\, barba\\; sobrancelha - Cliente: João\r\n"), ics);
        assertTrue(ics.contains("DTSTART:20261225T143015\r\n"), ics);
    }
}
