# Multi-Client Chat (Java TCP + JavaFX)

A group chat made of a central **server** and any number of **clients**. Clients connect over TCP; the server formats each message with the sender's username and the time and distributes it to everyone. Both programs have a JavaFX window. This is Mini Project 1 (Java sockets, virtual threads, JavaFX, Maven).

| Server | Client |
|---|---|
| ![Server window](docs/screenshots/server.png) | ![Client chat](docs/screenshots/client-chat.png) |

| Login | Read-only mode |
|---|---|
| ![Login](docs/screenshots/client-login.png) | ![Read-only](docs/screenshots/client-readonly.png) |

## Features

**Client**
- Login screen: enter a username to join (C1). Leaving it empty joins in **READ-ONLY MODE**: you receive messages but the input and SEND are disabled (C2).
- Send with the **SEND** button or **Enter** (Shift+Enter adds a new line) (C3).
- Type `allUsers` to get the list of active users, shown only to you (C4).
- Type `end` or `bye`, or click **LEAVE**, to disconnect (C5).
- Status label and a circle: green **Online**, grey **Offline** (C6).

**Server**
- Accepts many clients at once, each handled on its own **virtual thread** (S1).
- Formats every message as `[HH:mm:ss] username: text` and sends it to all connected clients, the sender included (S2).
- Live **ListView** of the connected usernames (S3), each on a random background color (S4).
- Activity log: `Server Started`, `Waiting for Client...`, `Welcome <user>` and more (S5).

**Technical**
- Server and client settings come from `.properties` files read at start, so they can change without recompiling (T5). The client also accepts `<ServerIPAddress> <PortNumber>` on the command line, which override the file (T7).
- The model (sockets, protocol, configuration) never imports JavaFX; the windows are thin views that listen to the model (T6).
- GridPane layouts and CSS style sheets (T2).

## Requirements

JDK 21 and Maven 3.9 or newer. JavaFX 21 is downloaded by Maven.

## Verified build and GUI checks

On Windows, the project was built with Temurin JDK 21.0.13 and Maven 3.10.3. `mvn clean verify` passed all 52 tests (30 server, 22 client), and `scripts\package.bat` generated both executable JARs in `artifacts/`. The same build and tests passed from an independently extracted copy of the final archive.

The packaged server and clients were launched and exercised on Windows, including multiple named users, read-only mode, broadcasts, `allUsers`, `bye`, `end`, and **LEAVE**. A valid screen recording is not currently included: Bandicam captured the VS Code window rather than the chat application. See [docs/demo-video-guide.md](docs/demo-video-guide.md) for the required foreground recording steps.

The source is published on [GitHub](https://github.com/aliiahmeeed999-hub/Multi-Client-Chat-Application-Using-Java-Sockets) on the `main` branch.

## Build

On Windows, `scripts\check-environment.bat` checks Java 21, `JAVA_HOME`, Maven and Git first. If an already-open IDE terminal still reports Java 22 or Maven missing, it may have inherited stale process variables; open a fresh terminal or restart the IDE. The persistent User and Machine settings point to Temurin JDK 21 and Maven 3.10.3.

```
mvn clean verify          # compiles both modules and runs the tests
scripts\package.bat       # Windows: builds both JARs and copies them to artifacts\
./scripts/package.sh      # Linux and macOS: the same
```

The JAR files are `TCPServer/target/TCPServer.jar` and `TCPClient/target/TCPClient.jar`; the packaging scripts copy them with their `.properties` files into `artifacts/`. Each module can also be built alone: `mvn -f TCPServer/pom.xml clean package`.

## Run

From the folder that holds the JARs and the `.properties` files:

```
java -jar TCPServer.jar
java -jar TCPClient.jar localhost 3000
```

From the sources (during development): `mvn -pl TCPServer javafx:run` and `mvn -pl TCPClient javafx:run`.

The server can also run without a window, which shows that the model does not depend on JavaFX: `java -jar TCPServer.jar --console`. A text client is available too: `java -cp TCPClient.jar chat.client.console.ConsoleClient localhost 3000 alice`.

## Configuration

| File | Keys | Default |
|---|---|---|
| `server.properties` | `server.host` (address to listen on), `server.port` | `0.0.0.0`, `3000` |
| `client.properties` | `server.host`, `server.port` | `localhost`, `3000` |

A settings file is looked for in the working directory, then next to the JAR, then the default inside the application is used. Command-line arguments of the client override `client.properties`.

## How it works

A one-line-per-message text protocol over TCP (UTF-8), described in [docs/protocol.md](docs/protocol.md): `JOIN`, `MSG`, `USERS`, `BYE` from the client; `WELCOME`, `READONLY`, `CHAT`, `USERS`, `ERROR`, `BYE` from the server.

The server accepts connections on one thread and starts a virtual thread per client. The model reports events through a `ServerListener` (server) or `ClientListener` (client) interface; the JavaFX classes and the console classes both implement them.

| Class diagram, server | Class diagram, client |
|---|---|
| ![Server classes](docs/uml/class-server.png) | ![Client classes](docs/uml/class-client.png) |

| Deployment | Sequence of a session |
|---|---|
| ![Deployment](docs/uml/deployment.png) | ![Sequence](docs/uml/sequence-session.png) |

## Project structure

```
pom.xml               parent POM (modules TCPServer and TCPClient)
TCPServer/            server project: chat.server.{config,model,console,view}
TCPClient/            client project: chat.client.{config,model,console,view}
docs/                 requirements, design, protocol, test plan, review notes, UML, screenshots
scripts/              packaging scripts
```

## Tests

`mvn clean verify` runs the JUnit tests: message formatting, protocol parsing, configuration, the client command parser, the client against a fake server, the server against real sockets (broadcast, `allUsers`, read-only rules, disconnections, limits, virtual threads) and a stress test with 50 clients sending 20 messages each. The manual and end-to-end checks are listed in [docs/test-plan.md](docs/test-plan.md).

## Known limitations

- Traffic is not encrypted and there are no passwords: a username is the only identity.
- Duplicate usernames are accepted (both clients are listed).
- A client that stops reading can delay the messages sent to it, because Java sockets have no write timeout.
- Usernames have 1 to 20 characters without commas or colons; chat lines are limited to 2000 characters.

## Author

Ali Lamididi
