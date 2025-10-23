# 🏨 Hotel Reservation Management API

API REST completa para gestão de reservas de hotel, cobrindo o ciclo: **reserva → check-in → check-out**

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura](#arquitetura)
- [Entidades e Regras de Negócio](#entidades-e-regras-de-negócio)
- [Como Executar](#como-executar)
- [Endpoints da API](#endpoints-da-api)
- [Exemplos de Requisições](#exemplos-de-requisições)
- [Swagger/OpenAPI](#swaggeropenapi)
- [Banco de Dados](#banco-de-dados)

---

## 👥 Autores

- **FIAP - Checkpoint 2**
- **Disciplina**: Desenvolvimento de Aplicações Java

- André Lambert – RM 99148
- Felipe Cortez - RM 99750
- Julia Lins - RM 98690
- Luis Barreto - RM 99210
- Victor Aranda - RM 99667

## 🎯 Sobre o Projeto

Sistema de gerenciamento de reservas de hotel desenvolvido com Spring Boot 4.0, seguindo as melhores práticas de desenvolvimento:

- ✅ Arquitetura em 3 camadas (Controller → Service → Repository)
- ✅ Validação de dados com Bean Validation
- ✅ Tratamento centralizado de exceções
- ✅ Migrações versionadas com Flyway
- ✅ Documentação OpenAPI/Swagger
- ✅ Uso correto de Status Codes HTTP
- ✅ DTOs para entrada e saída de dados

### Funcionalidades Principais

1. **Gestão de Hóspedes**: Cadastro, consulta, atualização e exclusão
2. **Gestão de Quartos**: Cadastro, consulta, atualização e exclusão (com proteção)
3. **Gestão de Reservas**: 
   - Criar reserva com validação de disponibilidade
   - Atualizar reserva (apenas status CREATED)
   - Realizar check-in
   - Realizar check-out com cálculo automático de valor
   - Cancelar reserva (apenas status CREATED)

---

## 🛠️ Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 4.0.0-M2**
  - Spring Web
  - Spring Data JPA
  - Spring Validation
- **H2 Database** (em memória)
- **Flyway** (migrações de banco)
- **SpringDoc OpenAPI 3** (documentação)
- **Maven** (gerenciamento de dependências)

---

## 🏗️ Arquitetura

### Camadas

```
┌─────────────────────────────────────┐
│         API Layer (Controllers)      │
│  - GuestController                   │
│  - RoomController                    │
│  - ReservationController             │
└─────────────────────────────────────┘
                  ↓
┌─────────────────────────────────────┐
│      Service Layer (Business Logic)  │
│  - GuestService                      │
│  - RoomService                       │
│  - ReservationService                │
│  - Validações de regras de negócio  │
└─────────────────────────────────────┘
                  ↓
┌─────────────────────────────────────┐
│    Repository Layer (Data Access)    │
│  - GuestRepository                   │
│  - RoomRepository                    │
│  - ReservationRepository             │
└─────────────────────────────────────┘
                  ↓
┌─────────────────────────────────────┐
│          H2 Database                 │
└─────────────────────────────────────┘
```

### Estrutura de Pacotes

```
br.com.fiap.byteshoponlineapp
├── api/
│   ├── dto/                    # Request/Response DTOs
│   ├── exception/              # Global Exception Handler
│   └── *Controller.java        # Controllers REST
├── domain/
│   ├── exception/              # Exceções customizadas
│   ├── vo/                     # Value Objects
│   ├── *Repository.java        # Interfaces JPA
│   └── *.java                  # Entidades
├── service/
│   └── *Service.java           # Serviços (lógica de negócio)
└── infrastructure/
    └── *Config.java            # Configurações
```

---

## 📦 Entidades e Regras de Negócio

### 🧑 Hóspede (Guest)

**Atributos:**
- `id` (Long)
- `fullName` (String) - Nome completo
- `document` (DocumentoVO) - CPF/Passaporte
- `email` (EmailVO) - E-mail único
- `phone` (PhoneVO) - Telefone

**Validações:**
- Documento e e-mail devem ser únicos
- Todos os campos são obrigatórios

---

### 🛏️ Quarto (Room)

**Atributos:**
- `id` (Long)
- `roomNumber` (String) - Número único do quarto
- `type` (RoomType) - STANDARD | DELUXE | SUITE
- `capacity` (Integer) - Capacidade de hóspedes
- `pricePerNight` (BigDecimal) - Preço por diária
- `status` (RoomStatus) - ATIVO | INATIVO

**Regras:**
- Número do quarto deve ser único
- Não é possível excluir quartos com reservas ativas
- Quartos INATIVO não aceitam novas reservas

---

### 📅 Reserva (Reservation)

**Atributos:**
- `id` (Long)
- `guest` (Guest) - Hóspede
- `room` (Room) - Quarto
- `expectedCheckInDate` (LocalDate) - Data prevista de check-in
- `expectedCheckOutDate` (LocalDate) - Data prevista de check-out
- `status` (ReservationStatus) - CREATED | CHECKED_IN | CHECKED_OUT | CANCELED
- `estimatedValue` (BigDecimal) - Valor estimado
- `finalValue` (BigDecimal) - Valor final (calculado no check-out)
- `actualCheckInDateTime` (LocalDateTime) - Data/hora real do check-in
- `actualCheckOutDateTime` (LocalDateTime) - Data/hora real do check-out
- `numberOfGuests` (Integer) - Número de hóspedes
- `createdAt` (LocalDateTime)
- `updatedAt` (LocalDateTime)

**Máquina de Estados (FSM):**

```
CREATED ──[check-in]──> CHECKED_IN ──[check-out]──> CHECKED_OUT
   │
   └──[cancelar]──> CANCELED
```

**Regras de Negócio:**

1. **Datas Válidas**: `checkOut > checkIn`
   - ❌ Violação → `400 Bad Request` + `InvalidDateRangeException`

2. **Disponibilidade**: Sem sobreposição de períodos (exceto CANCELED/CHECKED_OUT)
   - ❌ Violação → `409 Conflict` + `RoomUnavailableException`

3. **Capacidade**: `numberOfGuests ≤ room.capacity`
   - ❌ Violação → `400 Bad Request` + `CapacityExceededException`

4. **Transições de Status**:
   - Check-in só de CREATED
   - Check-out só de CHECKED_IN
   - Cancelamento só de CREATED
   - ❌ Violação → `409 Conflict` + `InvalidReservationStateException`

5. **Janela de Check-in**: Permitido a partir da data prevista

6. **Cálculo de Valores**:
   - `estimatedValue = (checkOutDate - checkInDate) × pricePerNight`
   - `finalValue = (actualCheckOut - actualCheckIn) × pricePerNight` (min 1 diária)

---

## 🚀 Como Executar

### Pré-requisitos

- Java 17+
- Maven 3.8+

### Passos

1. **Clone o repositório**
   ```bash
   git clone <url-do-repositorio>
   cd HotelCP2
   ```

2. **Compile o projeto**
   ```bash
   mvn clean install
   ```

3. **Execute a aplicação**
   ```bash
   mvn spring-boot:run
   ```

4. **A aplicação estará disponível em:**
   - API: `http://localhost:8080`
   - H2 Console: `http://localhost:8080/h2-console`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`

### Acesso ao H2 Console

- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:byteshop_db`
- **Username**: `sa`
- **Password**: _(deixar em branco)_

---

## 🌐 Endpoints da API

### 👤 Hóspedes

| Método | Endpoint | Descrição | Status Code |
|--------|----------|-----------|-------------|
| POST | `/api/guests` | Criar hóspede | 201 Created |
| GET | `/api/guests` | Listar todos | 200 OK |
| GET | `/api/guests/{id}` | Buscar por ID | 200 OK / 404 Not Found |
| PUT | `/api/guests/{id}` | Atualizar | 200 OK / 404 Not Found |
| DELETE | `/api/guests/{id}` | Excluir | 204 No Content / 404 Not Found |

### 🛏️ Quartos

| Método | Endpoint | Descrição | Status Code |
|--------|----------|-----------|-------------|
| POST | `/api/rooms` | Criar quarto | 201 Created |
| GET | `/api/rooms` | Listar todos | 200 OK |
| GET | `/api/rooms?status=ATIVO` | Filtrar por status | 200 OK |
| GET | `/api/rooms/{id}` | Buscar por ID | 200 OK / 404 Not Found |
| PUT | `/api/rooms/{id}` | Atualizar | 200 OK / 404 Not Found |
| DELETE | `/api/rooms/{id}` | Excluir | 204 No Content / 409 Conflict |

### 📅 Reservas

| Método | Endpoint | Descrição | Status Code |
|--------|----------|-----------|-------------|
| POST | `/api/reservations` | Criar reserva | 201 Created / 409 Conflict |
| GET | `/api/reservations` | Listar todas | 200 OK |
| GET | `/api/reservations?status=CREATED` | Filtrar por status | 200 OK |
| GET | `/api/reservations/{id}` | Buscar por ID | 200 OK / 404 Not Found |
| GET | `/api/reservations/guest/{guestId}` | Por hóspede | 200 OK |
| GET | `/api/reservations/room/{roomId}` | Por quarto | 200 OK |
| PUT | `/api/reservations/{id}` | Atualizar | 200 OK / 409 Conflict |
| POST | `/api/reservations/{id}/check-in` | Check-in | 200 OK / 409 Conflict |
| POST | `/api/reservations/{id}/check-out` | Check-out | 200 OK / 409 Conflict |
| DELETE | `/api/reservations/{id}` | Cancelar | 204 No Content / 409 Conflict |

---

## 📝 Exemplos de Requisições

### Criar Hóspede

```bash
curl -X POST http://localhost:8080/api/guests \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Carlos Mendes",
    "document": "111.222.333-44",
    "email": "carlos.mendes@email.com",
    "phone": "(11) 99999-8888"
  }'
```

**Resposta (201 Created):**
```json
{
  "id": 5,
  "fullName": "Carlos Mendes",
  "document": "111.222.333-44",
  "email": "carlos.mendes@email.com",
  "phone": "(11) 99999-8888"
}
```

---

### Criar Quarto

```bash
curl -X POST http://localhost:8080/api/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "roomNumber": "501",
    "type": "DELUXE",
    "capacity": 3,
    "pricePerNight": 300.00,
    "status": "ATIVO"
  }'
```

---

### Criar Reserva

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "guestId": 1,
    "roomId": 1,
    "expectedCheckInDate": "2025-10-25",
    "expectedCheckOutDate": "2025-10-28",
    "numberOfGuests": 2
  }'
```

**Resposta (201 Created):**
```json
{
  "id": 1,
  "guestId": 1,
  "guestName": "João Silva",
  "roomId": 1,
  "roomNumber": "101",
  "expectedCheckInDate": "2025-10-25",
  "expectedCheckOutDate": "2025-10-28",
  "status": "CREATED",
  "estimatedValue": 450.00,
  "finalValue": null,
  "actualCheckInDateTime": null,
  "actualCheckOutDateTime": null,
  "numberOfGuests": 2,
  "createdAt": "2025-10-23T14:30:00",
  "updatedAt": "2025-10-23T14:30:00"
}
```

---

### Realizar Check-in

```bash
curl -X POST http://localhost:8080/api/reservations/1/check-in
```

**Resposta (200 OK):**
```json
{
  "id": 1,
  "status": "CHECKED_IN",
  "actualCheckInDateTime": "2025-10-25T15:00:00",
  ...
}
```

---

### Realizar Check-out

```bash
curl -X POST http://localhost:8080/api/reservations/1/check-out
```

**Resposta (200 OK):**
```json
{
  "id": 1,
  "status": "CHECKED_OUT",
  "actualCheckOutDateTime": "2025-10-28T11:00:00",
  "finalValue": 450.00,
  ...
}
```

---

### Cenários de Erro

#### Tentativa de reserva com sobreposição

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "guestId": 2,
    "roomId": 1,
    "expectedCheckInDate": "2025-10-27",
    "expectedCheckOutDate": "2025-10-30",
    "numberOfGuests": 2
  }'
```

**Resposta (409 Conflict):**
```json
{
  "timestamp": "2025-10-23T14:35:00",
  "status": 409,
  "error": "Conflict",
  "message": "Quarto não disponível para o período solicitado (há sobreposição com outra reserva)",
  "path": "/api/reservations"
}
```

---

## 📚 Swagger/OpenAPI

Acesse a documentação interativa da API:

**URL**: `http://localhost:8080/swagger-ui.html`

Você pode testar todos os endpoints diretamente pela interface do Swagger!

---

## 🗄️ Banco de Dados

### Migrações Flyway

As migrações são executadas automaticamente na inicialização:

1. **V1**: Criação da tabela `guests`
2. **V2**: Criação da tabela `rooms`
3. **V3**: Criação da tabela `reservations` (com FKs e índices)
4. **V4**: Inserção de dados iniciais (4 hóspedes e 10 quartos)

### Dados de Seed (Exemplo)

**Hóspedes:**
- João Silva (123.456.789-00)
- Maria Santos (987.654.321-00)
- Pedro Oliveira (456.789.123-00)
- Ana Costa (321.654.987-00)

**Quartos:**
- 101-103: STANDARD (R$ 150/noite)
- 201-203: DELUXE (R$ 250/noite)
- 301-303: SUITE (R$ 400/noite, 303 INATIVO)
- 401: SUITE (R$ 500/noite)

---

## 🧪 Testando a API

### Usando cURL

Todos os exemplos acima podem ser executados via terminal.

### Usando Postman/Insomnia

Importe a coleção do Swagger:
1. Acesse `http://localhost:8080/v3/api-docs`
2. Copie o JSON
3. Importe no Postman/Insomnia

---

## 🔒 Status Codes Utilizados

| Código | Significado | Quando é usado |
|--------|-------------|----------------|
| 200 OK | Sucesso | GET, PUT bem-sucedidos |
| 201 Created | Criado | POST bem-sucedido |
| 204 No Content | Sem conteúdo | DELETE bem-sucedido |
| 400 Bad Request | Requisição inválida | Validação de dados, datas inválidas, capacidade excedida |
| 404 Not Found | Não encontrado | Recurso não existe |
| 409 Conflict | Conflito | Sobreposição de reservas, transição de estado inválida, exclusão bloqueada |
| 500 Internal Server Error | Erro interno | Erro não tratado |

---

## 📄 Licença

Este projeto está sob a licença Apache 2.0.

---

## 🎓 Observações Importantes

✅ **Arquitetura MVC (3 camadas)** implementada  
✅ **Validações** com Bean Validation  
✅ **Tratamento de exceções** centralizado  
✅ **Migrações versionadas** com Flyway  
✅ **Seeds de dados** para facilitar testes  
✅ **Swagger/OpenAPI** para documentação  
✅ **Status Codes** corretos conforme REST  
✅ **DTOs** para todas as operações  
✅ **Regras de negócio** validadas na camada de serviço  

---

**Bons testes! 🚀**
