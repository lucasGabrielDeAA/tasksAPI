# Kotlin Tasks API

API REST desenvolvida em **Kotlin + Spring Boot** com persistência em **SQLite + JetBrains Exposed** e autenticação **JWT** com revogação em banco de dados.

Projeto criado com foco em aprendizado prático de **Kotlin no backend** (além do desenvolvimento Android), explorando recursos idiomáticos da linguagem (`data class`, null-safety, scope functions, DSL SQL e middlewares HTTP).

---

## Stack & Dependências

| Categoria | Tecnologia / Biblioteca | Finalidade |
| --- | --- | --- |
| **Linguagem** | Kotlin (JDK 17/21) | Desenvolvimento backend tipado e conciso |
| **Framework Web** | `spring-boot-starter-web` | Rotas REST, servidor Tomcat embutido e JSON via Jackson |
| **Serialização Kotlin** | `jackson-module-kotlin` | Suporte nativo do Jackson a `data class`, `val` e valores padrão |
| **Validação** | `spring-boot-starter-validation` | Bean Validation (`@Email`, `@NotBlank`, `@Pattern`) |
| **ORM / SQL DSL** | `exposed-core` + `exposed-jdbc` (`0.58.0`) | Definição de tabelas e queries tipadas em Kotlin (JetBrains) |
| **Banco de Dados** | `sqlite-jdbc` (`3.47.2.0`) | Persistência relacional leve em arquivo local (`WAL` + `FK`) |
| **Autenticação** | `jjwt-api` / `jjwt-impl` / `jjwt-jackson` (`0.12.6`) | Geração e validação de tokens JWT (`HMAC-SHA256`) |
| **Criptografia** | `spring-security-crypto` | Hash seguro de senhas com `BCryptPasswordEncoder` |
| **Build** | Gradle (Kotlin DSL) | Gerenciamento de dependências e execução |

---

## Arquitetura

### Fluxo da Requisição

```mermaid
flowchart LR
    Client["Cliente / Postman"] --> Log["RequestLogFilter"]
    Log --> Jwt["JwtAuthFilter"]
    Jwt -->|"Público (/sign_up, /login)"| AuthCtrl["AuthController"]
    Jwt -->|"JWT válido + ativo no DB"| TaskCtrl["TaskController"]
    Jwt -->|"Ausente / Inválido / Revogado"| E401["401 Unauthorized"]
    AuthCtrl --> AuthRepo["AuthRepository (Exposed)"]
    TaskCtrl --> TaskRepo["TaskRepository (Exposed)"]
    AuthRepo --> DB[("SQLite (data/tasks.db)")]
    TaskRepo --> DB
    AuthCtrl -.->|"Exceções"| Err["GlobalExceptionHandler"]
    TaskCtrl -.->|"Exceções"| Err
```

### Estrutura de Pastas

```text
src/main/kotlin/<pacote-base>/
├── TasksApiApplication.kt          # Entrypoint Spring Boot
├── config/
│   └── DatabaseConfig.kt           # Conexão SQLite (WAL, FK, SERIALIZABLE) + SchemaUtils
├── db/
│   └── Tables.kt                   # Tabelas Exposed: users, auth_tokens e tasks
├── auth/
│   ├── AuthModels.kt               # DTOs, validação de e-mail/senha forte e exceções
│   ├── JwtService.kt               # Assinatura e parse de JWT (HS256 + jti único)
│   ├── AuthRepository.kt           # Persistência de usuários e tokens no SQLite
│   └── AuthController.kt           # Rotas /sign_up, /login e /logout
├── model/
│   └── Task.kt                     # Entidade Task e DTO CreateTaskReq
├── repository/
│   └── TaskRepository.kt           # CRUD de tarefas isolado por user_id
├── controller/
│   └── TaskController.kt           # Rotas REST protegidas de /api/tasks
└── middleware/
    ├── RequestLogFilter.kt         # Middleware de log (método, URI, status, latência)
    ├── JwtAuthFilter.kt            # Middleware de autenticação e checagem no banco
    └── GlobalExceptionHandler.kt   # Respostas JSON padronizadas (400, 401, 404, 409)
```

### Modelagem de Dados (SQLite)

- **`users`**: `id` (PK), `email` (UNIQUE), `password_hash` (BCrypt), `created_at`.
- **`auth_tokens`**: `id` (PK), `user_id` (FK → `users.id`, `ON DELETE CASCADE`), `token` (UNIQUE), `expires_at`, `revoked`.
- **`tasks`**: `id` (PK), `user_id` (FK → `users.id`, `ON DELETE CASCADE`), `title`, `done`.

---

## Segurança & Autenticação

- **Validação de cadastro**: exige e-mail válido e senha forte (`8` a `72` caracteres contendo maiúscula, minúscula, número e símbolo).
- **Armazenamento de senhas**: hash via **BCrypt** (nunca em texto puro).
- **JWT persistido e revogável**: todo token gerado recebe um `jti` único (`UUID`), é salvo em `auth_tokens` e validado tanto criptograficamente quanto contra o banco a cada requisição — permitindo invalidação imediata no `/api/auth/logout`.
- **Isolamento por usuário**: o filtro injeta `authUserId` na requisição e todas as operações em `/api/tasks` filtram pelo dono autenticado.

