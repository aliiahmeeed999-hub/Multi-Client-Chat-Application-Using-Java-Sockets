# Requirements audit

Every requirement of `docs/requirements.md` with the code that implements it and the evidence. Status: **Done** (implemented and verified), **Partial** (implemented, part of the verification still to do by hand), **To do** (not part of the code).

## Functional requirements

| ID | Where it is implemented | Evidence | Status |
|---|---|---|---|
| C1 | `LoginView`, `ClientApp.join`, `ClientHandler.handshake` | Packaged JAR demonstration on Windows; automated tests | Done |
| C2 | `LoginView` (empty field), `ChatView` (banner, disabled input), `ChatClient.send`, `ClientHandler.onMessage` | Windows demonstration; `ChatServerTest.readOnlyClientCannotSendOrAskForUsers`, `ChatClientTest.readOnlyClientNeverSends...` | Done |
| C3 | `ChatView` (SEND, Enter filter) | Windows demonstration (SEND and Enter) | Done |
| C4 | `CommandParser`, `ChatClient.send`, `ClientHandler.onUsers` | `ChatServerTest.usersAnswerGoesOnlyToTheRequester...`, Windows demonstration | Done |
| C5 | `CommandParser`, `ChatClient.disconnect`, `ChatView` (LEAVE), `ClientHandler.commandLoop` | `ChatClientTest`, `ChatServerTest.byeIs...`, Windows demonstration (`bye`, `end`, LEAVE) | Done |
| C6 | `ChatView.showOffline`, `client.css` | Window run: label and circle classes `online` / `offline` | Done |
| S1 | `ChatServer`, `ClientHandler` | `ChatServerStressTest` (50 clients, three runs) | Done |
| S2 | `MessageFormatter`, `ClientRegistry.broadcast` | `MessageFormatterTest`, `ChatServerTest.messageReachesEveryone...` | Done |
| S3 | `ServerApp`, `UserListCell` | Windows demonstration: list follows joins and leaves; read-only clients not listed | Done |
| S4 | `ServerApp.nextColor` | Window run: different colors, stable per user | Done |
| S5 | `ServerMessages`, `ServerApp`, `ConsoleServerListener` | Window run: `Server Started`, `Waiting for Client...`, `Welcome ...` | Done |
| I1–I3 | `ServerApp`; read-only broadcast; `ChatView.showOffline` | Window runs | Done |

## Technical constraints

| ID | Where | Evidence | Status |
|---|---|---|---|
| T1 | `ServerSocket` / `Socket` only | Source | Done |
| T2 | `GridPane` in `ServerApp`, `LoginView`, `ChatView`; `server.css`, `client.css` | Windows GUI runs with JavaFX 21 dependencies | Done |
| T3 | Plain Maven projects | Opened in IntelliJ as Maven projects | Done |
| T4 | `Executors.newVirtualThreadPerTaskExecutor` in `ChatServer` | `ChatServerTest.clientsAreServedOnVirtualThreads` | Done |
| T5 | `ServerConfig`, `ClientConfig` | JAR run with settings changed to 4000, no rebuild | Done |
| T6 | Separate model/config/console packages | Text search for `javafx` finds nothing there; console server and client work | Done |
| T7 | `TCPServer`, `TCPClient`, `ClientConfig.resolve` | JAR runs; argument override and usage tested | Done |
| T8 | Parent POM and two module POMs | `mvn clean verify` on Windows and from the extracted archive; 52 tests pass | Done |

## Deliverables

| ID | Status | What remains |
|---|---|---|
| D1 Maven source | Done | `mvn clean verify` passed on Windows and from the extracted archive (52 tests). |
| D2 Executable JARs | Done | Generated with `scripts\package.bat`; JAR contents match a clean build from extracted sources. |
| D3 Demo video | Partial | No valid application recording is included. Bandicam attempts captured VS Code rather than the chat application; record and review the foreground app windows. |
| D4 Class diagram | Done | `docs/uml/class-server.png`, `class-client.png` |
| D5 Deployment diagram | Done | `docs/uml/deployment.png` |
| D6 Sequence / use case | Done | `docs/uml/sequence-session.png`, `usecase.png` |
| D7 GitHub | Done | Published to `https://github.com/aliiahmeeed999-hub/Multi-Client-Chat-Application-Using-Java-Sockets`; the remote `main` SHA was verified against local `HEAD`. |
| D8 Blog post | Optional | Outline in `docs/blog-outline.md`. |
| D9 Archive | Partial | The archive was extracted and built successfully, but rebuild it without the invalid recordings. A valid demo video remains outstanding. |
