package edu.brandeis.cosi103a.groupk.engine;

import edu.brandeis.cosi.atg.cards.Card;

import java.util.List;

/**
 * Shared victory-point calculation logic used by engine components.
 */
final class VictoryPointCalculator {

    private VictoryPointCalculator() {
        // Utility class.
    }

    static int computeOwnedCardVp(List<Card> allCards) {
        int score = 0;
        for (Card card : allCards) {
            if (card.type().category() == Card.Type.Category.VICTORY) {
                score += card.type().value();
                System.out.println("Adding " + card.type().value() + " VP for " + card.type());
            }
        }
        return score;
    }
}
