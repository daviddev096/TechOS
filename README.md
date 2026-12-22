# TechOS

API REST para gerenciamento de **ordens de serviço de assistência técnica de informática**: cadastro de clientes, abertura de ordens e controle do ciclo de vida de cada atendimento, com regras de negócio e integração com serviço externo.

> Projeto de portfólio desenvolvido com Java e Spring Boot, com foco em boas práticas de back-end: arquitetura em camadas, banco versionado com migrations, validação, tratamento de erros padronizado, testes automatizados e CI.

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)

<!-- Depois que o CI estiver pronto, troque SEU_USUARIO e adicione o badge:
![CI](https://github.com/SEU_USUARIO/techos/actions/workflows/ci.yml/badge.svg)
-->

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Modelo de dados](#modelo-de-dados)
- [Regras de negócio](#regras-de-negócio)
- [Como executar](#como-executar)
- [Endpoints](#endpoints)
- [Testes](#testes)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Roadmap](#roadmap)
- [Autor](#autor)

## Funcionalidades

- Cadastro de **clientes**, com endereço preenchido automaticamente a partir do CEP (integração com a API [ViaCEP](https://viacep.com.br)).
- Abertura de **ordens de serviço** vinculadas a um cliente, com equipamento, descrição do problema e prioridade.
- Controle do **status** da ordem com regras de transição.
- **Listagem paginada** com filtro por status.
- Validação de dados de entrada e respostas de erro padronizadas.
- Documentação interativa da API com Swagger UI.
- Tela web simples (HTML, CSS e JavaScript) para listar, criar e atualizar ordens *(em breve)*.

## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2.0 (Web, Data JPA, Validation) |
| Banco de dados | PostgreSQL 16 |
| Migrations | Flyway |
| Documentação | springdoc-openapi (Swagger UI) |
| Integração externa | ViaCEP (via `RestClient`) |
| Testes | JUnit 5 e MockMvc |
| Infraestrutura | Docker e Docker Compose |
| CI | GitHub Actions |
| Build | Maven (Maven Wrapper incluso) |

## Arquitetura

O projeto segue uma arquitetura em camadas, em que cada camada tem uma responsabilidade única:

```
Requisição HTTP
      │
      ▼
 controller   → recebe a requisição, valida a entrada e devolve a resposta
      │
      ▼
  service     → regras de negócio e orquestração
      │
      ▼
 repository   → acesso ao banco de dados (Spring Data JPA)
      │
      ▼
 PostgreSQL
```

- **dto**: objetos de entrada e saída da API, para não expor as entidades diretamente.
- **model**: entidades JPA e enums do domínio.
- **exception**: exceções de negócio e um handler global que converte erros em respostas HTTP padronizadas (`ProblemDetail`).

## Modelo de dados

```
┌──────────────┐        ┌─────────────────────┐
│   clientes   │ 1    N │   ordens_servico    │
├──────────────┤────────├─────────────────────┤
│ id (PK)      │        │ id (PK)             │
│ nome         │        │ cliente_id (FK)     │
│ telefone     │        │ equipamento         │
│ cep          │        │ descricao           │
│ logradouro   │        │ status              │
│ bairro       │        │ prioridade          │
│ cidade       │        │ data_abertura       │
│ uf           │        │ data_conclusao      │
└──────────────┘        └─────────────────────┘
```

O esquema é criado e versionado pelo Flyway, em `src/main/resources/db/migration`.

## Regras de negócio

O status de uma ordem só pode seguir as transições abaixo. Qualquer outra transição é rejeitada com `422 Unprocessable Entity`.

```
ABERTA ──► EM_ANDAMENTO ──► CONCLUIDA
   │              │
   └──────────────┴──────► CANCELADA
```

- Uma ordem **concluída** ou **cancelada** não pode mudar de status.
- Ao concluir uma ordem, a data de conclusão é registrada automaticamente.
- Se o ViaCEP estiver indisponível, o cliente é salvo normalmente, apenas sem o endereço.

## Como executar

### Pré-requisitos

- JDK 25 (ou o configurado no `pom.xml`)
- Docker e Docker Compose
- Git

### Passo a passo

1. Clone o repositório:

```bash
git clone https://github.com/daviddev096/TechOS.git
cd TechOS
```

2. Suba o banco de dados com Docker:

```bash
docker compose up -d
```

O PostgreSQL fica disponível em `localhost:5433` (banco `techos`, usuário `techos`, senha `techos`).

3. Execute a aplicação:

```bash
# Linux/macOS
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

4. Acesse:

| Recurso | URL |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Tela web (em breve) | http://localhost:8080 |

As tabelas são criadas automaticamente pelo Flyway na primeira execução.

### Parar o banco

```bash
docker compose down        # mantém os dados
docker compose down -v     # remove também o volume com os dados
```

## Endpoints

### Clientes

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente (endereço preenchido pelo CEP) |
| `GET` | `/clientes/{id}` | Busca um cliente por id |

### Ordens de serviço

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/ordens` | Abre uma ordem de serviço |
| `GET` | `/ordens` | Lista ordens (paginado, filtro opcional `?status=`) |
| `GET` | `/ordens/{id}` | Busca uma ordem por id |
| `PATCH` | `/ordens/{id}/status` | Altera o status da ordem |

### Exemplos

> Os exemplos usam a sintaxe de Linux, macOS e Git Bash. No Windows, o jeito mais simples de testar é pelo Swagger UI.

Cadastrar cliente:

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"David","telefone":"98999999999","cep":"65010000"}'
```

Abrir ordem de serviço:

```bash
curl -X POST http://localhost:8080/ordens \
  -H "Content-Type: application/json" \
  -d '{"clienteId":1,"equipamento":"Notebook Dell","descricao":"Não liga","prioridade":"ALTA"}'
```

Alterar status:

```bash
curl -X PATCH http://localhost:8080/ordens/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"EM_ANDAMENTO"}'
```

Listar ordens abertas, 10 por página:

```bash
curl "http://localhost:8080/ordens?status=ABERTA&page=0&size=10"
```

### Formato de erro

Os erros seguem o padrão `ProblemDetail`:

```json
{
  "type": "about:blank",
  "title": "Unprocessable Entity",
  "status": 422,
  "detail": "Transição inválida: CONCLUIDA -> ABERTA"
}
```

| Status | Quando |
|---|---|
| `400` | Dados de entrada inválidos |
| `404` | Recurso não encontrado |
| `422` | Regra de negócio violada |

## Testes

```bash
# Linux/macOS
./mvnw test

# Windows
.\mvnw.cmd test
```

> **Em breve.** Testes com JUnit e MockMvc cobrindo os endpoints principais e a regra de transição de status, executados automaticamente pelo GitHub Actions a cada push.

## Estrutura do projeto

> As pastas `static/`, `docs/`, `.github/` e os testes entram nas próximas etapas do roadmap.

```
techos/
├── docker-compose.yml
├── pom.xml
├── README.md
├── .github/workflows/ci.yml
├── docs/
│   └── requisitos.md
└── src/
    ├── main/
    │   ├── java/com/david/techos/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── exception/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   └── service/
    │   └── resources/
    │       ├── application.properties
    │       ├── db/migration/
    │       └── static/
    └── test/java/com/david/techos/
```

## Roadmap

- [x] Banco PostgreSQL com Docker Compose
- [x] Estrutura inicial do projeto Spring Boot
- [x] Migrations com Flyway
- [x] Entidades, repositórios e DTOs
- [x] Cadastro de clientes com integração ViaCEP
- [x] Ordens de serviço com regras de transição de status
- [x] Tratamento global de erros
- [x] Documentação com Swagger
- [ ] Tela web (HTML, CSS e JavaScript)
- [ ] Testes automatizados com MockMvc
- [ ] Pipeline de CI com GitHub Actions
- [ ] Documento de requisitos com user stories
- [ ] Quadro Kanban do projeto

## Autor

**David Alves**

- GitHub: [@daviddev096](https://github.com/daviddev096)
