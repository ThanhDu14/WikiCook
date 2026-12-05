package com.wikicook.profile.config;

import com.wikicook.common.media.LocalDiskMediaStorage;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.profile.port.AuditWriterAdapter;
import com.wikicook.profile.port.AuthoredRecipeCleanupPort;
import com.wikicook.profile.port.CooksnapCleanupPort;
import com.wikicook.profile.port.CuisineCatalogPort;
import com.wikicook.profile.port.IngredientCatalogPort;
import com.wikicook.profile.port.JdbcAuthoredRecipeCleanup;
import com.wikicook.profile.port.JdbcCooksnapCleanup;
import com.wikicook.profile.port.JdbcCuisineCatalog;
import com.wikicook.profile.port.JdbcIngredientCatalog;
import com.wikicook.profile.port.JdbcPublicRecipes;
import com.wikicook.profile.port.ProfileAuditPort;
import com.wikicook.profile.port.PublicRecipesPort;
import com.wikicook.review.service.StorageService;
import java.nio.file.Path;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * What spec 011 uses while the modules it depends on do not provide their side yet (contracts/integration.md 1.2,
 * the same way {@code DefaultPortsConfig} serves 030). An auto-configuration listed in
 * {@code META-INF/spring/…AutoConfiguration.imports}, so it is processed after every application bean and
 * {@code @ConditionalOnMissingBean} sees the real ones: a real bean replaces the default without any change here.
 */
@AutoConfiguration
@EnableConfigurationProperties(ProfileProperties.class)
public class ProfileDefaultsConfig {

    /** The audit log of spec 010 (T116, FR-042); a test or another module can supply its own {@link ProfileAuditPort}. */
    @Bean
    @ConditionalOnMissingBean(ProfileAuditPort.class)
    ProfileAuditPort auditWriterAdapter(AuditWriter audit) {
        return new AuditWriterAdapter(audit);
    }

    /** ⛓ 060: reads the ingredient tables directly until its catalogue bean exists (T040). */
    @Bean
    @ConditionalOnMissingBean(IngredientCatalogPort.class)
    IngredientCatalogPort jdbcIngredientCatalog(NamedParameterJdbcTemplate jdbc) {
        return new JdbcIngredientCatalog(jdbc);
    }

    /** ⛓ 100: reads the cuisine table directly until its catalogue bean exists (T040). */
    @Bean
    @ConditionalOnMissingBean(CuisineCatalogPort.class)
    CuisineCatalogPort jdbcCuisineCatalog(NamedParameterJdbcTemplate jdbc) {
        return new JdbcCuisineCatalog(jdbc);
    }

    /** ⛓ 060: reads the recipe tables directly until its public recipe bean exists (T064). */
    @Bean
    @ConditionalOnMissingBean(PublicRecipesPort.class)
    PublicRecipesPort jdbcPublicRecipes(NamedParameterJdbcTemplate jdbc) {
        return new JdbcPublicRecipes(jdbc);
    }

    /** ⛓ 060: deletes the unpublished recipes of a deleted account straight in SQL until its own bean exists (T097, R11). */
    @Bean
    @ConditionalOnMissingBean(AuthoredRecipeCleanupPort.class)
    AuthoredRecipeCleanupPort jdbcAuthoredRecipeCleanup(NamedParameterJdbcTemplate jdbc) {
        return new JdbcAuthoredRecipeCleanup(jdbc.getJdbcTemplate());
    }

    /** ⛓ 070: deletes the Cooksnaps (rows and files) of a deleted account until its own bean exists (T098, R11, 🕓 #4). */
    @Bean
    @ConditionalOnMissingBean(CooksnapCleanupPort.class)
    CooksnapCleanupPort jdbcCooksnapCleanup(NamedParameterJdbcTemplate jdbc, StorageService files) {
        return new JdbcCooksnapCleanup(jdbc.getJdbcTemplate(), files);
    }

    /** Avatars on local disk (research R7); 060 and 070 reuse the bean for their photos. */
    @Bean
    @ConditionalOnMissingBean(MediaStorage.class)
    MediaStorage localDiskMediaStorage(ProfileProperties properties) {
        return new LocalDiskMediaStorage(Path.of(properties.mediaDir()));
    }
}
