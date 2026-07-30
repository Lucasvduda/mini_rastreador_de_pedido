# 🛵 Mini Rastreador de Pedidos

Sistema simplificado de rastreamento de pedidos de delivery, desenvolvido como
desafio técnico. O projeto é dividido em dois módulos independentes:

- **`backend/`** — API REST em **Java 17 + Spring Boot 3**, com autenticação via
  **JWT** e persistência em **SQLite**.
- **`frontend/`** — SPA em **React 18 + Vite**, que consome a API para listar e
  criar pedidos.

---

## Índice

1. [Visão geral e decisões de arquitetura](#visão-geral-e-decisões-de-arquitetura)
2. [Stack utilizada](#stack-utilizada)
3. [Estrutura de pastas](#estrutura-de-pastas)
4. [Como rodar o back-end](#como-rodar-o-back-end)
5. [Como rodar o front-end](#como-rodar-o-front-end)
6. [Autenticação](#autenticação)
7. [Documentação da API](#documentação-da-api)
8. [Fluxo de status do pedido](#fluxo-de-status-do-pedido)
9. [Testes](#testes)
10. [Decisões e possíveis evoluções](#decisões-e-possíveis-evoluções)

---

## Visão geral e decisões de arquitetura

O back-end segue uma arquitetura em camadas inspirada nos princípios **SOLID**:

```
controller  →  service (interface)  →  service.impl  →  repository  →  banco
                     ↑                        ↓
                  mapper  ←──────────  entity ↔ DTO
```

- **Single Responsibility** — cada classe tem um único motivo para mudar:
  `JwtService` só lida com tokens, `StatusTransitionValidator` só valida
  transições de status, `PedidoMapper` só converte entidade ↔ DTO, os
  `*Controller` só traduzem HTTP ↔ chamadas de serviço.
- **Open/Closed** — a regra de transição de status (`StatusTransitionValidator`)
  é centralizada em um mapa de transições permitidas, então novas regras podem
  ser adicionadas sem alterar o `PedidoService`.
- **Liskov Substitution** — `PedidoService`, `AuthService` e `PedidoMapper` são
  interfaces; suas implementações (`*Impl`) podem ser substituídas livremente
  (inclusive por mocks em testes) sem quebrar quem as consome.
- **Interface Segregation** — os repositórios expõem apenas os métodos que o
  domínio realmente precisa (`findByEmail`, `findAllByOrderByCriadoEmDesc`),
  em vez de contratos genéricos demais.
- **Dependency Inversion** — controllers dependem de interfaces de serviço
  (`PedidoService`, `AuthService`), e os serviços dependem de interfaces de
  repositório do Spring Data — nunca de implementações concretas. Isso é o que
  permite testar `PedidoServiceImpl` e `AuthServiceImpl` com Mockito sem subir
  um banco de dados real.

No front-end, a mesma ideia de separação de responsabilidades é aplicada:
`api/` (comunicação HTTP), `context/` (estado de autenticação),
`components/` (UI reutilizável) e `pages/` (telas), evitando lógica de negócio
espalhada dentro dos componentes visuais.

## Stack utilizada

| Camada     | Tecnologias |
|------------|-------------|
| Back-end   | Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, Hibernate (community dialects), SQLite (`sqlite-jdbc`), JJWT, springdoc-openapi (Swagger), Lombok |
| Front-end  | React 18, React Router 6, Axios, Vite |
| Testes     | JUnit 5, Mockito, AssertJ |
| Banco      | SQLite (arquivo local, zero configuração) |

## Estrutura de pastas

```
mini_rastreador_de_projeto/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/minirastreador/pedidos/
│       │   ├── config/         # SecurityConfig, OpenApiConfig
│       │   ├── controller/     # AuthController, PedidoController
│       │   ├── dto/            # Records de request/response
│       │   ├── entity/         # Usuario, Pedido, ItemPedido, StatusPedido
│       │   ├── exception/      # Exceções customizadas + handler global
│       │   ├── mapper/         # PedidoMapper (entidade ↔ DTO)
│       │   ├── repository/     # Interfaces Spring Data JPA
│       │   ├── security/       # JWT (filtro, serviço, UserDetails)
│       │   └── service/        # Interfaces + impl das regras de negócio
│       ├── main/resources/application.yml
│       └── test/java/...       # Testes unitários (service layer)
└── frontend/
    └── src/
        ├── api/         # httpClient (axios) + serviços de autenticação/pedidos
        ├── components/  # Navbar, OrderForm, OrderList, OrderCard, StatusBadge...
        ├── context/     # AuthContext (estado global de autenticação)
        ├── pages/       # LoginPage, RegisterPage, OrdersPage
        └── constants/   # Espelho do enum de status do back-end
```

## Como rodar o back-end

**Pré-requisitos:** JDK 17+ e Maven 3.9+ (ou use o wrapper, se preferir gerá-lo
com `mvn -N io.takari:maven:wrapper`).

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. O banco SQLite é criado automaticamente
em `backend/data/pedidos.db` na primeira execução (a pasta `data/` é ignorada
pelo Git).

Para gerar o `.jar` executável:

```bash
mvn clean package
java -jar target/pedidos-api.jar
```

### Variáveis de ambiente (opcionais)

| Variável             | Descrição                                   | Padrão                          |
|----------------------|----------------------------------------------|----------------------------------|
| `PEDIDOS_DB_PATH`    | Caminho do arquivo SQLite                    | `./data/pedidos.db`             |
| `JWT_SECRET`         | Chave (Base64) usada para assinar os tokens  | chave de desenvolvimento embutida |
| `JWT_EXPIRATION_MS`  | Tempo de expiração do token, em milissegundos| `86400000` (24h)                 |

> ⚠️ Em produção, `JWT_SECRET` **deve** ser sobrescrita por uma variável de
> ambiente própria — nunca reutilize a chave de desenvolvimento do repositório.

## Como rodar o front-end

**Pré-requisitos:** Node.js 18+.

```bash
cd frontend
npm install
cp .env.example .env   # ajuste VITE_API_URL se o back-end não estiver em localhost:8080
npm run dev
```

A aplicação sobe em `http://localhost:5173` e já vem configurada com CORS
liberado no back-end para essa origem.

## Autenticação

O fluxo de autenticação é **stateless**, baseado em **JWT**:

1. `POST /api/auth/registrar` — cria o usuário (nome, e-mail, senha) e já
   devolve um token JWT (login automático após o cadastro).
2. `POST /api/auth/login` — valida e-mail/senha e devolve um novo token JWT.
3. O front-end guarda o token no `localStorage` e o envia em toda requisição
   subsequente no header `Authorization: Bearer <token>` (via interceptor do
   Axios, veja `frontend/src/api/httpClient.js`).
4. No back-end, o `JwtAuthenticationFilter` intercepta cada requisição, valida
   o token e popula o contexto de segurança do Spring; rotas em `/api/pedidos/**`
   exigem token válido (ver `SecurityConfig`).
5. Senhas nunca são armazenadas em texto puro — usamos `BCryptPasswordEncoder`.

## Documentação da API

Com o back-end rodando, a documentação interativa (Swagger UI) fica disponível em:

```
http://localhost:8080/swagger-ui.html
```

### Endpoints principais

| Método | Rota                        | Autenticação | Descrição                                  |
|--------|-----------------------------|:------------:|---------------------------------------------|
| POST   | `/api/auth/registrar`       | Não          | Cadastra um novo usuário                    |
| POST   | `/api/auth/login`           | Não          | Autentica e retorna um token JWT            |
| POST   | `/api/pedidos`               | Sim          | Cria um novo pedido                         |
| GET    | `/api/pedidos`               | Sim          | Lista todos os pedidos                      |
| GET    | `/api/pedidos/{id}`          | Sim          | Busca um pedido pelo ID                     |
| PUT    | `/api/pedidos/{id}/status`   | Sim          | Atualiza o status de um pedido              |

#### Exemplo — cadastro

```http
POST /api/auth/registrar
Content-Type: application/json

{
  "nome": "Maria Silva",
  "email": "maria@exemplo.com",
  "senha": "senha123"
}
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "id": 1,
  "nome": "Maria Silva",
  "email": "maria@exemplo.com"
}
```

#### Exemplo — criar pedido

```http
POST /api/pedidos
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "cliente": "João Souza",
  "enderecoEntrega": "Rua das Flores, 123 - Centro",
  "itens": [
    { "nomeProduto": "Pizza calabresa", "quantidade": 1 },
    { "nomeProduto": "Refrigerante 2L", "quantidade": 1 }
  ]
}
```

```json
{
  "id": 1,
  "cliente": "João Souza",
  "enderecoEntrega": "Rua das Flores, 123 - Centro",
  "status": "RECEBIDO",
  "itens": [
    { "id": 1, "nomeProduto": "Pizza calabresa", "quantidade": 1 },
    { "id": 2, "nomeProduto": "Refrigerante 2L", "quantidade": 1 }
  ],
  "criadoEm": "2026-08-01T10:00:00",
  "atualizadoEm": "2026-08-01T10:00:00"
}
```

#### Exemplo — atualizar status

```http
PUT /api/pedidos/1/status
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{ "status": "EM_PREPARO" }
```

## Fluxo de status do pedido

```
RECEBIDO ──► EM_PREPARO ──► SAIU_PARA_ENTREGA ──► ENTREGUE
    │              │                │
    └──────────────┴────────────────┴──────────► CANCELADO
```

- `ENTREGUE` e `CANCELADO` são estados finais (não permitem nova transição).
- Tentar pular etapas (ex: `RECEBIDO` → `ENTREGUE`) ou voltar um status
  (ex: `ENTREGUE` → `RECEBIDO`) resulta em `422 Unprocessable Entity`.
- A regra fica centralizada em `StatusTransitionValidator`, no back-end, e é
  espelhada no front-end (`src/constants/status.js`) apenas para já desabilitar
  na UI as opções que o back-end recusaria.

## Testes

```bash
cd backend
mvn test
```

Cobrem:

- `StatusTransitionValidatorTest` — todas as transições válidas/inválidas do
  fluxo de status.
- `PedidoServiceImplTest` — criação, atualização de status, listagem e busca
  por ID (incluindo casos de erro), usando Mockito para isolar o repositório.
- `AuthServiceImplTest` — cadastro (incluindo e-mail duplicado) e login
  (incluindo credenciais inválidas).
- `MiniRastreadorApplicationTests` — smoke test garantindo que todo o contexto
  Spring (segurança, JPA, controllers) sobe corretamente.

## Decisões e possíveis evoluções

- **SQLite** foi escolhido por ser zero-configuração (arquivo único, sem
  necessidade de subir um servidor de banco separado), adequado ao escopo do
  desafio. Em um cenário real, migraria para PostgreSQL/MySQL.
- **`ddl-auto: update`** mantém a configuração simples para o desafio; em
  produção o ideal seria usar uma ferramenta de migração versionada (Flyway ou
  Liquibase).
- **JWT** foi escolhido em vez de sessão porque é stateless (facilita escalar
  a API horizontalmente) e é o padrão mais comum para APIs REST consumidas por
  SPAs.
- Possíveis evoluções: paginação na listagem de pedidos, filtro por status,
  papéis de usuário (ex: cliente vs. entregador), refresh token, e
  deploy containerizado (Docker) do back-end + front-end.

---

## Versionamento

Este repositório utiliza Git desde o início do desenvolvimento, com commits
organizados por etapa lógica (configuração inicial, entidades, segurança,
regras de negócio, front-end, documentação), permitindo acompanhar a evolução
do projeto pelo histórico (`git log`).
