# Demo video guide (3 minutes)

The genuine Windows demonstration is recorded as [`AliLamididi_project1_demo.mp4`](./AliLamididi_project1_demo.mp4). It shows the packaged server and four clients, including read-only mode, broadcast messages, `allUsers`, `bye`, `end`, and LEAVE. The file is 3:41; this exceeds the guide's intended 3:00 ceiling, so trim it if the course enforces that limit.

## 1. Before recording

1. Build the JARs: `scripts\package.bat`, then open a terminal in the `artifacts` folder (it holds `TCPServer.jar`, `TCPClient.jar`, `server.properties`, `client.properties`).
2. Check the environment: `scripts\check-environment.bat`.
3. Open IntelliJ with these files ready in tabs: `ServerConfig.java`, `server.properties`, `ChatServer.java`, `docs/protocol.md`, `ServerListener.java`, `ClientListener.java`.
4. Open `docs/uml/deployment.png` in an image viewer.
5. Screen: 1920x1080, notifications off (Windows Focus mode), close other applications, large terminal font.
6. Prepare four terminals in `artifacts`: **S** (server), **A**, **B**, **G** (clients).
7. Rehearse once with a timer. Recording tools: Windows 11 Snipping Tool (Win+Shift+R, record a region or the screen) or OBS Studio.

## 2. Commands

| Terminal | Command |
|---|---|
| S | `java -jar TCPServer.jar` |
| A | `java -jar TCPClient.jar localhost 3000` |
| B | `java -jar TCPClient.jar localhost 3000` |
| G | `java -jar TCPClient.jar localhost 3000` |

Optional, to show the window-less server in the walkthrough: `java -jar TCPServer.jar --console`.

## 3. Sequence and narration (about 400 words)

**0:00–0:20 – Introduction** (deployment diagram, then the repository tree)
"This is a multi-client chat in Java. One TCP server distributes messages to many JavaFX clients. The project has two Maven modules, TCPServer and TCPClient, and the model is separated from the JavaFX view."

**0:20–1:10 – Code walkthrough** (IntelliJ)
- `server.properties` and `ServerConfig`: "The address and port come from a properties file next to the JAR, so changing them needs no recompiling."
- `ChatServer`: "Each client is handled on its own virtual thread."
- `docs/protocol.md`: "The protocol is one text line per message."
- `ServerListener` and `ClientListener`: "The model reports events through these interfaces. The model packages never import JavaFX, so the same model also runs from the console."

**1:10–1:20 – Start the server** (terminal S)
"I start the server. The log shows Server Started and Waiting for Client."

**1:20–1:45 – Two named clients** (terminals A and B)
"The client opens on a login screen. I join as alice, then as bob. The status shows Online with a green circle. The server list shows both users in different colors, and the log says Welcome."

**1:45–2:05 – Read-only client** (terminal G)
"If I leave the username empty, the client joins in read-only mode: a banner is shown and the input is disabled. The server list does not change."

**2:05–2:30 – Messages**
"alice sends a message with the SEND button, bob with the Enter key. Every client sees the message with the sender and the time, including the sender and the read-only client."

**2:30–2:45 – allUsers**
"When alice types allUsers, only alice receives the list of active users."

**2:45–2:55 – Leaving**
"bob types bye and alice clicks LEAVE. The status turns Offline with a grey circle, and both users disappear from the server list."

**2:55–3:00 – Close**
"The source, JARs, diagrams and tests are in the repository. Thank you."

## 4. Actual recording status

- [x] Packaged JARs were built and launched for the demonstration.
- [x] Full-screen capture was selected (1920x1200).
- [x] File saved as `AliLamididi_project1_demo.mp4` and linked from the README.
- [ ] Runtime at most 3:00: current recording is 3:41; trim it if the course enforces the limit.
- [ ] Playback reviewed from start to finish.
