# simple-chatting-practice-1

A simple real-time chat application where 2 users can chat with each other.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2, Java 21 |
| Database | Elasticsearch |
| Messaging | RabbitMQ (AMQP) |
| Real-time | WebSocket + STOMP |
| Utilities | Lombok, Jakarta Validation |

---

## Prerequisites

Make sure the following services are running before starting the app:

- **Elasticsearch** on `localhost:9200`
- **RabbitMQ** on `localhost:5672` (default credentials: `guest / guest`)

> If your Elasticsearch has authentication enabled, uncomment and fill in the credentials in `src/main/resources/application.yml`:
> ```yaml
> spring:
>   elasticsearch:
>     username: elastic
>     password: changeme
> ```

---

## Running the App

```bash
mvn spring-boot:run
```

App starts on `http://localhost:8080`.

---

## How It Works

```
Client A                          Server                         Client B
   |                                 |                               |
   |-- WS /app/chat.send ----------->|                               |
   |   { senderId, receiverId,       |                               |
   |     content }                   |                               |
   |                        ChatController                           |
   |                                 |                               |
   |                    1. Save message to Elasticsearch             |
   |                    2. Publish to RabbitMQ (AMQP)               |
   |                                 |                               |
   |                    @RabbitListener picks up message             |
   |                                 |                               |
   |                    3. Push via SimpMessagingTemplate            |
   |                       -> /topic/messages/{receiverId}           |
   |                                 |                               |
   |                                 |-- WS message ---------------->|
   |                                 |   (Client B receives it       |
   |                                 |    on their subscription)     |
```

1. Users register via REST API to get their user IDs.
2. Both users connect via WebSocket.
3. Each user subscribes to their own topic to receive incoming messages.
4. When a message is sent, it is saved to Elasticsearch and published to RabbitMQ.
5. RabbitMQ delivers it to the recipient's WebSocket subscription in real time.

---

## REST API

### Register a User

```
POST /api/users/register
Content-Type: application/json

{
  "username": "alice"
}
```

**Response:**
```json
{
  "id": "abc123",
  "username": "alice"
}
```

> Registration is idempotent — if the username already exists, it returns the existing user.

---

### List All Users

```
GET /api/users
```

**Response:**
```json
[
  { "id": "abc123", "username": "alice" },
  { "id": "def456", "username": "bob" }
]
```

---

### Get Chat History

```
GET /api/messages/{userId1}/{userId2}
```

Example: `GET /api/messages/abc123/def456`

**Response:**
```json
[
  {
    "messageId": "msg001",
    "senderId": "abc123",
    "receiverId": "def456",
    "content": "Hey Bob!",
    "timestamp": "2026-04-02T10:00:00.000"
  },
  {
    "messageId": "msg002",
    "senderId": "def456",
    "receiverId": "abc123",
    "content": "Hi Alice!",
    "timestamp": "2026-04-02T10:00:05.000"
  }
]
```

---

## WebSocket API

### Connect

Connect to the SockJS/STOMP endpoint:

```
ws://localhost:8080/ws
```

Using a STOMP client (e.g. `@stomp/stompjs` in JavaScript):

```javascript
const client = new Client({ brokerURL: 'ws://localhost:8080/ws' });
client.activate();
```

---

### Subscribe (receive messages)

Each user must subscribe to their own topic using their user ID:

```
/topic/messages/{yourUserId}
```

Example for Alice (`id = abc123`):

```javascript
client.subscribe('/topic/messages/abc123', (message) => {
  const msg = JSON.parse(message.body);
  console.log(msg.content);
});
```

---

### Send a Message

Send to the server via:

```
/app/chat.send
```

Payload:

```json
{
  "senderId": "abc123",
  "receiverId": "def456",
  "content": "Hey Bob!"
}
```

Example:

```javascript
client.publish({
  destination: '/app/chat.send',
  body: JSON.stringify({
    senderId: 'abc123',
    receiverId: 'def456',
    content: 'Hey Bob!'
  })
});
```

---

## Quick Start Walkthrough

1. **Start Elasticsearch and RabbitMQ.**

2. **Run the app:**
   ```bash
   mvn spring-boot:run
   ```

3. **Register two users:**
   ```bash
   curl -X POST http://localhost:8080/api/users/register \
        -H "Content-Type: application/json" \
        -d '{"username": "alice"}'

   curl -X POST http://localhost:8080/api/users/register \
        -H "Content-Type: application/json" \
        -d '{"username": "bob"}'
   ```
   Note the `id` from each response.

4. **Open two browser tabs** (or use a STOMP client). Each user connects to `ws://localhost:8080/ws` and subscribes to `/topic/messages/{theirId}`.

5. **Send a message** from Alice to Bob via `/app/chat.send`.

6. **Bob receives it** in real time on his subscription.

7. **Fetch history** anytime:
   ```bash
   curl http://localhost:8080/api/messages/{aliceId}/{bobId}
   ```

---

## Project Structure

```
src/main/java/com/practice/simplechat/
├── SimpleChatApplication.java
├── config/
│   ├── WebSocketConfig.java      # STOMP + in-memory broker setup
│   └── RabbitMQConfig.java       # Exchange, queue, binding, JSON converter
├── controller/
│   ├── ChatController.java       # WebSocket @MessageMapping
│   └── UserController.java       # REST endpoints
├── document/
│   ├── MessageDocument.java      # Elasticsearch document for messages
│   └── UserDocument.java         # Elasticsearch document for users
├── dto/
│   ├── ChatMessageDto.java       # Message payload (in/out)
│   └── UserDto.java              # User payload (in/out)
├── repository/
│   ├── MessageRepository.java    # ES queries for messages
│   └── UserRepository.java       # ES queries for users
└── service/
    ├── ChatService.java          # Send, deliver (RabbitMQ listener), history
    └── UserService.java          # Register, list users
```