---

## Endpoints da API

Base URL local: `http://localhost:8080`

### Autenticação

| Método | Rota | Auth | Descrição | Status |
| --- | --- | --- | --- | --- |
| `POST` | `/api/auth/sign_up` | Pública | Cadastra usuário, gera e salva JWT | `201 Created` |
| `POST` | `/api/auth/login` | Pública | Autentica credenciais e gera novo JWT | `200 OK` |
| `POST` | `/api/auth/logout` | Bearer JWT | Revoga o token atual no SQLite | `204 No Content` |

### Tasks

| Método | Rota | Auth | Descrição | Status |
| --- | --- | --- | --- | --- |
| `POST` | `/api/tasks` | Bearer JWT | Cria uma tarefa para o usuário logado | `201 Created` |
| `GET` | `/api/tasks` | Bearer JWT | Lista todas as tarefas do usuário logado | `200 OK` |
| `GET` | `/api/tasks/{id}` | Bearer JWT | Busca uma tarefa específica por ID | `200 OK` |
| `PATCH` | `/api/tasks/{id}/toggle` | Bearer JWT | Alterna o status `done` da tarefa | `200 OK` |
| `DELETE` | `/api/tasks/{id}` | Bearer JWT | Remove uma tarefa do usuário logado | `204 No Content` |

---

## Configuração do Projeto & Como Executar

### Pré-requisitos

- **JDK 17 ou 21** instalado (ou JetBrains Runtime via Android Studio / IntelliJ IDEA).
- **Gradle 8.x+** instalado localmente (`brew install gradle` no macOS ou via [SDKMAN](https://sdkman.io/)), pois os arquivos do Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/`) não são versionados neste repositório.

### 1. Configurar variáveis (`src/main/resources/application.properties`)

```properties
app.db.path=data/tasks.db
app.jwt.secret=${JWT_SECRET:sua-chave-secreta-com-pelo-menos-32-caracteres}
app.jwt.expiration-ms=3600000
```

> Em produção, defina a chave via variável de ambiente (`export JWT_SECRET="$(openssl rand -base64 32)"`) e nunca versione segredos reais ou a pasta `data/` no Git.

### 2. Configurar na IDE (Android Studio / IntelliJ IDEA)

1. Abra o projeto via `File → Open` selecionando a pasta raiz do repositório.
2. Configure o JDK do Gradle: `Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK` → selecione **JDK 17 ou 21** (ou `Download JDK... → Eclipse Temurin 21`).
3. Em **Use Gradle from**, selecione a instalação local do Gradle (ou gere o wrapper local no passo abaixo).
4. Execute **Sync Project with Gradle Files** para baixar as dependências.

### 3. Executar a aplicação

- **Direto com Gradle local**:
  ```bash
  gradle bootRun
  ```
- **Opcional — gerar o Gradle Wrapper localmente** (não versionado):
  ```bash
  gradle wrapper
  ./gradlew bootRun
  ```
- **Pela IDE**: abra `TasksApiApplication.kt` e clique em `▶` ao lado de `fun main(...)`.

A API iniciará em `http://localhost:8080` e criará automaticamente `data/tasks.db` com todas as tabelas (`users`, `auth_tokens` e `tasks`).

---

## Testando no Postman

1. Importe o arquivo `tasks-api.postman_collection.json` no **Postman** (`Import`).
2. Execute **`1. Sign Up`** (ou **`2. Login`**) — o script da collection salva automaticamente o JWT na variável `{{jwtToken}}`.
3. Execute as rotas de **`Tasks`** (`3` a `7`) com Bearer Token herdado automaticamente e finalize com **`8. Logout`** para revogar o token no banco.

---

## Conceitos de Kotlin Explorados

- `data class` com valores padrão e imutabilidade (`.copy()`).
- Null-safety idiomática (`?.`, `?:`, `takeIf`, `requireNotNull`, `runCatching`).
- Injeção de dependência via construtor primário (sem `@Autowired`).
- Anotações com use-site target (`@field:Email`, `@field:Pattern`, `@field:NotBlank`).
- DSL SQL tipada do **JetBrains Exposed** com extensão `ResultRow.toTask()`.
- Middlewares HTTP com `OncePerRequestFilter` e tratamento global com `@RestControllerAdvice`.

---

## Próximos Passos (Evolução)

- [ ] Salvar o hash **SHA-256** do JWT em `auth_tokens` em vez do token bruto.
- [ ] Adicionar testes automatizados de integração com `MockMvc`.
- [ ] Configurar CORS global para integração com frontend web/mobile.
- [ ] Adicionar paginação, filtros por status (`?done=true`) e migrations (Flyway).
- [ ] Containerizar com `Dockerfile` e migrar persistência para PostgreSQL.
