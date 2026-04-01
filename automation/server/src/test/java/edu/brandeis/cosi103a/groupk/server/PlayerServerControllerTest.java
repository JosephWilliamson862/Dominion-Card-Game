package edu.brandeis.cosi103a.groupk.server;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import edu.brandeis.cosi.atg.state.CardStacks;
import edu.brandeis.cosi103a.groupk.player.wire.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.wire.WireJson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for {@link PlayerServerController}.
 */
@WebMvcTest(PlayerServerController.class)
@Import(AppConfig.class)
public class PlayerServerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerRegistry playerRegistry;

    private static GameState minimalState() {
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of());
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        return new GameState("Test", hand, GameState.TurnPhase.ACTION, 1, 0, 1, stacks);
    }

    @BeforeEach
    public void setUp() {
        // Reset any state if needed
    }

    @Test
    public void decideReturns200AndDecisionWhenPlayerFound() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        DecisionRequest request = new DecisionRequest(minimalState(), options, null, "player-uuid-1");
        Player mockPlayer = new Player() {
            @Override
            public String getName() { return "Mock"; }
            @Override
            public Decision makeDecision(GameState state,
                                         com.google.common.collect.ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                return opts.get(0);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };
        when(playerRegistry.get("player-uuid-1")).thenReturn(Optional.of(mockPlayer));

        String body = WireJson.objectMapper().writeValueAsString(request);

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.decision").exists());
    }

    @Test
    public void decideReturns404WhenPlayerNotFound() throws Exception {
        when(playerRegistry.get(anyString())).thenReturn(Optional.empty());
        DecisionRequest request = new DecisionRequest(
                minimalState(),
                ImmutableList.of(new EndPhaseDecision(GameState.TurnPhase.ACTION)),
                null,
                "unknown-uuid");
        String body = WireJson.objectMapper().writeValueAsString(request);

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    public void decideReturns400WhenBodyInvalid() throws Exception {
        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void logEventReturns200WithEmptyBodyWhenPlayerFound() throws Exception {
        Player mockPlayer = new Player() {
            @Override
            public String getName() { return "Mock"; }
            @Override
            public Decision makeDecision(GameState state,
                                         com.google.common.collect.ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                return opts.isEmpty() ? null : opts.get(0);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.empty();
            }
        };
        when(playerRegistry.get("player-uuid-1")).thenReturn(Optional.of(mockPlayer));
        String body = WireJson.objectMapper().writeValueAsString(
                new edu.brandeis.cosi103a.groupk.player.wire.LogEventRequest(minimalState(), "event", "player-uuid-1"));

        mockMvc.perform(post("/log-event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    public void logEventReturns404WhenPlayerNotFound() throws Exception {
        when(playerRegistry.get(anyString())).thenReturn(Optional.empty());
        String body = WireJson.objectMapper().writeValueAsString(
                new edu.brandeis.cosi103a.groupk.player.wire.LogEventRequest(minimalState(), "event", "unknown-uuid"));

        mockMvc.perform(post("/log-event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }
}
