package be.profacile.menagefacile.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class HorlogeConfiguration {
    @Bean
    Clock horloge(@Value("${app.time-zone:Europe/Brussels}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
