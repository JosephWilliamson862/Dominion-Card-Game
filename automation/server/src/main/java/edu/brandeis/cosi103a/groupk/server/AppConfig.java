/** Spring configuration: Guava Jackson module and PlayerRegistry beans. */

package edu.brandeis.cosi103a.groupk.server;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.datatype.guava.GuavaModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers {@link GuavaModule} so Boot's {@code ObjectMapper} deserializes Guava types
 * (e.g. {@code ImmutableList}) in player RPC DTOs.
 */
@Configuration
public class AppConfig {

    @Bean
    public Module guavaModule() {
        return new GuavaModule();
    }

    @Bean
    public PlayerRegistry playerRegistry() {
        return new PlayerRegistry();
    }
}
