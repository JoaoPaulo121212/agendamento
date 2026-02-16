package com.projeto.agendamento_api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Agendamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataHora;
    private String observacao; // Ex: "Corte e Barba"

    // Relacionamento: Muitos agendamentos para um cliente
    @ManyToOne 
    @JoinColumn(name = "id_cliente") // Cria uma coluna id_cliente na tabela agendamento
    private Cliente cliente;
}