# Design – Mini Project 1: Multi-Client Chat (Java TCP + JavaFX)

Based on `docs/requirements.md`. Nothing in this design exists for a reason other than a requirement ID.

## 1. Repository layout

```
tcp-chat/
├── pom.xml                  parent aggregator (packaging pom), modules: TCPServer, TCPClient
├── CLAUDE.md
├── docs/
├── TCPServer/               independent Maven project -> TCPServer.jar
└── TCPClient/               independent Maven project -> TCPClient.jar
```

Each module builds and runs on its own. The small set of protocol constants is written once in each module instead of creating a shared third module, so each project stays self-contained (A7).

## 2. TCPServer module

```
TCPServer/src/main/java/
├── TCPServer.java                  entry class (default package)
└── chat/server/
    ├── config/
    │   └── ServerConfig.java
    ├── model/                      NO javafx imports
    │   ├── ChatServer.java
    │   ├── ClientHandler.java
    │   ├── ClientRegistry.java
    │   ├── MessageFormatter.java
    │   ├── Protocol.java
    │   └── ServerListener.java     (interface)
    ├── console/
    │   └── ConsoleServerListener.java
    └── view/                       JavaFX only
        ├── ServerApp.java
        └── UserListCell.java
TCPServer/src/main/resources/
    server.properties, server.css
```

| Class | Responsibility | Requirements |
|---|---|---|
| `TCPServer` | Plain class with `main`. Loads `ServerConfig`, creates `ChatServer`, launches `ServerApp` through `Application.launch`. It does not extend `Application`: a main class that extends `Application` fails with a "JavaFX runtime components are missing" error when run from a shaded JAR. It is in the default package so `java TCPServer` and `java -jar TCPServer.jar` both work. | T7, T8 |
| `ServerConfig` | Reads `server.host` and `server.port` from `server.properties` in the working directory first, then from the bundled default. Validates the port. | T5 |
| `ChatServer` | Opens the `ServerSocket`, runs the accept loop on its own thread, starts one virtual thread per connection (`Executors.newVirtualThreadPerTaskExecutor`), reports events to a `ServerListener`, and stops cleanly. | S1, T1, T4 |
| `ClientHandler` | Serves one connection: reads lines, performs the join handshake, handles chat lines, `allUsers` and disconnect, and writes lines to its client (writes are synchronized because several threads can send to the same client). | C1, C2, C4, C5, S2 |
| `ClientRegistry` | Thread-safe set of connected `ClientHandler`s. Gives the list of named users (read-only clients excluded) and the full list for broadcasting. | S1, S2, C4, A3 |
| `MessageFormatter` | Builds the line sent to clients: sender username and time. One place to change the format. | S2 |
| `Protocol` | Constants for the message types and the time format (defined in `docs/protocol.md`). | all |
| `ServerListener` | Interface through which the model reports events. The model knows nothing else about whoever listens. | T6 |
| `ConsoleServerListener` | Prints the events to the console. Proves the model runs without JavaFX. | T6 |
| `ServerApp` | JavaFX application. `GridPane` with the activity log and the ListView; implements `ServerListener`; updates controls with `Platform.runLater`; keeps the random color of each user; stops the server when the window closes. | I1, S3, S4, S5, T2 |
| `UserListCell` | Custom `ListCell` showing a user's name on its background color. | S3, S4 |

`ServerListener` events: `serverStarted(port)`, `waitingForClient()`, `userJoined(name)`, `readOnlyClientJoined()`, `userLeft(name)`, `readOnlyClientLeft()`, `messageDistributed(text)`, `error(message)`, `serverStopped()`.

## 3. TCPClient module

```
TCPClient/src/main/java/
├── TCPClient.java                  entry class (default package)
└── chat/client/
    ├── config/
    │   └── ClientConfig.java
    ├── model/                      NO javafx imports
    │   ├── ChatClient.java
    │   ├── CommandParser.java
    │   ├── Protocol.java
    │   └── ClientListener.java     (interface)
    ├── console/
    │   └── ConsoleClient.java
    └── view/                       JavaFX only
        ├── ClientApp.java
        ├── LoginView.java
        └── ChatView.java
TCPClient/src/main/resources/
    client.properties, client.css
```

