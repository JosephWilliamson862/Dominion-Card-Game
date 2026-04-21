package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import org.junit.Test;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.DiscardCardDecision;
import edu.brandeis.cosi.atg.decisions.PlayCardDecision;

import static org.junit.Assert.assertSame;

public class AutomatedPlayerv3Test {

    @Test
    public void discardChooserPrefersWantToDiscardOverBitcoin() {
        AutomatedPlayerv3 player = new AutomatedPlayerv3("Bot");
        Card framework = new Card(Card.Type.FRAMEWORK, 1);
        Card bitcoin = new Card(Card.Type.BITCOIN, 2);

        ImmutableList<Decision> options = ImmutableList.of(
                new DiscardCardDecision(bitcoin),
            new DiscardCardDecision(framework));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(1), chosen);
    }

    @Test
    public void playChooserPrefersCodeReviewBeforeRansomware() {
        AutomatedPlayerv3 player = new AutomatedPlayerv3("Bot");
        Card ransomware = new Card(Card.Type.RANSOMWARE, 1);
        Card codeReview = new Card(Card.Type.CODE_REVIEW, 2);

        ImmutableList<Decision> options = ImmutableList.of(
                new PlayCardDecision(ransomware),
                new PlayCardDecision(codeReview));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(1), chosen);
    }

    @Test
    public void chooseEffectPrefersRansomwareDiscardTwo() {
        AutomatedPlayerv3 player = new AutomatedPlayerv3("Bot");
        ChooseEffectDecision discardTwo = new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_DISCARD_TWO);
        ChooseEffectDecision gainBug = new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_GAIN_BUG);

        ImmutableList<Decision> options = ImmutableList.of(discardTwo, gainBug);

        Decision chosen = player.makeDecision(null, options);

        assertSame(discardTwo, chosen);
    }

    @Test
    public void buyChooserPrefersFrameworkWhenAvailable() {
        AutomatedPlayerv3 player = new AutomatedPlayerv3("Bot");
        ImmutableList<Decision> options = ImmutableList.of(
                new BuyDecision(Card.Type.FRAMEWORK),
                new BuyDecision(Card.Type.ETHEREUM),
                new BuyDecision(Card.Type.CODE_REVIEW));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(0), chosen);
    }
}
