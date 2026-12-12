# Test plan – Mini Project 1

Setup for the manual steps: one server, three clients: **alice** and **bob** (named) and **guest** (empty username, read-only).

Start the applications (from the folder holding the JARs and the `.properties` files):

```
java -jar TCPServer.jar
java -jar TCPClient.jar localhost 3000
```

## Run record

- **Date and environment:** 12 December 2026, Windows, Eclipse Temurin JDK 21.0.13, Maven 3.10.3, JavaFX 21.0.5 dependencies.
- **Environment refresh:** the long-running Copilot shell initially inherited `JAVA_HOME` for Zulu 22 and a PATH without Maven, even though persistent User and Machine variables point to Temurin 21 and Maven 3.10.3. The extracted build was run with process-level paths set to those installed versions; a fresh user terminal or IDE restart is needed to refresh the inherited shell environment.
- **Maven:** `mvn clean verify` passed: 30 of 30 server tests and 22 of 22 client tests. `scripts\package.bat` generated `artifacts\TCPServer.jar` and `artifacts\TCPClient.jar`.
- **Archive and JAR audit:** the final ZIP was extracted into a new temporary directory and built there with `mvn clean verify`; all 52 tests passed. The packaged JAR class contents matched a clean build from the extracted sources.
- **Windows GUI and communication:** the packaged server and client JARs were run. Three named clients and a read-only client joined; broadcasts via SEND and Enter, `allUsers`, `bye`, `end`, and LEAVE were exercised. The server log, online-user list, read-only banner, received messages, and offline states were verified. This was not captured in a valid screen recording.
- **External configuration:** server and client properties beside the JARs were changed to port 4000 and tested without recompiling. Console server/client smoke tests and JavaFX JAR launch checks also passed.
- **Demo video:** no valid recording is included. The MP4 attempts were fully decodable, but frame inspection showed only VS Code, not the application; they are excluded from the submission.

## How the results were obtained

The Maven build, packaging, JAR checks, and GUI interactions were run on Windows with JDK 21 and JavaFX 21 dependencies. The server and clients are the packaged applications communicating over TCP. A foreground screen recording remains to be made.

Automated checks: `mvn clean verify` at the repository root runs the JUnit tests of both modules.

| Step | Action | Expected result | Requirement | Result |
|---|---|---|---|---|
| 1 | `mvn clean verify` at the root | Both modules build, all tests pass | T8, D1 | Pass on Windows: 30 server and 22 client tests. |
| 2 | Start the server | Window opens with an activity log and an empty user list; log shows `Server Started` and `Waiting for Client...` | I1, S5 | Pass (packaged JAR on Windows). |
| 3 | Start a client | Login screen appears with a username field and a Join button | C1, A4 | Pass (packaged JAR on Windows). |
| 4 | Join as `alice` | Chat screen opens, input and SEND are enabled, status shows `Online` with a green circle; server log shows `Welcome alice`; `alice` appears in the server list | C1, C6, S3, S5 | Pass (Windows demonstration). |
| 5 | Join as `bob` from a second client | Same as step 4 for `bob`; the server list shows two users with different background colors | S1, S3, S4 | Pass (Windows demonstration; multiple named users listed). |
| 6 | Join with an empty username from a third client | READ-ONLY MODE banner shown, input and SEND disabled; server log shows an anonymous read-only connection; the server list does not change | C2, S5, A3, A9 | Pass (Windows demonstration; banner, disabled input, and server log verified). |
| 7 | `alice` types `hello` and clicks SEND | `alice`, `bob` and `guest` all show `[time] alice: hello` with the same time | C3, S2, A1, I2 | Pass (Windows demonstration; all clients received the broadcast). |
| 8 | `bob` types `hi` and presses Enter | All three clients show `[time] bob: hi` | C3, S2 | Pass (Windows demonstration; Enter submitted the message). |
| 9 | `bob` presses Shift+Enter between two lines, then Enter | One message is sent, the line break shows as a space | C3 | Pass (window run on Linux) |
| 10 | `alice` types `allUsers` | `alice` sees `Active users: alice, bob` (not `guest`); `bob` and `guest` see nothing new; the server log shows no chat message | C4, A3 | Pass (Windows demonstration and JUnit; response was requester-only). |
| 11 | `alice` types `bye for now` | It is sent as an ordinary message (the command only works as the whole text) | C4, C5 | Pass (JUnit and console clients) |
| 12 | `bob` types `bye` | `bob` shows `Offline` with a grey circle and cannot type; server log shows `bob left the chat`; `bob` leaves the server list | C5, C6, I3, S3 | Pass (Windows demonstration; offline status and server list/log updated). |
| 13 | A named client such as `carol` types `end` | Same as step 12 for that client | C5 | Pass (JUnit and Windows GUI demonstration; command `end`). |
| 14 | `alice` clicks LEAVE | Same as step 12 for `alice` | C5, C6 | Pass (Windows demonstration; Offline state and server log/list updated). |
| 15 | Close the window of a connected client with the window button | The server removes the user from the list and logs the departure | C5, S3 | Pass (window run: close request on the client window, server logged `gina left the chat`) |
| 16 | Stop the server (close its window) while clients are connected | Clients show `Offline` with the message that the connection was lost | C6, I3 | Pass (window run: closing the server window turned the connected client window Offline with `Connection to the server was lost.`, input disabled) |
| 17 | Start a client while no server runs | The login screen shows a readable error and stays usable | Robustness | Pass (window run on Linux: readable error) |
| 18 | Start a server while its port is in use | The server window shows a clear error in the log; no crash | Robustness | Pass (window run: the server window logged `ERROR: Port 3182 is already in use. Is another server already running?`) |
| 19 | Join as `alice` from two clients | Both are accepted (decision A5); write down what the server list shows | A5 | Pass: both accepted and both listed (JUnit, decision A5) |
| 20 | Send a very long message, accented characters and emoji | Delivered unchanged to all clients | S2 | Pass (real sockets: accents, Arabic, emoji and a message of more than 900 characters arrive unchanged; the 1000-character client limit is covered by a JUnit test) |
| 21 | Put `server.port=4000` in `server.properties` and `server.port=4000` in `client.properties` next to the JARs, restart both | The server listens on 4000 and the client connects to 4000, with no rebuild | T5 | Pass (hand-built JARs run from a new folder, settings files next to them changed to 4000, no rebuild) |
| 22 | Start the client with arguments `localhost 4000` while `client.properties` says 3000 | The client connects to 4000 | T5, T7 | Pass (arguments override client.properties) |
| 23 | Start the client with `localhost abc` or with one argument | A usage message is printed and the client exits | T7 | Pass (usage message, exit code 1) |
| 24 | 50 clients send 20 messages each at the same time | Every client receives every message; no server error | S1, S2, T4 | Pass (JUnit stress test, run three times) |
| 25 | Check that a handler runs on a virtual thread | `Thread.currentThread().isVirtual()` is true in the client handler | T4 | Pass (JUnit) |
| 26 | Search the model, config and console packages for `javafx` | No result; the console server and console client run on the same model | T6 | Pass (text search: no result) |
| 27 | Run `java -jar TCPServer.jar` and `java -jar TCPClient.jar localhost 3000` from a new folder with the two `.properties` files | Both start | T7, D2 | Pass: packaged JARs launched on Windows; the extracted archive also rebuilt successfully. |
