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

Network seats use a client-generated `player_uuid`. The server creates an automated **BigMoney** backing player the first time that UUID appears on `/decide` or `/log-event` (no separate registration step).