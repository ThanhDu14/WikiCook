package retest.scrum103;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/** Test harness only: mount outside the application image and import explicitly. Never package in production. */
@Configuration(proxyBeanMethods = false)
public class FixedClockConfig {
    @Bean
    @Primary
    public Clock case04Clock() {
        if (!"YES".equals(System.getenv("S103_CASE04_DISPOSABLE"))) {
            throw new IllegalStateException("Fixed clock requires an explicitly disposable SCRUM-103 test stack");
        }
        String value = System.getenv("S103_CASE04_INSTANT");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set S103_CASE04_INSTANT to the controlled test instant");
        }
        Instant instant = Instant.parse(value);
        System.out.println("SCRUM103_CASE04_FIXED_CLOCK=" + instant);
        return Clock.fixed(instant, ZoneOffset.UTC);
    }
}
