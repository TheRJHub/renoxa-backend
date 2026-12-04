# Renoxa Chat: Backend

**A real-time chat server built on Spring Boot, WebSocket (STOMP) and JWT: group rooms, private chats, typing indicators and saved message history.**

Frontend: [renoxa-frontend](https://github.com/TheRJHub/renoxa-frontend)

## Features

- **Register / login / logout** with BCrypt-hashed passwords and stateless **JWT** auth
- **Group rooms and 1-to-1 private chats**: create rooms, list the rooms you belong to, start a private chat with a user
- **Real-time messaging** over WebSocket + STOMP (`/app/chat.send` → `/topic/room/{roomId}`)
- **Join / leave notifications** and **typing indicators** per room
- **Message history**: every message is saved in MySQL and loaded when you open a room
- **User search** and an **online users** list
- **Profile update** (`PUT /api/auth/me`)
- A seeded **"Renoxa Global"** welcome room on first start

## Tech stack

Java 17 · Spring Boot 3.2 · Spring WebSocket (STOMP + SockJS) · Spring Security · JWT (jjwt) · Spring Data JPA · MySQL 8 · Redis · Lombok · Maven · Docker

## Run with Docker

The image is built from the multi-stage `Dockerfile` (Maven build → JRE runtime). The steps below run MySQL, Redis and the backend on one Docker network. Spring Boot reads the `SPRING_*` environment variables in place of the values in `application.properties`.

```bash
docker network create renoxa

docker run -d --name renoxa-mysql --network renoxa \
  -e MYSQL_ROOT_PASSWORD=renoxa -e MYSQL_DATABASE=renoxa_chat mysql:8

docker run -d --name renoxa-redis --network renoxa redis:7

docker build -t renoxa-backend .

docker run -d --name renoxa-backend --network renoxa -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://renoxa-mysql:3306/renoxa_chat?useSSL=false&allowPublicKeyRetrieval=true" \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=renoxa \
  -e SPRING_DATA_REDIS_HOST=renoxa-redis \
  -e JWT_SECRET=replace-with-a-long-random-secret-at-least-32-chars \
  renoxa-backend
```

The container must be named `renoxa-backend`, because the frontend's nginx config proxies `/api` and `/ws-renoxa` to that hostname.

## Local setup (without Docker)

**Prerequisites:** JDK 17+, Maven, MySQL 8, Redis.

```sql
CREATE DATABASE renoxa_chat;
```

Set your MySQL username/password and a JWT secret in `src/main/resources/application.properties` (or with the env vars above), then:

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

## API

**REST** (all `/api/chat/**` routes need `Authorization: Bearer <token>`)

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` | Create an account |
| `POST` | `/api/auth/login` | Log in, returns a JWT |
| `POST` | `/api/auth/logout` | Log out |
| `GET` / `PUT` | `/api/auth/me` | Read / update your profile |
| `GET` / `POST` | `/api/chat/rooms` | List your rooms / create a room |
| `POST` | `/api/chat/private/{userId}` | Start a private chat |
| `GET` | `/api/chat/rooms/{roomId}/messages` | Message history |
| `GET` | `/api/chat/users/search` | Search users |
| `GET` | `/api/chat/users/online` | Online users |

**WebSocket**: connect to `/ws-renoxa` (SockJS + STOMP), send to `/app/chat.send`, `/app/chat.join`, `/app/chat.leave`, `/app/chat.typing`, and subscribe to `/topic/room/{roomId}` and `/topic/room/{roomId}/typing`.

## Roadmap

- [ ] `docker-compose.yml` that starts MySQL, Redis, backend and frontend with one command
- [ ] Move DB credentials and the JWT secret fully to environment variables
- [ ] Read receipts and unread counts
- [ ] File / image messages (multipart is already configured)
- [ ] Redis pub/sub broker so several backend instances can share rooms
- [ ] Integration tests for auth and messaging
- [ ] Merge with the frontend into a single `renoxa-chat` repo
