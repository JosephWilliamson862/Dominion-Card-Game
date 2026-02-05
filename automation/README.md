# Automation: The Game (ATG) – Engine

This module implements the ATG API 1.5.x Engine for Milestone 1. **JDK 24** is required to build and run (see [Java version](#java-version) below).

## Project structure

Source and tests follow the same package layout under `edu.brandeis.cosi103a.groupk`:

```
automation/
├── src/main/java/.../groupk/
│   ├── engine/          # Game engine (implements ATG API Engine)
│   │   └── ATGEngine.java
│   ├── player/          # Player implementations (console, big money)
│   │   ├── ConsolePlayer.java
│   │   └── BigMoneyPlayer.java
│   └── harness/         # Entry point to run a game
│       └── GameHarness.java   (main class)
│
└── src/test/java/.../groupk/
    ├── engine/          # Engine tests + test doubles
    │   ├── ATGEngineTest.java
    │   └── testutils/BuyingDummyPlayer.java
    ├── player/          # ConsolePlayerTest, BigMoneyPlayerTest
    └── harness/         # GameHarnessTest
```

- **engine** – Implements the game loop and rules; use `ATGEngine` with a list of `Player`s.
- **player** – Human (console) and automated (Big Money) players; add new strategies here.
- **harness** – Runs a full game; run `GameHarness` to play (e.g. `mvn exec:java` with main class set to the harness).

## Milestone 1 structure

| Story | Deliverable              | Package / location                                                                 |
| ----- | ------------------------ | ----------------------------------------------------------------------------------- |
| 1     | Game Engine + tests      | `edu.brandeis.cosi103a.groupk.engine`                                              |
| 2     | Console Player + tests   | `edu.brandeis.cosi103a.groupk.player` (ConsolePlayer, ConsolePlayerTest)           |
| 3     | Big Money Player + tests | `edu.brandeis.cosi103a.groupk.player` (BigMoneyPlayer, BigMoneyPlayerTest)         |
| 4     | Game harness + test      | `edu.brandeis.cosi103a.groupk.harness` (GameHarness, GameHarnessTest)               |

## Build and test

```bash
mvn clean verify
```

### Run the game

After building, run the harness (if `exec-maven-plugin` is configured with the harness main class):

```bash
mvn exec:java -Dexec.mainClass="edu.brandeis.cosi103a.groupk.harness.GameHarness"
```

Otherwise run that class from your IDE or with `java -cp ... edu.brandeis.cosi103a.groupk.harness.GameHarness`.

## Java version

This project is built and run with **JDK 24**. The `pom.xml` sets `maven.compiler.source` and `maven.compiler.target` to 24, and the ATG API dependency may require a JDK that supports the same class file version.

- **Recommended:** Install and use JDK 24 for `mvn clean verify` and for running `GameHarness`.
- If you see `class file has wrong version 68.0, should be 61.0` (or similar), your `JAVA_HOME` or active JDK is older than 24; switch to JDK 24 and try again.

## Engine usage

```java
List<Player> players = List.of(new MyPlayer("A"), new MyPlayer("B"));
Engine engine = new ATGEngine(players);
GameResult result = engine.play();
```

See `edu.brandeis.cosi103a.groupk.engine.ATGEngine` and the [ATG API 1.5.2 Javadoc](https://atgapi.blob.core.windows.net/$web/1.5.2/index.html).
