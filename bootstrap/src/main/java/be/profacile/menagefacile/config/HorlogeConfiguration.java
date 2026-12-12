package be.profacile.menagefacile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class HorlogeConfiguration {
    @Bean
    Clock horloge() {
        return Clock.systemDefaultZone();
    }
}
