package com.wikicook.collection.repository;

import com.wikicook.collection.domain.CollectionRow;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** {@code collections}. Every query that takes a collection id also takes the user id: ownership is part of the SQL (FR-002). */
@Repository
public class CollectionRepository {

    private static final RowMapper<CollectionRow> ROW = (rs, n) -> new CollectionRow(rs.getLong("id"),
            rs.getLong("user_id"), rs.getString("name"), rs.getBoolean("is_default"),
            rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());

    private final NamedParameterJdbcTemplate jdbc;

    public CollectionRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Creates the default list when missing; a concurrent insert is absorbed by the partial unique index. */
    public void ensureDefault(long userId, String name, Instant now) {
        jdbc.update("""
                INSERT INTO collections (user_id, name, is_default, created_at, updated_at)
                SELECT :u, :n, true, :now, :now
                 WHERE NOT EXISTS (SELECT 1 FROM collections WHERE user_id = :u AND is_default)
                ON CONFLICT DO NOTHING
                """, new MapSqlParameterSource("u", userId).addValue("n", name).addValue("now", Timestamp.from(now)));
    }

    /** Takes the per-user lock of research R3 and returns the default list. */
    public CollectionRow lockDefault(long userId) {
        return jdbc.queryForObject("SELECT * FROM collections WHERE user_id = :u AND is_default FOR UPDATE",
                new MapSqlParameterSource("u", userId), ROW);
    }

    public Optional<CollectionRow> findOwned(long userId, long collectionId) {
        return jdbc.query("SELECT * FROM collections WHERE id = :id AND user_id = :u",
                new MapSqlParameterSource("id", collectionId).addValue("u", userId), ROW).stream().findFirst();
    }

    /** "Đã lưu" first, then by most recently updated (FR-017). */
    public List<CollectionRow> findAllOf(long userId) {
        return jdbc.query("SELECT * FROM collections WHERE user_id = :u ORDER BY is_default DESC, updated_at DESC, id DESC",
                new MapSqlParameterSource("u", userId), ROW);
    }

    public int countNonDefault(long userId) {
        Integer n = jdbc.queryForObject("SELECT count(*) FROM collections WHERE user_id = :u AND NOT is_default",
                new MapSqlParameterSource("u", userId), Integer.class);
        return n == null ? 0 : n;
    }

    /** Same name for the same user ignoring case and surrounding spaces; the default list takes part (FR-015). */
    public boolean nameTaken(long userId, String name, long exceptId) {
        Boolean taken = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM collections
                                WHERE user_id = :u AND lower(btrim(name)) = lower(btrim(:n)) AND id <> :ex)
                """, new MapSqlParameterSource("u", userId).addValue("n", name).addValue("ex", exceptId), Boolean.class);
        return Boolean.TRUE.equals(taken);
    }

    public long insert(long userId, String name, Instant now) {
        Long id = jdbc.queryForObject("""
                INSERT INTO collections (user_id, name, is_default, created_at, updated_at)
                VALUES (:u, :n, false, :now, :now) RETURNING id
                """, new MapSqlParameterSource("u", userId).addValue("n", name).addValue("now", Timestamp.from(now)),
                Long.class);
        return id == null ? 0 : id;
    }

    public void rename(long collectionId, String name, Instant now) {
        jdbc.update("UPDATE collections SET name = :n, updated_at = :now WHERE id = :id",
                new MapSqlParameterSource("n", name).addValue("now", Timestamp.from(now)).addValue("id", collectionId));
    }

    public void delete(long collectionId) {
        jdbc.update("DELETE FROM collections WHERE id = :id", new MapSqlParameterSource("id", collectionId));
    }

    public void touch(Collection<Long> collectionIds, Instant now) {
        if (collectionIds.isEmpty()) {
            return;
        }
        jdbc.update("UPDATE collections SET updated_at = :now WHERE id IN (:ids)",
                new MapSqlParameterSource("now", Timestamp.from(now)).addValue("ids", collectionIds));
    }
}
