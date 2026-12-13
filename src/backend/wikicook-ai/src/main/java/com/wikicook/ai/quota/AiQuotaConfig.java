package com.wikicook.ai.quota;

import com.wikicook.ai.config.AiProperties;
import java.time.Clock;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Quota beans; uses the application's {@link Clock} bean when there is one. */
@Configuration(proxyBeanMethods = false)
public class AiQuotaConfig {

    @Bean
    AiRequestRepository aiRequestRepository(NamedParameterJdbcTemplate jdbc) {
        return new AiRequestRepository(jdbc);
    }

    /** 090 T071: nutrition attempts are kept 30 days. */
    @Bean
    AiRequestRetentionJob aiRequestRetentionJob(AiRequestRepository repository, ObjectProvider<Clock> clock) {
        return new AiRequestRetentionJob(repository, clock.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    AiQuotaService aiQuotaService(AiRequestRepository repository, PlatformTransactionManager transactionManager,
                                  AiProperties properties, ObjectProvider<Clock> clock) {
        return new AiQuotaService(repository, new TransactionTemplate(transactionManager), properties.dailyCap(),
                clock.getIfAvailable(Clock::systemUTC));
    }
}
