package com.springboot.infrastructure.repositories;

import com.springboot.domain.entities.User;
import com.springboot.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * JDBC implementation of UserRepository.
 *
 * Located in infrastructure layer:
 * - Handles database-specific details
 * - Converts database rows to domain entities
 * - Implements contracts defined in domain layer
 *
 * Design:
 * - Single RowMapper for consistent User construction
 * - Queries return Optional for null-safety
 * - No business logic - pure data access
 */
@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String TABLE_NAME = "users";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, username, password, email, created_at, account_status, registration_ip, user_agent " +
            "FROM " + TABLE_NAME + " WHERE id = ?";

    private static final String FIND_BY_USERNAME_SQL =
            "SELECT id, username, password, email, created_at, account_status, registration_ip, user_agent " +
            "FROM " + TABLE_NAME + " WHERE username = ?";

    private static final String INSERT_USER_SQL =
            "INSERT INTO " + TABLE_NAME +
            " (username, password, email, account_status, registration_ip, user_agent) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_USER_SQL =
            "UPDATE " + TABLE_NAME +
            " SET username = ?, password = ?, email = ?, account_status = ? WHERE id = ?";

    private static final String EXISTS_BY_USERNAME_SQL =
            "SELECT COUNT(1) FROM " + TABLE_NAME + " WHERE username = ?";

    private static final String EXISTS_BY_EMAIL_SQL =
            "SELECT COUNT(1) FROM " + TABLE_NAME + " WHERE email = ?";

    /**
     * Single reusable RowMapper instance.
     */
    private static final RowMapper<User> USER_ROW_MAPPER = new RowMapper<>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {

            String username = rs.getString("username");
            String password = rs.getString("password");
            String email = rs.getString("email");
            String registrationIp = rs.getString("registration_ip");
            String userAgent = rs.getString("user_agent");

            User.AccountStatus status =
                    User.AccountStatus.valueOf(rs.getString("account_status"));

            Timestamp createdAtTimestamp = rs.getTimestamp("created_at");
            LocalDateTime createdAt =
                    createdAtTimestamp != null
                            ? createdAtTimestamp.toLocalDateTime()
                            : null;

            return User.restore(
                    rs.getLong("id"),
                    username,
                    password,
                    email,
                    status,
                    registrationIp,
                    userAgent,
                    createdAt
            );
        }
    };

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbcTemplate.query(
                        FIND_BY_USERNAME_SQL,
                        USER_ROW_MAPPER,
                        username
                )
                .stream()
                .findFirst();
    }

    @Override
    public Optional<User> findById(Long id) {
        return jdbcTemplate.query(
                        FIND_BY_ID_SQL,
                        USER_ROW_MAPPER,
                        id
                )
                .stream()
                .findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                EXISTS_BY_USERNAME_SQL,
                Integer.class,
                username
        );

        return count != null && count > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                EXISTS_BY_EMAIL_SQL,
                Integer.class,
                email
        );

        return count != null && count > 0;
    }

    @Override
    public User save(User user) {

        if (user.getId() == null) {

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps =
                        connection.prepareStatement(
                                INSERT_USER_SQL,
                                new String[]{"id"}
                        );

                ps.setString(1, user.getUsername());
                ps.setString(2, user.getPassword());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getAccountStatus().name());
                ps.setString(5, user.getRegistrationIp());
                ps.setString(6, user.getUserAgent());

                return ps;
            }, keyHolder);

            if (keyHolder.getKey() != null) {
                user.setId(keyHolder.getKey().longValue());
            }

        } else {

            jdbcTemplate.update(
                    UPDATE_USER_SQL,
                    user.getUsername(),
                    user.getPassword(),
                    user.getEmail(),
                    user.getAccountStatus().name(),
                    user.getId()
            );
        }

        return user;
    }
}