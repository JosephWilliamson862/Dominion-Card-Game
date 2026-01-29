# Dominion MVP Architecture

**Console-Based Minimum Viable Product**  
COSI-103a Group Project

---

## MVP Scope

### What's Included:

✓ Console interface for 2-4 human players

✓ Core game loop (Action → Buy → Cleanup phases)

✓ Basic treasure and victory cards

✓ 10 simple kingdom cards (Village, Smithy, Market, Workshop, etc.)

✓ Immutable game state

✓ Basic zone management (deck, hand, discard, in-play)

### What's Excluded (For Later):

✗ AI players

✗ GUI

✗ Event logging system

✗ Complex attack/reaction cards (save for Sprint 3+)

✗ Game save/load

✗ Expansions

---

## Core Design Principles

**1. Immutability:** All game state is immutable. Use Java records.

**2. Simple Zone Management:** Cards have locations but no complex tracking (CardInstance with UUID only if needed).

**3. Separation of Concerns:** Game logic separate from console I/O.

**4. Incremental Development:** Start with basic cards, add complexity in later sprints.

---

## Simplified Project Structure

Focus on essential packages only:

```
dominion/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── dominion/
│   │           ├── model/                 # Game state models
│   │           │   ├── Card.java
│   │           │   ├── CardType.java      # Enum: ACTION, TREASURE, VICTORY
│   │           │   ├── PlayerState.java
│   │           │   ├── GameState.java
│   │           │   ├── Supply.java
│   │           │   └── Phase.java         # Enum: ACTION, BUY, CLEANUP
│   │           │
│   │           ├── cards/                 # Card implementations
│   │           │   ├── CardEffect.java
│   │           │   ├── CardCatalog.java   # Registry of all cards
│   │           │   ├── Copper.java
│   │           │   ├── Silver.java
│   │           │   ├── Gold.java
│   │           │   ├── Estate.java
│   │           │   ├── Duchy.java
│   │           │   ├── Province.java
│   │           │   ├── Village.java       # +1 Card, +2 Actions
│   │           │   ├── Smithy.java        # +3 Cards
│   │           │   ├── Market.java        # +1 Card, +1 Action, +1 Buy, +1 Coin
│   │           │   ├── Cellar.java        # Discard any, +1 Card per discard
│   │           │   ├── Workshop.java      # Gain card costing up to 4
│   │           │   └── ...                # Add more as needed
│   │           │
│   │           ├── engine/                # Game logic
│   │           │   ├── GameEngine.java    # Main game orchestrator
│   │           │   ├── TurnManager.java   # Handles turn phases
│   │           │   ├── CardPlayer.java    # Executes card effects
│   │           │   └── ScoreCalculator.java
│   │           │
│   │           ├── console/               # Console interface
│   │           │   ├── ConsoleUI.java     # Main UI coordinator
│   │           │   ├── InputHandler.java  # Read player input
│   │           │   ├── GameDisplay.java   # Display game state
│   │           │   └── Formatter.java     # Pretty print cards/state
│   │           │
│   │           ├── utils/
│   │           │   └── DeckShuffler.java  # Shuffle cards
│   │           │
│   │           └── Main.java              # Entry point
│   │
│   └── test/
│       └── java/
│           └── dominion/
│               ├── model/
│               │   └── GameStateTest.java
│               ├── cards/
│               │   └── CardEffectTest.java
│               └── engine/
│                   └── GameEngineTest.java
│
├── pom.xml
├── .gitignore
├── README.md
└── docs/
```

---

## Key Simplifications

### 1. No Player Interface

All players are human. ConsoleUI directly prompts for decisions. No need for Player abstraction, AI, or PlayerFactory.

### 2. No Decision Classes

ConsoleUI can directly ask "Which card to play?" and get an integer index. No need for Decision sealed interfaces.

### 3. Simple Card Effects

CardEffect.execute() returns GameState directly (not EffectResult). Start with cards that don't need decisions (Smithy, Village, Market). Add decision-based cards (Cellar, Workshop) in Sprint 2.

### 4. No Event Logging

Keep it simple for MVP. Add event logging later if needed for debugging.

### 5. Basic Zone Tracking

PlayerState has separate List<Card> for deck, hand, discard, inPlay. No CardInstance UUIDs needed initially—cards are fungible.

### 6. Merged Packages

'core' becomes 'model'. No separate 'decisions', 'events', 'persistence', 'exceptions' packages.

---

## Core Interfaces (Simplified)

### GameState Record

```java
public record GameState(
    List<PlayerState> players,
    Supply supply,
    int currentPlayerIndex,
    Phase currentPhase,
    int turnNumber
) {}
```

### PlayerState Record

```java
public record PlayerState(
    String name,
    List<Card> deck,
    List<Card> hand,
    List<Card> discard,
    List<Card> inPlay,         // Cards played this turn
    int actions,
    int buys,
    int coins
) {}
```

