# Blog post outline (optional deliverable)

Title idea: *A multi-client chat with Java sockets, virtual threads and JavaFX*

1. **The goal.** A group chat: one TCP server, many JavaFX clients, read-only mode, an `allUsers` command.
2. **Architecture.** Two Maven modules; model, config and view packages; the listener interfaces that keep JavaFX out of the model.
3. **The protocol.** One UTF-8 line per message; the six server words and four client words; why `MSG USERS` is only text.
4. **Virtual threads.** `Executors.newVirtualThreadPerTaskExecutor`, one handler per client, and how the test checks `isVirtual()`.
5. **JavaFX and threads.** Events arrive on network threads; `Platform.runLater`; the connection attempt and the writes kept off the UI thread.
6. **Configuration without recompiling.** `.properties` files next to the JAR, command-line override, why the entry classes do not extend `Application`.
7. **Problems met.** Chat lines logged with two time stamps; a username with a comma breaking the user list; an endless line exhausting memory; the blocked UI when the server stops answering.
8. **Testing.** JUnit with real sockets, a fake server for the client, a 50-client stress test, and driving the real windows with a test program.
9. **Limits and next steps.** No encryption, duplicate names, slow readers.
