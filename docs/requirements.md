# Requirements – Mini Project 1: Multi-Client Chat (Java TCP + JavaFX)

Source: `project_1_requirements_v2.pdf`. The decisions below are final.

## Decisions

| ID | Decision |
|---|---|
| A1 | The server broadcasts each formatted message to every connected client, including the sender. |
| A2 | The client reads `server.host` and `server.port` from `client.properties`; command-line arguments, when given, override them. The server reads its settings from `server.properties`. |
| A3 | Read-only clients are not listed in the server ListView or in `allUsers` answers. The server log records an anonymous read-only connection. |
| A4 | The client starts on a login screen with a username field and a Join button. An empty username connects in READ-ONLY MODE. |
| A5 | No special handling of duplicate usernames. The behavior is recorded during testing. |
| A6 | JDK 21 LTS with JavaFX 21. |
| A7 | One Git repository, a parent aggregator POM, and two independent modules: `TCPServer` and `TCPClient`. |
| A8 | Main classes are named `TCPServer` and `TCPClient`. The JARs run as `java -jar TCPServer.jar` and `java -jar TCPClient.jar localhost 3000`. |
| A9 | In READ-ONLY MODE the message input and SEND are disabled; the client can only read messages and use LEAVE. `allUsers` is therefore not available to read-only clients. |

## Functional requirements

| ID | Requirement | Acceptance criterion |
|---|---|---|
| C1 | The user enters a username before accessing the full chat interface. | Start the client: the login screen appears. Enter `alice` and click Join: the chat screen opens with the input and SEND enabled. |
| C2 | Without a username, the client is restricted to READ-ONLY MODE. | Join with an empty field: the chat screen shows a READ-ONLY MODE banner, the input and SEND are disabled, and messages sent by other users still appear. A terminal client that joins without a username and sends a chat line receives an error and nothing is broadcast. |
| C3 | Messages are sent with the SEND button or the Enter key. | `alice` types `hi` and clicks SEND, then types `hello` and presses Enter: both messages appear in `bob`'s window. |
| C4 | `allUsers` returns the list of active clients to the requesting user only. | With `alice` and `bob` connected, `alice` types `allUsers`: `alice` sees `alice, bob`; `bob`'s window shows nothing new. |
| C5 | `end`, `bye` or the LEAVE button disconnect the client and notify the server. | Each of the three, used by a different client, closes that client's connection; the server log records the departure and the name disappears from the server list. |
| C6 | The client shows an "Online" label and a circle indicator. | After joining: label `Online` with a green circle. After leaving: an offline label with a grey circle. |
| S1 | The server accepts multiple concurrent connections. | Three clients connected at the same time can all send and receive messages. |
| S2 | The server formats each message with the sender's username and the time, and sends it to all clients, sender included (A1). | `alice` sends `hi`: every connected client, including `alice` and read-only clients, shows the message with `alice` and the same time stamp. |
| S3 | The server UI shows a live ListView of connected usernames. | A name appears when a user joins and disappears when the user leaves, including when the client window is closed without LEAVE. Read-only clients are not listed (A3). |
| S4 | Users in the server list get random background colors. | Two connected users have different background colors, and each user's color stays the same while connected. |
| S5 | The server shows an activity log. | The log shows `Server Started`, `Waiting for Client` and `Welcome alice`. A read-only connection is logged as an anonymous read-only connection (A3). |
| I1 | The server has a JavaFX window (implied by S3 and S5). | `java -jar TCPServer.jar` opens a window containing the log and the user list. |
| I2 | Read-only clients receive every broadcast (implied by C2). | Covered by the C2 and S2 checks. |
| I3 | After disconnecting, the client shows an offline state (implied by C6). | Covered by the C6 check. |

## Technical and operational constraints

| ID | Constraint | Acceptance criterion |
|---|---|---|
| T1 | Java with TCP sockets. | Networking uses `ServerSocket` and `Socket`; no UDP code exists. |
| T2 | JavaFX with GridPane layout and CSS styling. | The server window, the login screen and the chat screen are laid out with `GridPane`; their styles come from `server.css` and `client.css`. |
| T3 | IntelliJ IDEA. | The repository opens in IntelliJ and both applications run from IntelliJ. |
| T4 | The server uses virtual threads. | Each client is handled on a virtual thread: `Thread.currentThread().isVirtual()` returns `true` inside the client handler (checked with a temporary log or a test). |
| T5 | Server IP and port are loaded at runtime from a properties file. | Change the port from 3000 to 4000 in the `server.properties` and `client.properties` next to the JARs and restart: both use port 4000 without rebuilding. |
| T6 | The model is independent of the JavaFX view. | A text search for `javafx` in the model and config packages returns nothing, and the console listener or console client runs on the same model without the UI. |
| T7 | Launch commands. | `java -jar TCPServer.jar` starts with no arguments. `java -jar TCPClient.jar localhost 3000` connects. Arguments override `client.properties`. Invalid arguments print a usage message. |
| T8 | Maven projects. | `mvn clean verify` at the root builds and tests both modules, and each module also builds on its own. |
| A5 | Duplicate usernames. | Two clients join as `alice`; the resulting behavior is written down in `docs/test-plan.md`. |

## Deliverables

| ID | Deliverable | Acceptance criterion |
|---|---|---|
| D1 | Maven source code for TCPServer and TCPClient. | A fresh clone builds with `mvn clean verify`. |
| D2 | Executable JAR for each application. | `TCPServer.jar` and `TCPClient.jar` run from a folder outside the project. |
| D3 | 3-minute demo video. | The video lasts at most 3 minutes and shows the code walkthrough and every C and S requirement live. |
| D4 | UML class diagram. | It matches the final code, classes and relationships. |
| D5 | UML deployment diagram. | It shows the server node, client nodes and TCP/IP links with the port. |
| D6 | Optional sequence or use case diagram. | If included, it uses the class and message names from the code. |
| D7 | GitHub repository with commit history and README. | The repository is shared, its commits follow the development steps, and the README instructions work on a fresh clone. |
| D8 | Optional technical blog post. | If included, the link is published and its claims match the code. |
| D9 | Submission archive. | `AliLamididi_project1.zip` contains the source, the JARs, the diagrams and the prompt log; it extracts and builds; it is submitted on the course platform, not by email. |

## Out of scope

Database or message history, passwords or accounts, encryption, private messages, file transfer, join/leave notifications to other clients, REST APIs, cloud deployment, UDP.
