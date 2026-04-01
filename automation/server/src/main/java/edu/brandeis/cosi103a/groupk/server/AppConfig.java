/** Spring configuration that registers the shared WireJson ObjectMapper and PlayerRegistry as beans. */

package edu.brandeis.cosi103a.groupk.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import edu.brandeis.cosi103a.groupk.player.wire.WireJson;

/**
 * Uses the shared WireJson ObjectMapper (Guava module + Decision polymorphic handling)
 * so the server can deserialize DecisionRequest/DecisionResponse correctly.
 */
@Configuration
public class AppConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return WireJson.objectMapper();
    }

    @Bean
    public PlayerRegistry playerRegistry() {
        return new PlayerRegistry();
    }
}
