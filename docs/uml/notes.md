# Notes on the UML diagrams

The diagrams were written from the final source code. The files are in this folder as PlantUML sources (`.puml`) with the rendered images (`.png`):

- `class-server.png`, `class-client.png`: class diagrams (the packages show the model/view separation: nothing in a package marked "no JavaFX" imports `javafx`).
- `deployment.png`: server machine, client machines and the TCP/IP links.
- `sequence-session.png`: join, chat, `allUsers`, read-only refusal and leave.
- `usecase.png`: the use cases of the user, the read-only user and the server operator.

## Where the final code differs from `docs/design.md`

| Design | Final code | Why |
|---|---|---|
| `ClientListener` with `connected()` and `readOnlyMode()` | Four events: `chatMessage`, `userList`, `serverNotice`, `disconnected` | `ChatClient.connect()` returns only after the server answered the join, so the caller already knows the mode. |
| `serverStarted(port)` | `serverStarted(host, port)` | The log line shows the address. |
| Not in the design | `ServerMessages`, `ConfigException` (one per module), `ServerApp.UserEntry`, `ChatView.ChatLine`, `Protocol.Line`, `Protocol.LineTooLongException` | Small helpers: one place for the log texts, readable configuration errors, list rows that keep two users with the same name apart. |
| `ClientHandler` | Also takes a handshake timeout | Added by the security review (a silent connection is dropped after 10 seconds). |
| Client sends on the calling thread | `ChatClient` sends through one background writer thread | Added by the security review so the window never blocks on the network. |
| Console launcher in `chat.server.console` | `java TCPServer --console` and `chat.client.console.ConsoleClient` | Same idea, started from the entry class. |
