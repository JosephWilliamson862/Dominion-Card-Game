# group-k

Shiqi Min (call me Min) - shiqimin@brandeis.edu
Alicia Wexler - aliciawexler@brandeis.edu
Japheth (japhy) Theobald - japhy@brandeis.edu
Joey Williamson - williamsonj@brandeis.edu
Griffith Werwa - griffithwerwa@brandeis.edu

## Player server (Milestone 2)

The player server hosts backing players (human/robot) and is used when you run the game with **network** players. Start the server first, then run the harness.

**There are 3 ways to start the player server:**

- **Maven:** `mvn spring-boot:run -Dspring-boot.run.mainClass=edu.brandeis.cosi103a.groupk.server.App`
- **Fat JAR:** `mvn package` then `java -jar target/automation-1.0-SNAPSHOT-server.jar`
- **IDE:** Run the main class `edu.brandeis.cosi103a.groupk.server.App` and keep the terminal open. This will keep the server running in the background.

For development, use the IDE method.

The server listens on **http://localhost:8080** by default. For human network players, input is read in the server process (the server’s terminal).