# Protocol – Mini Project 1

Transport: one TCP connection per client. Text is UTF-8. Every message is **one line** ending with `\n`.
A line is `COMMAND` or `COMMAND argument`: the command is everything before the first space, the argument is the rest of the line.

## Client -> Server

| Line | Meaning |
|---|---|
| `JOIN <username>` | First line of every session. A username makes the client a full user (C1). |
| `JOIN` | No username: the client is registered as read-only (C2). |
| `MSG <text>` | Chat message. Refused with `ERROR` for read-only clients. |
| `USERS` | Ask for the list of active users (C4). Answered to the sender only. |
| `BYE` | Disconnect (C5). The client sends it after the user types `end`, `bye` or clicks LEAVE. |

The words typed by the user are mapped on the client side: `allUsers` -> `USERS`, `end` or `bye` -> `BYE` (case-insensitive, trimmed). Everything else is sent as `MSG <text>`.

## Server -> Client

| Line | Meaning |
|---|---|
| `WELCOME <username>` | Join accepted, full user. |
| `READONLY` | Join accepted, read-only mode. |
| `CHAT [HH:mm:ss] <username>: <text>` | A message, already formatted by the server (S2). Sent to every connected client, the sender and read-only clients included (A1, I2). |
| `USERS <name1>,<name2>,...` | Answer to `USERS`. Read-only clients are not listed (A3). Empty list: `USERS`. |
| `ERROR <text>` | A request was refused (read-only client sending, unknown command, bad first line). |
| `BYE` | The server acknowledges a `BYE` and closes the connection. |

Time format: `HH:mm:ss`, server local time.

## One session

```
client  JOIN alice            server  WELCOME alice
client  MSG hi everyone       server  CHAT [14:02:11] alice: hi everyone      (to all clients)
client  USERS                 server  USERS alice,bob                          (to alice only)
client  BYE                   server  BYE                                      (connection closed)
```

Read-only client:

```
client  JOIN                  server  READONLY
client  MSG hello             server  ERROR Read-only mode: you cannot send messages.
```

## Special cases

- **Read-only clients** receive every `CHAT` line but cannot send messages or ask for `USERS` (A9). The server enforces this even though the client UI also disables the input.
- **Abrupt disconnect:** when the stream ends or a read fails, the server treats it as a `BYE`: the client is removed and the leave event is reported.
- **Wrong first line:** anything other than `JOIN` as the first line gets `ERROR` and the connection is closed.
- **Unknown command:** answered with `ERROR Unknown command.`; the session continues.
- **Line breaks in chat text:** a message cannot contain a line break. The client replaces line breaks with a space before sending.
- **Protocol words inside chat text:** the server reads the command only from the first word of a line, and chat text always follows `MSG `. A user who types `USERS` as part of a message, or `MSG USERS`, only produces a chat message containing that text.
- **Duplicate usernames:** not handled (A5); both clients are accepted.

## Limits

- **Username:** 1 to 20 characters, without commas, colons or control characters. A bad username is refused with `ERROR Invalid username: ...` and the connection is closed. An empty username is not an error: it means read-only mode.
- **Line length:** at most 2000 characters. A longer line gets `ERROR Line too long.` and the connection is closed. The client refuses to send chat messages longer than 1000 characters.
- **Handshake:** a connection must send `JOIN` within 10 seconds, otherwise it gets `ERROR No JOIN received in time.` and is closed.
- **Line endings:** `\n`, or `\r\n` (the carriage return is dropped).
