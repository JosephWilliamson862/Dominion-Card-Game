package edu.brandeis.cosi103a.groupk.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import edu.brandeis.cosi.atg.decisions.Decision;
import edu.brandeis.cosi.atg.decisions.EndPhaseDecision;
import edu.brandeis.cosi.atg.event.EndTurnEvent;
import edu.brandeis.cosi.atg.event.Event;
import edu.brandeis.cosi.atg.event.GameObserver;
import edu.brandeis.cosi.atg.player.Player;
import edu.brandeis.cosi.atg.state.GameState;
import edu.brandeis.cosi.atg.state.Hand;
import edu.brandeis.cosi.atg.state.CardStacks;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.brandeis.cosi103a.groupk.player.DecisionRequest;
import edu.brandeis.cosi103a.groupk.player.DecisionResponse;
import edu.brandeis.cosi103a.groupk.player.LogEventRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for {@link PlayerServerController}.
 */
@WebMvcTest(PlayerServerController.class)
@Import(AppConfig.class)
public class PlayerServerControllerTest {

    private static final UUID REGISTERED_PLAYER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID UNKNOWN_PLAYER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440099");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PlayerRegistry playerRegistry;

    private static final class CapturingPlayer implements Player {
        private final Decision decision;
        private final AtomicReference<Optional<Event>> lastReason = new AtomicReference<>();

        private CapturingPlayer(Decision decision) {
            this.decision = decision;
        }

        @Override
        public String getName() {
            return "Capturing";
        }

        @Override
        public Decision makeDecision(GameState state,
                                     com.google.common.collect.ImmutableList<Decision> opts,
                                     Optional<Event> reason) {
            lastReason.set(reason);
            return decision;
        }

        @Override
        public Optional<GameObserver> getObserver() {
            return Optional.empty();
        }
    }

    private static GameState minimalState() {
        Hand hand = new Hand(ImmutableList.of(), ImmutableList.of());
        CardStacks stacks = new CardStacks(ImmutableMap.of());
        return new GameState("Test", hand, GameState.TurnPhase.ACTION, 1, 0, 1, stacks);
    }

    @Test
    public void decideReturns200AndDecisionWhenPlayerFound() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        DecisionRequest request = new DecisionRequest(
                minimalState(), options, null, REGISTERED_PLAYER_UUID.toString());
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
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(mockPlayer);

        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.decision").exists());
    }

    @Test
    public void decideReturns200WhenPlayerLazyRegistered() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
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
        when(playerRegistry.getOrCreateRobot(UNKNOWN_PLAYER_UUID)).thenReturn(mockPlayer);
        DecisionRequest request = new DecisionRequest(
                minimalState(), options, null, UNKNOWN_PLAYER_UUID.toString());
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.decision").exists());
    }

    @Test
    public void decideForwardsNonNullReasonToBackingPlayer() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        CapturingPlayer player = new CapturingPlayer(decision);
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(player);

        String body = objectMapper.writeValueAsString(
                new DecisionRequest(minimalState(), options, new EndTurnEvent(), REGISTERED_PLAYER_UUID.toString()));

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        assertNotNull(player.lastReason.get());
        assertTrue(player.lastReason.get().isPresent());
        assertInstanceOf(EndTurnEvent.class, player.lastReason.get().get());
    }

    @Test
    public void decideTreatsNullReasonAsEmptyOptional() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        CapturingPlayer player = new CapturingPlayer(decision);
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(player);

        String body = objectMapper.writeValueAsString(
                new DecisionRequest(minimalState(), options, null, REGISTERED_PLAYER_UUID.toString()));

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        assertNotNull(player.lastReason.get());
        assertFalse(player.lastReason.get().isPresent());
    }

    @Test
    public void decideTreatsOmittedReasonAsEmptyOptional() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        CapturingPlayer player = new CapturingPlayer(decision);
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(player);

        JsonNode bodyJson = objectMapper.valueToTree(
                new DecisionRequest(minimalState(), options, null, REGISTERED_PLAYER_UUID.toString()));
        ((com.fasterxml.jackson.databind.node.ObjectNode) bodyJson).remove("reason");

        mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bodyJson)))
                .andExpect(status().isOk());

        assertNotNull(player.lastReason.get());
        assertFalse(player.lastReason.get().isPresent());
    }

    @Test
    public void decideJsonRoundTripMatchesPublicContract() throws Exception {
        EndPhaseDecision decision = new EndPhaseDecision(GameState.TurnPhase.ACTION);
        ImmutableList<Decision> options = ImmutableList.of(decision);
        CapturingPlayer player = new CapturingPlayer(decision);
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(player);

        String requestBody = objectMapper.writeValueAsString(
                new DecisionRequest(minimalState(), options, new EndTurnEvent(), REGISTERED_PLAYER_UUID.toString()));
        DecisionRequest decodedRequest = objectMapper.readValue(requestBody, DecisionRequest.class);
        assertNotNull(decodedRequest.getReason());

        MvcResult result = mockMvc.perform(post("/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.decision").exists())
                .andReturn();

        DecisionResponse decodedResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                DecisionResponse.class);
        assertNotNull(decodedResponse.getDecision());
        assertInstanceOf(EndPhaseDecision.class, decodedResponse.getDecision());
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
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(mockPlayer);
        String body = objectMapper.writeValueAsString(
                new LogEventRequest(minimalState(), new EndTurnEvent(), REGISTERED_PLAYER_UUID.toString()));

        mockMvc.perform(post("/log-event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    public void logEventReturns200WhenPlayerLazyRegistered() throws Exception {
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
        when(playerRegistry.getOrCreateRobot(UNKNOWN_PLAYER_UUID)).thenReturn(mockPlayer);
        String body = objectMapper.writeValueAsString(
                new LogEventRequest(minimalState(), new EndTurnEvent(), UNKNOWN_PLAYER_UUID.toString()));

        mockMvc.perform(post("/log-event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    public void logEventForwardsToBackingPlayerObserver() throws Exception {
        AtomicReference<Event> notified = new AtomicReference<>();
        EndTurnEvent sent = new EndTurnEvent();
        Player mockPlayer = new Player() {
            @Override
            public String getName() {
                return "Mock";
            }

            @Override
            public Decision makeDecision(GameState state,
                                         com.google.common.collect.ImmutableList<Decision> opts,
                                         Optional<Event> reason) {
                return opts.isEmpty() ? null : opts.get(0);
            }

            @Override
            public Optional<GameObserver> getObserver() {
                return Optional.of(new GameObserver() {
                    @Override
                    public void notifyEvent(GameState state, Event event) {
                        notified.set(event);
                    }
                });
            }
        };
        when(playerRegistry.getOrCreateRobot(REGISTERED_PLAYER_UUID)).thenReturn(mockPlayer);
        String body = objectMapper.writeValueAsString(
                new LogEventRequest(minimalState(), sent, REGISTERED_PLAYER_UUID.toString()));

        mockMvc.perform(post("/log-event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        assertNotNull(notified.get());
        assertEquals(sent, notified.get());
    }
}
