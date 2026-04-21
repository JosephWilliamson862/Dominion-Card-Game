package edu.brandeis.cosi103a.groupk.player;

import com.google.common.collect.ImmutableList;
import org.junit.Test;

import edu.brandeis.cosi.atg.cards.Card;
import edu.brandeis.cosi.atg.decisions.BuyDecision;
import edu.brandeis.cosi.atg.decisions.ChooseEffectDecision;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.DiscardCardDecision;

import static org.junit.Assert.assertSame;

public class IPOspamTest {

    @Test
    public void discardChooserPrefersWantToDiscardOverBitcoin() {
        IPOspam player = new IPOspam("Bot");
        Card framework = new Card(Card.Type.FRAMEWORK, 1);
        Card bitcoin = new Card(Card.Type.BITCOIN, 2);

        ImmutableList<Decision> options = ImmutableList.of(
                new DiscardCardDecision(bitcoin),
                new DiscardCardDecision(framework));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(1), chosen);
    }

    @Test
    public void chooseEffectPrefersRansomwareDiscardTwo() {
        IPOspam player = new IPOspam("Bot");
        ChooseEffectDecision discardTwo = new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_DISCARD_TWO);
        ChooseEffectDecision gainBug = new ChooseEffectDecision(ChooseEffectDecision.Effect.RANSOMWARE_GAIN_BUG);

        ImmutableList<Decision> options = ImmutableList.of(discardTwo, gainBug);

        Decision chosen = player.makeDecision(null, options);

        assertSame(discardTwo, chosen);
    }

    @Test
    public void buyChooserPrefersIpoOverEthereum() {
        IPOspam player = new IPOspam("Bot");
        ImmutableList<Decision> options = ImmutableList.of(
                new BuyDecision(Card.Type.IPO),
                new BuyDecision(Card.Type.ETHEREUM),
                new BuyDecision(Card.Type.FRAMEWORK));

        Decision chosen = player.makeDecision(null, options);

        assertSame(options.get(2), chosen);
    }
}
