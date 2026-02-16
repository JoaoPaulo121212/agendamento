# 📅 Agendamento API

API REST desenvolvida para gestão de agendamentos de serviços (ex: barbearias, manicures), com foco em relacionamentos de banco de dados e integração com calendários digitais.

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3** (Web, Data JPA)
- **PostgreSQL** (Container Docker)
- **Lombok** (Produtividade)
- **Swagger / OpenAPI 3** (Documentação viva)
- **Geração de Arquivos (.ics)**: Integração nativa com Google Calendar, Outlook e Apple Calendar.

## ⚙️ Funcionalidades

- **Cadastro de Clientes**: Persistência de dados cadastrais.
- **Agendamento de Serviços**: Relacionamento `OneToMany` (Um cliente possui vários agendamentos).
- **Validação de Regras**: Verificação de existência do cliente antes do agendamento.
- **Exportação para Agenda**: Endpoint exclusivo que gera um arquivo `.ics` para o usuário salvar o compromisso no celular ou computador.

## 🛠️ Como Rodar o Projeto

### Pré-requisitos
- Java 17+
- Docker (para o banco de dados)

### Passo 1: Subir o Banco de Dados
Execute o comando abaixo no terminal para criar o container do PostgreSQL:

```bash
docker run --name agendamento-db -e POSTGRES_PASSWORD=senha_secreta -e POSTGRES_DB=agendamento -p 5432:5432 -d postgres
```
Passo 2: Rodar a Aplicação
No terminal, dentro da pasta do projeto:
```bash
./mvnw spring-boot:run
```
Passo 3: Acessar a Documentação
Com o servidor rodando, acesse o Swagger para testar os endpoints:
👉 http://localhost:8080/swagger-ui/index.html

(Nota: Se a porta 8080 estiver ocupada, verifique se a aplicação subiu na 8081)

🧪 Testando os Endpoints
1. Criar Cliente
POST /clientes

```JSON

{
  "nome": "João Silva",
  "telefone": "11 99999-8888"
}
```
2. Criar Agendamento
POST /agendamentos
(Certifique-se de usar o ID de um cliente existente)
```JSON
{
  "dataHora": "2026-12-25T14:00:00",
  "observacao": "Corte de Cabelo",
  "idCliente": 1
}
```
3. Baixar Calendário (Diferencial) 🌟
GET /agendamentos/{id}/exportar

Acesse este endpoint pelo navegador ou Swagger.

O sistema fará o download automático de um arquivo agendamento.ics.

Ao abrir, ele será reconhecido pela agenda do seu sistema operacional.

📂 Estrutura do Projeto
O projeto segue a arquitetura em camadas:

Controller: Camada REST.

Service: Regras de negócio e geração do arquivo .ics.

Repository: Interface com o banco de dados (Spring Data JPA).

Model: Entidades JPA (@Entity).

DTO: Objetos de transferência de dados (Records).

Desenvolvido para fins de estudo em Java e Spring Boot.
