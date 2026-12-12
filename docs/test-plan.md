# Test plan – Mini Project 1

Setup for the manual steps: one server, three clients: **alice** and **bob** (named) and **guest** (empty username, read-only).

Start the applications (from the folder holding the JARs and the `.properties` files):

```
java -jar TCPServer.jar
java -jar TCPClient.jar localhost 3000
```

## Run record

- **Date and environment:** 12 December 2026, Linux container, JDK 21.0.13.1, JavaFX 11 (the JavaFX 21 artifacts could not be downloaded), Maven 3.8.7 installed but unable to resolve dependencies.
- **Maven:** `mvn clean verify` could not be run. The container has no access to Maven Central (name resolution fails for `repo.maven.apache.org`), and an attempt to use the offline Debian Maven repository failed on plugin dependency versions. Steps 1 and 27 are therefore **not executed**.
- **Substitute for step 1:** both modules compiled with `javac --release 21` and all 52 JUnit tests were run with the JUnit console launcher: 30 of 30 passed in TCPServer and 22 of 22 in TCPClient. This is not a Maven result.
- **Not verified:** the windows were never run with JavaFX 21; the shaded JARs built by Maven were never produced; nothing was run on Windows or in IntelliJ.

## How the results were obtained

The checks were run on Linux with JDK 21 and JavaFX 11 (the Maven build itself could not be run in that environment, because Maven could not download dependencies). The windows were started for real under a virtual display and driven by a small test program that fills in fields and presses buttons; the server and the other users were real processes talking over TCP. Steps marked "to run on Windows" or "to try by hand" were not run.

Automated checks: `mvn clean verify` at the repository root runs the JUnit tests of both modules.

| Step | Action | Expected result | Requirement | Result |
|---|---|---|---|---|
| 1 | `mvn clean verify` at the root | Both modules build, all tests pass | T8, D1 | Not run here: Maven cannot download dependencies in the build environment. To run on Windows. |
| 2 | Start the server | Window opens with an activity log and an empty user list; log shows `Server Started` and `Waiting for Client...` | I1, S5 | Pass (window run on Linux, JavaFX 11) |
| 3 | Start a client | Login screen appears with a username field and a Join button | C1, A4 | Pass (window run on Linux) |
| 4 | Join as `alice` | Chat screen opens, input and SEND are enabled, status shows `Online` with a green circle; server log shows `Welcome alice`; `alice` appears in the server list | C1, C6, S3, S5 | Pass (window run on Linux, user carol; log line Welcome carol, name in the server list) |
| 5 | Join as `bob` from a second client | Same as step 4 for `bob`; the server list shows two users with different background colors | S1, S3, S4 | Pass (window run on Linux: two users listed with different colors) |
| 6 | Join with an empty username from a third client | READ-ONLY MODE banner shown, input and SEND disabled; server log shows an anonymous read-only connection; the server list does not change | C2, S5, A3, A9 | Pass (window run on Linux: banner shown, input and SEND disabled, anonymous connection logged, list unchanged) |
| 7 | `alice` types `hello` and clicks SEND | `alice`, `bob` and `guest` all show `[time] alice: hello` with the same time | C3, S2, A1, I2 | Pass (window run on Linux) |
| 8 | `bob` types `hi` and presses Enter | All three clients show `[time] bob: hi` | C3, S2 | Pass (window run on Linux, Enter key event) |
| 9 | `bob` presses Shift+Enter between two lines, then Enter | One message is sent, the line break shows as a space | C3 | Pass (window run on Linux) |
| 10 | `alice` types `allUsers` | `alice` sees `Active users: alice, bob` (not `guest`); `bob` and `guest` see nothing new; the server log shows no chat message | C4, A3 | Pass (window run and JUnit) |
| 11 | `alice` types `bye for now` | It is sent as an ordinary message (the command only works as the whole text) | C4, C5 | Pass (JUnit and console clients) |
| 12 | `bob` types `bye` | `bob` shows `Offline` with a grey circle and cannot type; server log shows `bob left the chat`; `bob` leaves the server list | C5, C6, I3, S3 | Pass (window run: Offline, grey circle, input disabled; server log and list updated) |
| 13 | A fourth client joins as `dave` and types `end` | Same as step 12 for `dave` | C5 | Pass (JUnit and console clients, command end) |
| 14 | `alice` clicks LEAVE | Same as step 12 for `alice` | C5, C6 | Pass (window run on Linux) |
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
| 27 | Run `java -jar TCPServer.jar` and `java -jar TCPClient.jar localhost 3000` from a new folder with the two `.properties` files | Both start | T7, D2 | Partly: hand-built JARs started on Linux. The Maven-built JARs: to run on Windows. |
