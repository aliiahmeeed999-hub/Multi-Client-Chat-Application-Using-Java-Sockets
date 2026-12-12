# Demo video script (3 minutes)

Before recording: start nothing yet; have the two JARs and their `.properties` files in one folder, three terminals (or run configurations) ready, and the code open in IntelliJ.

| Time | On screen | Say |
|---|---|---|
| 0:00–0:20 | Deployment diagram, then the repository tree | "A TCP chat: one server, many JavaFX clients. Two Maven modules; the model is separate from the JavaFX view." |
| 0:20–1:10 | `ServerConfig` and `server.properties`; `ChatServer` (virtual threads); `docs/protocol.md`; the `ServerListener` / `ClientListener` interfaces; search for `javafx` in a model package (no result) | "Settings come from a file, so no recompiling. Each client runs on a virtual thread. The protocol is one line per message. The model never imports JavaFX, so a console server and a console client run on the same classes." |
| 1:10–1:20 | Terminal: `java -jar TCPServer.jar` | Server window opens: `Server Started`, `Waiting for Client...` |
| 1:20–1:45 | Start the client with `java -jar TCPClient.jar localhost 3000`; join as `alice`; start a second client, join as `bob` | Online label and green circle; `Welcome alice`, `Welcome bob` in the log; two users with different colors |
| 1:45–2:05 | Third client: leave the username empty | READ-ONLY MODE banner, input disabled; the server list does not change |
| 2:05–2:30 | `alice` sends with SEND; `bob` sends with Enter | Everyone sees `[time] user: text`, the sender too, the read-only client too |
| 2:30–2:45 | `alice` types `allUsers` | Only alice sees the list |
| 2:45–2:55 | `bob` types `bye`; `alice` clicks LEAVE | Grey circle, Offline; users leave the server list and the log |
| 2:55–3:00 | Server window | "Thanks: code, JARs, diagrams and tests are in the repository." |

Keep the video under 3 minutes: rehearse once with a timer.
