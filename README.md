# 🎯 ConvoIntel - AI-Powered Customer Conversation Analytics

A real-time conversation analytics platform that uses AI to analyze customer sentiment, classify intents, and provide actionable insights through an interactive dashboard.

## ✨ Features

- **Real-time Chat** with WebSocket (STOMP over SockJS)
- **AI Sentiment Analysis** on every message via OpenRouter
- **Intent Classification** (Inquiry, Complaint, Feedback, Support, etc.)
- **Conversation Summarization** when closing chats
- **Analytics Dashboard** with charts and metrics
- **JWT Authentication** (register/login)
- **In-memory Caching** for AI results
- **H2 Embedded Database** — zero setup required

## 🏗️ Tech Stack

| Layer       | Technology                                  |
|-------------|---------------------------------------------|
| Backend     | Java 21, Spring Boot 3.4, Spring WebSocket  |
| AI          | OpenRouter API (via LangChain4j)            |
| Database    | H2 (embedded, file-based)                   |
| Auth        | Spring Security + JWT                       |
| Caching     | Spring Cache (ConcurrentMap)                |
| Frontend    | React 18, TypeScript, Vite, TailwindCSS     |
| Charts      | Recharts                                     |
| WebSocket   | SockJS + STOMP.js                            |

## 🚀 Quick Start

### Prerequisites
- **Java 21** (JDK)
- **Node.js 18+**
- **OpenRouter API Key** → Get one at [openrouter.ai](https://openrouter.ai/)

### 1. Backend Setup

```bash
cd backend

# Set your OpenRouter API key
export OPENROUTER_API_KEY=sk-or-v1-your-key-here

# Run with Maven wrapper
./mvnw spring-boot:run

# Or on Windows:
# set OPENROUTER_API_KEY=sk-or-v1-your-key-here
# mvnw.cmd spring-boot:run
```

Backend runs on **http://localhost:8080**
H2 Console at **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:file:./data/convointel`)

### 2. Frontend Setup

```bash
cd frontend

npm install
npm run dev
```

Frontend runs on **http://localhost:5173**

### 3. Use the App

1. Open http://localhost:5173
2. Register a new account
3. Create a conversation
4. Send messages — watch sentiment & intent badges appear
5. Switch to Dashboard to see analytics

## ⚙️ Configuration

### OpenRouter Models

Edit `backend/src/main/resources/application.properties`:

```properties
# Default (fast + cheap)
openrouter.model=google/gemini-2.0-flash-001

# Free alternatives
openrouter.model=meta-llama/llama-3.1-8b-instruct:free
openrouter.model=mistralai/mistral-7b-instruct:free

# Higher quality
openrouter.model=anthropic/claude-3.5-sonnet
openrouter.model=openai/gpt-4o-mini
```

### Environment Variables

| Variable            | Description            | Default                |
|---------------------|------------------------|------------------------|
| `OPENROUTER_API_KEY`| OpenRouter API key     | (required)             |
| `JWT_SECRET`        | JWT signing secret     | (has default for dev)  |

## 📁 Project Structure

```
convointel/
├── backend/
│   └── src/main/java/com/convointel/
│       ├── config/          # Security, WebSocket, Cache, OpenRouter
│       ├── controller/      # REST + WebSocket controllers
│       ├── service/         # Business logic + AI analysis
│       ├── model/           # JPA entities
│       ├── repository/      # Data access
│       ├── dto/             # Request/Response DTOs
│       └── security/        # JWT utilities
│
├── frontend/src/
│   ├── components/
│   │   ├── Auth/            # Login, Register
│   │   ├── Chat/            # ChatWindow, MessageList, MessageInput
│   │   └── Dashboard/       # Dashboard, Charts, MetricsCard
│   ├── services/            # API, WebSocket, Auth helpers
│   └── hooks/               # useWebSocket
```

## 📊 API Endpoints

### Auth
- `POST /api/auth/register` — Register user
- `POST /api/auth/login` — Login, get JWT

### Conversations
- `POST /api/conversations` — Create conversation
- `GET  /api/conversations` — List user conversations
- `GET  /api/conversations/{id}` — Get conversation with messages
- `POST /api/conversations/{id}/messages` — Send message
- `POST /api/conversations/{id}/close` — Close & summarize

### Analytics
- `GET /api/analytics/dashboard` — Full dashboard data

### WebSocket
- Connect: `ws://localhost:8080/ws`
- Subscribe: `/topic/conversation/{id}`
- Send: `/app/chat/{id}`

## 🎯 Demo Talking Points

For interviews and portfolio presentations:

1. **Full-stack Java + React** with modern Spring Boot 3.4
2. **AI Integration** via OpenRouter (LangChain4j) for real-time NLP
3. **WebSocket** for live message streaming and sentiment updates
4. **Clean architecture** — Controllers → Services → Repositories
5. **JWT authentication** with Spring Security
6. **Analytics dashboard** with Recharts visualizations
7. **Zero-setup database** with H2 (easily swappable to PostgreSQL)
8. **Production-ready patterns** — caching, async processing, error handling

## 📄 License

MIT
