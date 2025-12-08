# Sistema de Especificações de Construção - JotaNunes

Sistema completo para gerenciamento de especificações de construção, composto por uma API backend em Spring Boot e um frontend em React.

---

## Arquitetura

O sistema é dividido em duas partes principais:

| Componente | Tecnologia | Porta Padrão |
|------------|------------|--------------|
| **Frontend** | React + Vite | 5173 |
| **Backend (API)** | Spring Boot | 13000 |

### Backend (API Monolito)

API central responsável por:
- **Autenticação** de usuários (JWT Bearer Token)
- **Catálogo** - gerenciamento e navegação
- **Editor** - criação e edição de documentos de especificação
- **Revisão** - fluxo de aprovação de documentos

A geração de PDFs é delegada a uma API externa chamada **Kurush**.

### Frontend

Interface de usuário desenvolvida em React, responsável por:
- Páginas de navegação (`src/pages/`)
- Componentes reutilizáveis (`src/components/`)
- Comunicação com a API (`src/services/`)
- Hooks customizados (`src/hooks/`)

---

## Pré-requisitos

### Backend
- Java 21+
- Maven 3.8+
- PostgreSQL
- MongoDB
- Docker (opcional)

### Frontend
- Node.js 20.x ou superior
- npm 10.x ou superior

---

## Instalação e Execução

### 1. Backend

#### Opção A: Com Docker (Recomendado)

Suba os serviços auxiliares (Postgres, Mongo):

```bash
cd api-monolito
docker-compose up -d
```

Execute a aplicação:

```bash
./mvnw spring-boot:run
```

#### Opção B: Container Docker Completo

```bash
docker run -d \
  --name monolito_api \
  -p 13000:13000 \
  -e POSTGRES_URL="jdbc:postgresql://monolito_db:5432/monolito" \
  -e POSTGRES_USER="postgres" \
  -e POSTGRES_PASSWORD="postgres" \
  -e SERVER_PORT=13000 \
  -e MONGO_URI="mongodb://admin:admin@mongo_db:27017/monolito?authSource=admin" \
  -e ALLOWED_ORIGINS="*" \
  -e SECRET="secret-0000000000000000000000000000" \
  yuri000/monolito_api:latest
```

#### Variáveis de Ambiente do Backend

| Variável | Descrição |
|----------|-----------|
| `POSTGRES_URL` | URL de conexão do PostgreSQL |
| `POSTGRES_USER` | Usuário do PostgreSQL |
| `POSTGRES_PASSWORD` | Senha do PostgreSQL |
| `MONGO_URI` | URI de conexão do MongoDB |
| `SERVER_PORT` | Porta da API (padrão: 13000) |
| `ALLOWED_ORIGINS` | Origens permitidas para CORS |
| `SECRET` | Chave secreta para JWT |

### 2. Frontend

```bash
cd Front
npm install
npm run dev
```

O frontend estará disponível em: [http://localhost:5173](http://localhost:5173)

---

## Uso da API

### Documentação Swagger

Após iniciar o backend, acesse a documentação interativa:

```
http://localhost:13000/swagger-ui/index.html
```

### Autenticação

A API utiliza **Flyway** para criar as tabelas e inserir um usuário admin padrão.

**Login:**
```
POST /api/user/auth/login
```

**Credenciais padrão:**
```json
{
  "username": "admin",
  "password": "123456"
}
```

A resposta retorna um **Bearer Token** que deve ser enviado no header de todas as requisições:

```
Authorization: Bearer <token>
```

### Principais Endpoints

| Grupo | Descrição |
|-------|-----------|
| `/api/user` | Gerenciamento de usuários |
| `/api/catalog` | Gerenciamento e navegação do catálogo |
| `/api/editor` | Criação e edição de documentos |
| `/api/revision` | Fluxo de revisão e aprovação |

---

## Scripts do Frontend

| Comando | Descrição |
|---------|-----------|
| `npm run dev` | Inicia em modo desenvolvimento |
| `npm run build` | Compila para produção (pasta `dist/`) |
| `npm run lint` | Executa ESLint para análise de código |

---

## Qualidade de Código

O projeto utiliza **ESLint** e **Prettier** para manter padrões de código consistentes.

Recomenda-se instalar as extensões no VS Code:
- ESLint
- Prettier

---

## Contribuição

1. Crie uma branch a partir da `main`:
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feature/sua-feature
   ```

2. Faça commits seguindo o padrão:
   ```bash
   git commit -m "feat: descrição da feature"
   ```

3. Envie e abra um Pull Request:
   ```bash
   git push -u origin feature/sua-feature
   ```

**Evite commits diretos na `main`.**

---

## Links Úteis

- **API Online:** https://s13.api.br/swagger-ui/index.html
- **Swagger Local:** http://localhost:13000/swagger-ui/index.html
- **Frontend Local:** http://localhost:5173
