/*
 * Scoring and game result building for ATG.
 */
package edu.brandeis.cosi103a.groupk.engine;

import com.google.common.collect.ImmutableList;
import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameResult;
import edu.brandeis.cosi.atg.state.PlayerResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Computes each player's score and assembles the final {@link GameResult}.
 */
final class Scorer {

    /**
     * Builds a {@link GameResult} with one {@link PlayerResult} per player,
     * sorted by score descending.
     *
     * @param players      the list of players (for names)
     * @param playerStates the corresponding player states (for card totals)
     * @return the game result
     */
    GameResult buildGameResult(List<Player> players, List<PlayerState> playerStates) {
        List<PlayerResult> results = new ArrayList<>();
        for (int p = 0; p < players.size(); p++) {
            List<Card> allCards = playerStates.get(p).getAllCards();
            int score = getScore(allCards);
            results.add(new PlayerResult(
                    players.get(p).getName(),
                    score,
                    ImmutableList.copyOf(allCards)
            ));
        }
        results.sort((a, b) -> Integer.compare(b.score(), a.score()));
        return new GameResult(ImmutableList.copyOf(results));
    }

    /**
     * Computes the score for a collection of cards.
     * Only victory-category cards contribute to the score.
     */
    private int getScore(List<Card> allCards) {
        int score = 0;
        for (Card c : allCards) {
            if (c.type().category() == Card.Type.Category.VICTORY) {
                score += c.type().value();
            }
        }
        return score;
    }
}
