# Demo video guide (3 minutes)

No valid application demo video is currently included. The file previously named `AliLamididi_project1_demo.mp4` and two subsequent Bandicam attempts were inspected; their frames show the VS Code window, not the chat application, so none should be submitted as a demo. The packaged applications were exercised, but the recording must be made with the chat windows actually visible in the foreground.

Computer Use actions can interact with the JavaFX windows in the background, while Bandicam records the foreground. During recording, keep the relevant application window visible on screen and switch between the server and client windows when the sequence below calls for it. Save the verified result as `docs/AliLamididi_project1_demo.mp4`.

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

## 4. Recording status and final checks

- [x] Packaged JARs were built and launched; the server and multiple clients were exercised.
- [x] Bandicam was configured for full-screen capture at 1920x1200.
- [ ] Record the actual chat application with its windows visible, following the sequence above.
- [ ] Keep the final recording within 3:00.
- [ ] Play the saved MP4 and confirm that it shows the chat application, not the desktop or editor.

The attempted MP4 files were fully decoded but visually showed only VS Code; they are not included in the submission archive. The final video still requires a foreground recording of the application.
