## Player Server

The player server hosts backing players (human or robot) over HTTP. Start it before running the harness with **network** players.

---

### Starting the server

**From the repo root (recommended during development):**

```bash
mvn -pl server spring-boot:run
```

**Fat JAR (after `mvn package`):**

```bash
java -jar server/target/server-1.0-SNAPSHOT.jar
```

**IDE:** 

Run `edu.brandeis.cosi103a.groupk.server.App` as a Java application and keep the terminal open.

The server listens on **[http://localhost:8080](http://localhost:8080)** by default.

---

### Using with the harness

1. Start the server (any method above).
2. In a separate terminal, run `GameHarness`:
```bash
mvn -pl automation exec:java -Dexec.mainClass=edu.brandeis.cosi103a.groupk.harness.GameHarness
```
3. When prompted for a player type, choose `n (network)`.
4. Choose `h (human)` or `r (robot)` as the backing player on the server.
- **Human:** decisions are prompted in the **server's terminal** — watch and type there.
- **Robot:** the server plays automatically (BigMoneyPlayer); no input needed.

---

### HTTP API


| Method | Path                 | Description                                                                 |
| ------ | -------------------- | --------------------------------------------------------------------------- |
| `POST` | `/players?type=robot | human&name=`                                                                |
| `GET`  | `/players`           | List all registered players                                                 |
| `POST` | `/decide`            | Ask the backing player for a decision (called by the harness automatically) |
| `POST` | `/log-event`         | Notify the backing player of a game event (no-op for most player types)     |


#### Example: add a robot player manually

```bash
curl -s -X POST "http://localhost:8080/players?type=robot&name=MyBot" | jq .
# { "player_uuid": "a1b2c3...", "name": "MyBot" }
```

---

### Changing the port

Add to `server/src/main/resources/application.properties` (create it if it doesn't exist):

```
server.port=9090
```

Then point the harness at the new port by editing `PlayerServerClient.defaultBaseUrl()` in the `automation` module.