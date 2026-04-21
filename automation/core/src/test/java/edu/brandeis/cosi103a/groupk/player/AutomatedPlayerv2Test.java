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

public class AutomatedPlayerv2Test {

    @Test
    public void discardChooserPrefersWantToDiscardOverBitcoin() {
        AutomatedPlayerv2 player = new AutomatedPlayerv2("Bot");
        Card framework = new Card(Card.Type.FRAMEWORK, 1);
        Card bitcoin = new Card(Card.Type.BITCOIN, 2);

        ImmutableList<Decision> options = ImmutableList.of(
                new DiscardCardDecision(bitcoin),
                new DiscardCardDecision(framework));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(1), chosen);
    }

    @Test
    public void discardChooserNeverChoosesBitcoinWhenWantToDiscardExistsLater() {
        AutomatedPlayerv2 player = new AutomatedPlayerv2("Bot");
        Card bitcoin = new Card(Card.Type.BITCOIN, 1);
        Card bug = new Card(Card.Type.BUG, 2);

        ImmutableList<Decision> options = ImmutableList.of(
                new DiscardCardDecision(bitcoin),
                new DiscardCardDecision(bug));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(1), chosen);
    }

    @Test
    public void chooseEffectPrefersRansomwareDiscardTwo() {
        AutomatedPlayerv2 player = new AutomatedPlayerv2("Bot");
        ChooseEffectDecision discardTwo = new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_DISCARD_TWO);
        ChooseEffectDecision gainBug = new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_GAIN_BUG);

        ImmutableList<Decision> options = ImmutableList.of(discardTwo, gainBug);

        Decision chosen = player.makeDecision(null, options);

        assertSame(discardTwo, chosen);
    }

    @Test
    public void playChooserPrefersCodeReview() {
        AutomatedPlayerv2 player = new AutomatedPlayerv2("Bot");
        Card codeReview = new Card(Card.Type.CODE_REVIEW, 1);
        Card evergreen = new Card(Card.Type.EVERGREEN_TEST, 2);

        ImmutableList<Decision> options = ImmutableList.of(
                new PlayCardDecision(evergreen),
                new PlayCardDecision(codeReview));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(1), chosen);
    }

    @Test
    public void buyChooserPrefersEthereumOverRansomware() {
        AutomatedPlayerv2 player = new AutomatedPlayerv2("Bot");
        ImmutableList<Decision> options = ImmutableList.of(
                new BuyDecision(Card.Type.ETHEREUM),
                new BuyDecision(Card.Type.RANSOMWARE),
                new BuyDecision(Card.Type.CODE_REVIEW));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(0), chosen);
    }
}
