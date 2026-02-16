package com.projeto.agendamento_api.repository;

import com.projeto.agendamento_api.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
}