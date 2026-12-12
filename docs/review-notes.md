# Review notes

Three review passes were made over the finished features (Prompts 20, 21 and 22). Each finding lists what was decided.

## Review 1 – Architecture and separation of concerns (Prompt 20)

Checks: a text search for `javafx` in the model, config and console packages of both modules returns nothing (T6). The console server (`java TCPServer --console`) and the console client run on the same model classes as the windows, so the view can be replaced without touching the model. Every class has one responsibility; the model reports events only through `ServerListener` and `ClientListener`.

| # | Finding | Severity | Decision |
|---|---|---|---|
| A1 | The code differs from `docs/design.md`: `ClientListener` has four events (the `connected` and `readOnlyMode` events are not needed because `connect()` returns only after the handshake); `ServerListener.serverStarted` carries host and port; `ServerMessages`, `ConfigException` and `UserEntry` were added. | Low | Accepted. The differences are listed in the class diagram notes. |
| A2 | `Protocol` exists once per module. | Low | Accepted on purpose (decision A7: each module stays self-contained). |
| A3 | Nothing in the model depends on the view. | – | No action. |

## Review 2 – Code quality (Prompt 21)

| # | Finding | Severity | Decision |
|---|---|---|---|
| Q1 | A temporary `System.out` debug line printing `isVirtual()` is still in `ClientHandler.run()`. The virtual-thread check is already covered by a test. | Medium | Fix (21a). |
| Q2 | `ServerListener.lineReceived` was a temporary event used before messaging existed. | Medium | Remove (21a). |
| Q3 | Chat messages are logged with two time stamps: the log prefix and the time already inside the message (`[21:02:08] [21:02:08] alice: ...`). | Medium | Fix (21a): chat lines are logged as they are. |
| Q4 | `Waiting for Client...` is logged again after every accepted client, which fills the log. | Low | Fix (21a): logged once when the server starts. |
| Q5 | `ServerApp.start` (54 lines) and the `ChatView` constructor (78 lines) are long. | Low | Fix (21a): split into layout and wiring methods. |
| Q6 | No unused imports, no swallowed exceptions without a comment, every public type has Javadoc. | – | No action. |

## Review 3 – Concurrency, resources and security (Prompt 22)

| # | Finding | Risk | Decision |
|---|---|---|---|
| S1 | A username containing a comma breaks the `USERS` answer; a name containing `: ` can fake another sender's line; very long names and control characters are accepted. | Medium | Fix (22a): usernames are 1–20 characters without commas, colons or control characters; otherwise the join is refused with an `ERROR`. |
| S2 | `readLine` has no length limit: a client can send an endless line and exhaust the server's memory. | Medium | Fix (22a): lines longer than 2000 characters close the connection. The client refuses chat messages longer than 1000 characters before sending. |
| S3 | A connection that never sends `JOIN` keeps a handler waiting forever. | Low | Fix (22a): 10-second handshake timeout. |
| S4 | The client writes to the socket on the JavaFX thread; a stalled server could freeze the window. | Medium | Fix (22a): writes go through a single background writer thread, in order. |
| S5 | A client that stops reading can block the broadcast to it (Java sockets have no write timeout). | Low | Not fixed; documented as a known limitation in the README. |
| S6 | Traffic is not encrypted and there is no password. | – | Out of scope: the assignment asks for a username only. |
| S7 | Shared state: the registry is a copy-on-write list, each client's output is synchronized, colors are touched only on the JavaFX thread, the connection flags are atomic. No problem found. | – | No action. |
