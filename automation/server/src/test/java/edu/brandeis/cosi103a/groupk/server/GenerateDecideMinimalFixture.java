package edu.brandeis.cosi103a.groupk.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.guava.GuavaModule;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import edu.brandeis.cosi103a.groupk.player.DecisionRequest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Writes {@code decide-minimal.json} using the same {@link ObjectMapper} setup as
 * {@link edu.brandeis.cosi103a.groupk.player.HttpPlayerServerConnection} and the same request shape as
 * {@link PlayerServerControllerTest#decideReturns200AndDecisionWhenPlayerFound()}.
 */
public final class GenerateDecideMinimalFixture {

    private static final UUID REGISTERED_PLAYER_UUID =
            UUID.fromString("550e8400-e29b-41d4-a716-446655440001");

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args.length > 0 ? args[0] : "scripts/fixtures/decide-minimal.json");
        Files.createDirectories(out.getParent());

        ObjectMapper mapper = new ObjectMapper().registerModule(new GuavaModule());
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of());
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        GameState state = new GameState("Test", hand, GameState.TurnPhase.ACTION, 1, 0, 1, stacks);
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        DecisionRequest request =
                new DecisionRequest(state, options, null, REGISTERED_PLAYER_UUID.toString());
        mapper.writerWithDefaultPrettyPrinter().writeValue(out.toFile(), request);
        System.out.println("Wrote " + out.toAbsolutePath());
    }

    private GenerateDecideMinimalFixture() {}
}
