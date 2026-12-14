# 📅 Agendamento API

API REST para gestão de agendamentos de serviços (ex.: barbearias, manicures), com foco em relacionamentos de banco de dados e integração com calendários digitais.

## 🚀 Tecnologias

- **Java 17**
- **Spring Boot 4.0.2** (Web MVC, Data JPA, Validation)
- **PostgreSQL** (container Docker)
- **Lombok**
- **Swagger / OpenAPI 3** (springdoc)
- **JUnit 5, Mockito, MockMvc e H2** nos testes
- **Arquivo `.ics`**: compatível com Google Calendar, Outlook e Apple Calendar

## ⚙️ Funcionalidades

- **Cadastro de clientes** (`nome` obrigatório).
- **Agendamento de serviços**: relação `OneToMany` (um cliente tem vários agendamentos).
- **Validação de entrada** (Bean Validation): data e hora obrigatórias e futuras, `idCliente` obrigatório, observação com até 200 caracteres. Dados inválidos retornam `400`.
- **Regra de negócio**: o cliente precisa existir, senão retorna `404`.
- **Exportação para agenda**: gera um arquivo `.ics` no formato do RFC 5545 (datas válidas, quebras de linha CRLF e escape de `,` e `;` no texto).

## 🛠️ Como rodar

### Pré-requisitos
- Java 17+
- Docker (para o banco)

### 1. Defina a senha do banco (nada de senha no repositório)
```bash
export DB_PASSWORD=escolha_uma_senha
```
Variáveis opcionais: `DB_URL` (padrão `jdbc:postgresql://localhost:5432/agendamento`), `DB_USERNAME` (padrão `postgres`) e `SHOW_SQL` (padrão `false`).

### 2. Suba o PostgreSQL
```bash
docker run --name agendamento-db -e POSTGRES_PASSWORD=$DB_PASSWORD -e POSTGRES_DB=agendamento -p 5432:5432 -d postgres
```

### 3. Rode a aplicação
```bash
cd agendamento-api
./mvnw spring-boot:run
```

### 4. Documentação interativa
http://localhost:8080/swagger-ui/index.html

## 🧪 Testes

```bash
cd agendamento-api
./mvnw test
```

Os testes não precisam de PostgreSQL (usam H2 em memória) e cobrem:
- regras do service (cliente inexistente, agendamento criado e associado ao cliente);
- geração do `.ics` (formato das datas, CRLF e escape de caracteres);
- validação do DTO;
- fluxo completo via HTTP: criar cliente, agendar, exportar `.ics`, respostas `400` e `404`.

## 🔌 Endpoints

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| POST | `/clientes` | Cadastra um cliente | `201`, `400` |
| POST | `/agendamentos` | Cria um agendamento | `201`, `400`, `404` |
| GET | `/agendamentos/{id}/exportar` | Baixa o `.ics` do agendamento | `200`, `404` |

Exemplo de cliente:
```json
{ "nome": "João Silva", "telefone": "11 99999-8888" }
```

Exemplo de agendamento (a data precisa estar no futuro e o `idCliente` deve existir):
```json
{ "dataHora": "2026-12-25T14:00:00", "observacao": "Corte de cabelo", "idCliente": 1 }
```

## 📂 Estrutura

Arquitetura em camadas: `controller` (REST), `service` (regras de negócio e geração do `.ics`), `repository` (Spring Data JPA), `model` (entidades) e `dto` (records).

Projeto desenvolvido para estudo de Java e Spring Boot.
