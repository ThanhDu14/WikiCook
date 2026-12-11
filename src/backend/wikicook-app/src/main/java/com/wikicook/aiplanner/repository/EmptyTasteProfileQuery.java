package com.wikicook.aiplanner.repository;

import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Stands in for {@link JdbcTasteProfileQuery} until {@code collection_recipes} (080) and {@code reviews} (070) have
 * their migrations (031 T087c, T085a ⛓ A, E): no taste vector, so suggestions rank by rating. A test that needs
 * a taste vector declares its own {@code @Primary} bean.
 */
@Component
public class EmptyTasteProfileQuery implements TasteProfileQuery {

    @Override
    public Optional<float[]> tasteVector(long userId) {
        return Optional.empty();
    }
}
