# group-k

Shiqi Min (call me Min) - shiqimin@brandeis.edu

Alicia Wexler - aliciawexler@brandeis.edu

Japheth (japhy) Theobald - japhy@brandeis.edu

Joey Williamson - williamsonj@brandeis.edu

Griffith Werwa - griffithwerwa@brandeis.edu

### Starting the server

**From the repo root:**

```bash
mvn -pl automation/server spring-boot:run
```

**Fat JAR (after `mvn package`):**

```bash
java -jar automation/server/target/server-1.0-SNAPSHOT.jar
```

**IDE:** 

Run `edu.brandeis.cosi103a.groupk.server.App` as a Java application and keep the terminal open.

The server listens on **[http://localhost:8080](http://localhost:8080)** by default.

### Using with the harness

1. Start the server (any method above).
2. In a separate terminal, run `GameHarness`:
```bash
mvn -pl automation/core exec:java -Dexec.mainClass=edu.brandeis.cosi103a.groupk.harness.GameHarness
```
3. When prompted for a player type, choose `n (network)`.

Network seats use a client-generated `player_uuid`. The server creates an automated **IPO9000** backing player the first time that UUID appears on `/decide` or `/log-event` (no separate registration step).

### Rating automated players

Run `PlayerRatingHarness` to compare two automated players over many games:

```bash
mvn -pl automation/core exec:java -Dexec.mainClass=edu.brandeis.cosi103a.groupk.harness.PlayerRatingHarness
```

The harness prompts for two player types, runs 5,000 games with each player going first, and reports win percentages.

### Player Server HTTP Contract

Payloads use atg-api 2.5.3 JSON/Jackson subtype data for `GameState`, `Decision`, and `Event`.

`POST /decide`

- Request JSON fields: `state` (`GameState`, required), `options` (array of `Decision`, required), `player_uuid` (UUID string, required), and `reason` (`Event`, optional; may be omitted or `null`).
- Response `200`: JSON body `{ "decision": ... }`, where `decision` is the selected ATG `Decision`.
- Response `400`: missing `state`, `options`, or valid `player_uuid`, or malformed JSON.
- Response `500`: the backing player threw while choosing a decision.

`POST /log-event`

- Request JSON fields: `state` (`GameState`, required), `event` (`Event`, required), and `player_uuid` (UUID string, required).
- Response `200`: empty body after the event is forwarded to the backing player's observer, when present.
- Response `400`: missing `state`, `event`, or valid `player_uuid`, or malformed JSON.
- Response `500`: the backing player observer threw while handling the event.