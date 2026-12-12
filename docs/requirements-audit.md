# Requirements audit

Every requirement of `docs/requirements.md` with the code that implements it and the evidence. Status: **Done** (implemented and verified), **Partial** (implemented, part of the verification still to do by hand), **To do** (not part of the code).

## Functional requirements

| ID | Where it is implemented | Evidence | Status |
|---|---|---|---|
| C1 | `LoginView`, `ClientApp.join`, `ClientHandler.handshake` | Window run: login screen, join as carol/frank | Done |
| C2 | `LoginView` (empty field), `ChatView` (banner, disabled input), `ChatClient.send`, `ClientHandler.onMessage` | Window run, `ChatServerTest.readOnlyClientCannotSendOrAskForUsers`, `ChatClientTest.readOnlyClientNeverSends...` | Done |
| C3 | `ChatView` (SEND, Enter filter) | Window run (button and Enter key events) | Done |
| C4 | `CommandParser`, `ChatClient.send`, `ClientHandler.onUsers` | `ChatServerTest.usersAnswerGoesOnlyToTheRequester...`, window run | Done |
| C5 | `CommandParser`, `ChatClient.disconnect`, `ChatView` (LEAVE), `ClientHandler.commandLoop` | `ChatClientTest`, `ChatServerTest.byeIs...`, window run (typing bye, LEAVE button) | Done |
| C6 | `ChatView.showOffline`, `client.css` | Window run: label and circle classes `online` / `offline` | Done |
| S1 | `ChatServer`, `ClientHandler` | `ChatServerStressTest` (50 clients, three runs) | Done |
| S2 | `MessageFormatter`, `ClientRegistry.broadcast` | `MessageFormatterTest`, `ChatServerTest.messageReachesEveryone...` | Done |
| S3 | `ServerApp`, `UserListCell` | Window run: list follows joins and leaves; read-only clients not listed | Done |
| S4 | `ServerApp.nextColor` | Window run: different colors, stable per user | Done |
| S5 | `ServerMessages`, `ServerApp`, `ConsoleServerListener` | Window run: `Server Started`, `Waiting for Client...`, `Welcome ...` | Done |
| I1–I3 | `ServerApp`; read-only broadcast; `ChatView.showOffline` | Window runs | Done |

## Technical constraints

| ID | Where | Evidence | Status |
|---|---|---|---|
| T1 | `ServerSocket` / `Socket` only | Source | Done |
| T2 | `GridPane` in `ServerApp`, `LoginView`, `ChatView`; `server.css`, `client.css` | Window runs | Done (checked with JavaFX 11; the POMs use JavaFX 21) |
| T3 | Plain Maven projects | Opens in IntelliJ as Maven projects | Partial: to open in IntelliJ by hand |
| T4 | `Executors.newVirtualThreadPerTaskExecutor` in `ChatServer` | `ChatServerTest.clientsAreServedOnVirtualThreads` | Done |
| T5 | `ServerConfig`, `ClientConfig` | JAR run with settings changed to 4000, no rebuild | Done |
| T6 | Separate model/config/console packages | Text search for `javafx` finds nothing there; console server and client work | Done |
| T7 | `TCPServer`, `TCPClient`, `ClientConfig.resolve` | JAR runs; argument override and usage tested | Done |
| T8 | Parent POM and two module POMs | POM files are well-formed; `mvn` could not be run in the build environment | Partial: run `mvn clean verify` on your machine |

## Deliverables

| ID | Status | What remains |
|---|---|---|
| D1 Maven source | Done | Run `mvn clean verify` once on your machine. |
| D2 Executable JARs | Partial | Build them on Windows with `scripts\package.bat` (JavaFX native libraries are taken for the operating system that runs Maven) and add `artifacts/` to the archive. |
| D3 Demo video | To do | Record it with `docs/demo-video-script.md`. |
| D4 Class diagram | Done | `docs/uml/class-server.png`, `class-client.png` |
| D5 Deployment diagram | Done | `docs/uml/deployment.png` |
| D6 Sequence / use case | Done | `docs/uml/sequence-session.png`, `usecase.png` |
| D7 GitHub | Partial | Create the repository, push, share the link. |
| D8 Blog post | Optional | Outline in `docs/blog-outline.md`. |
| D9 Archive | Partial | Name it `AliLamididi_project1.zip`, check it extracts and builds, submit on the course platform. |