| Class | Responsibility | Requirements |
|---|---|---|
| `TCPClient` | Plain class with `main`. Parses `<ServerIPAddress> <PortNumber>`, builds `ClientConfig`, launches `ClientApp`. | T7 |
| `ClientConfig` | Reads `server.host` and `server.port` from `client.properties` (external file first, then bundled default); command-line arguments override them; validates input and prints usage. | T5, T7, A2 |
| `ChatClient` | Connects to the server, sends the join line (with or without a username), runs a background receive thread, exposes `send(text)` and `disconnect()`, and reports events to a `ClientListener`. | C1, C2, C3, C4, C5, T1, T6 |
| `CommandParser` | Classifies typed text as a chat message, `allUsers`, or a disconnect command (`end`, `bye`), after trimming and ignoring case. | C4, C5 |
| `Protocol` | Same message constants as the server's copy. | all |
| `ClientListener` | Interface for client events. | T6 |
| `ConsoleClient` | Terminal client built on the model only. | T6 |
| `ClientApp` | JavaFX application; switches between the login view and the chat view; implements `ClientListener`; uses `Platform.runLater`. | T2 |
| `LoginView` | `GridPane` with the username field and the Join button; empty username means READ-ONLY MODE. | C1, C2, A4 |
| `ChatView` | `GridPane` with history, input text area, SEND, LEAVE, the Online label with its circle, and the READ-ONLY MODE banner (input and SEND disabled in that mode). | C2, C3, C5, C6, I3, A9 |

`ClientListener` events: `connected()`, `readOnlyMode()`, `chatMessage(text)`, `userList(names)`, `serverNotice(text)`, `disconnected(reason)`.

## 4. How the view is notified (T6)

The model never calls the view. It calls the listener interface. The view implements the interface and moves every update onto the JavaFX thread with `Platform.runLater`. The model contains no `javafx` import and no `Platform` call. A change to the screens cannot require a change to the sockets or the protocol, and the console classes are the proof that the model stands alone.

## 5. Threading

**Server**
- One accept thread runs `ChatServer.accept()` in a loop.
- Each accepted socket is handled by a `ClientHandler` on its own virtual thread.
- Listener callbacks run on those threads, so `ServerApp` must hop to the FX thread.
- The JavaFX Application Thread only draws; it never reads from a socket.

**Client**
- One background receive thread reads lines and calls the `ClientListener`.
- Sending is a short write guarded by a lock; the connection attempt is made off the FX thread so the login screen never freezes.

## 6. Shared state and thread safety

| State | Where | How it is protected |
|---|---|---|
| Set of connected clients | `ClientRegistry` | Concurrent collection; broadcasts iterate over a snapshot so a join or leave during a broadcast cannot break it. |
| Output stream of one client | `ClientHandler` | Writes are synchronized: two broadcasts can reach the same client at once. |
| Random color per user | `ServerApp` | Touched only on the JavaFX thread. |
| Connection state of the client | `ChatClient` | A single volatile flag; the socket is closed once. |

## 7. Requirement coverage

| Requirement | Class(es) |
|---|---|
| C1, C2 | `LoginView`, `ChatClient`, `ClientHandler` |
| C3 | `ChatView`, `ChatClient` |
| C4 | `CommandParser`, `ClientHandler`, `ClientRegistry` |
| C5 | `CommandParser`, `ChatView`, `ChatClient`, `ClientHandler` |
| C6, I3 | `ChatView`, `ClientListener` |
| S1, T4 | `ChatServer`, `ClientHandler` |
| S2 | `ClientHandler`, `MessageFormatter`, `ClientRegistry` |
| S3, S4, S5, I1 | `ServerApp`, `UserListCell`, `ServerListener` |
| T5 | `ServerConfig`, `ClientConfig` |
| T6 | the model/view split, the two listener interfaces, the console classes |
| T7, T8 | `TCPServer`, `TCPClient`, `ClientConfig`, the poms |

## 8. Deliberately left out

A shared "common" module, a database, message history, accounts, encryption, private messages, a dependency-injection framework, and any logging library. None of them is required by the assignment.
