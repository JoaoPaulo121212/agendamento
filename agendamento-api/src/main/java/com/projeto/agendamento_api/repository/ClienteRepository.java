package com.projeto.agendamento_api.repository;

import com.projeto.agendamento_api.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}