### Card Record

```java
public record Card(
    String name,
    CardType type,
    int cost,
    int victoryPoints,         // For victory cards
    int treasureValue,         // For treasure cards
    CardEffect effect          // Null for basic treasures/victory
) {}
```

### CardEffect Interface

```java
public interface CardEffect {
    /**
     * Execute this card's effect
     * @param state Current game state
     * @param playerIndex Player who played the card
     * @param ui Console UI (for prompting decisions if needed)
     * @return New game state after effect
     */
    GameState execute(GameState state, int playerIndex, ConsoleUI ui);
}
```

---

## Example Card Implementations

### Smithy (+3 Cards)

```java
public class Smithy implements CardEffect {
    @Override
    public GameState execute(GameState state, int playerIndex, ConsoleUI ui) {
        GameState newState = state;
        for (int i = 0; i < 3; i++) {
            newState = drawCard(newState, playerIndex);
        }
        return newState;
    }
}
```

### Village (+1 Card, +2 Actions)

```java
public class Village implements CardEffect {
    @Override
    public GameState execute(GameState state, int playerIndex, ConsoleUI ui) {
        // Draw 1 card
        GameState newState = drawCard(state, playerIndex);
        
        // Add 2 actions
        PlayerState player = newState.players().get(playerIndex);
        PlayerState updatedPlayer = new PlayerState(
            player.name(),
            player.deck(),
            player.hand(),
            player.discard(),
            player.inPlay(),
            player.actions() + 2,  // +2 actions
            player.buys(),
            player.coins()
        );
        
        return updatePlayer(newState, playerIndex, updatedPlayer);
    }
}
```

### Cellar (Discard any, draw same amount)

```java
public class Cellar implements CardEffect {
    @Override
    public GameState execute(GameState state, int playerIndex, ConsoleUI ui) {
        // +1 Action
        GameState newState = addActions(state, playerIndex, 1);
        
        // Ask player which cards to discard
        List<Card> toDiscard = ui.promptDiscardCards(
            newState.players().get(playerIndex)
        );
        
        // Discard them
        newState = discardCards(newState, playerIndex, toDiscard);
        
        // Draw same number
        for (int i = 0; i < toDiscard.size(); i++) {
            newState = drawCard(newState, playerIndex);
        }
        
        return newState;
    }
}
```

---

## MVP Sprint Plan

### Sprint 1: Core Game Loop

**Team Member 1:** Model package (GameState, PlayerState, Card, Supply)

**Team Member 2:** Basic cards (Copper, Silver, Gold, Estate, Duchy, Province)

**Team Member 3:** GameEngine + TurnManager (basic turn flow without card effects)

**Team Member 4:** ConsoleUI (display state, basic input)

**Goal:** Play a game with only treasure and victory cards (no kingdom cards). Buy Phase works, game ends correctly, score is calculated.

### Sprint 2: Simple Kingdom Cards

**Team Member 1:** Smithy, Village

**Team Member 2:** Market, Laboratory

**Team Member 3:** CardPlayer (executes card effects), integrate with TurnManager

**Team Member 4:** Improve ConsoleUI formatting, add card selection menus

**Goal:** Play full game with 4 simple kingdom cards that don't require decisions.

### Sprint 3: Decision-Based Cards

**Team Member 1:** Cellar (discard cards)

**Team Member 2:** Workshop (gain card costing up to 4)

**Team Member 3:** Remodel (trash + gain)

**Team Member 4:** Add UI prompts for card selection, discard, gain

**Goal:** Full game with 10 kingdom cards including decision-based cards.

### Sprint 4+: Polish and Advanced Cards

Add attack cards (Militia), reaction cards (Moat), or other complex cards as time permits. Focus on polish, bug fixes, and comprehensive testing.

---

## Key Recommendations

### 1. Start Even Simpler

Sprint 1: Get a working game with ONLY treasures and victory cards. No kingdom cards at all. This validates your core loop.

### 2. Use Java Records

GameState, PlayerState, Card should all be records. Immutability is free and makes testing easier.

### 3. Helper Methods in GameEngine

Create helper methods like drawCard(), discardCards(), gainCard(), etc. Cards use these helpers to modify state cleanly.

### 4. Test Incrementally

Write tests for each card. Run actual console games frequently to catch issues early.

### 5. Defer Complexity

Don't implement attack/reaction cards until Sprint 4+. Focus on getting the basic game working first.

---

## Conclusion

This simplified MVP architecture removes all unnecessary complexity. You have just 4 main packages (model, cards, engine, console) and can build a playable Dominion game in 3 sprints.

The key is incremental development: get treasure/victory cards working first, then add simple kingdom cards, then add decision-based cards. By Sprint 3, you'll have a complete, playable game.

**Focus on making it work, then make it good!**
