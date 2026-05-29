package com.lottery.repository;

import com.lottery.config.DatabaseConfig;
import com.lottery.model.Draw;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DrawRepository {

    public Draw save(Draw draw) {
        String sql = "INSERT INTO draws (status) VALUES (?) RETURNING id, status, winning_combination, created_at";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, draw.getStatus());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save draw", e);
        }
    }

    public Optional<Draw> findById(Long id) {
        String sql = "SELECT id, status, winning_combination, created_at FROM draws WHERE id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find draw", e);
        }
    }

    public List<Draw> findAllActive() {
        String sql = "SELECT id, status, winning_combination, created_at FROM draws WHERE status = 'ACTIVE' ORDER BY created_at DESC";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Draw> draws = new ArrayList<>();
            while (rs.next()) draws.add(mapRow(rs));
            return draws;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find active draws", e);
        }
    }

    public Draw complete(Long drawId, String winningCombination) {
        String sql = """
            UPDATE draws SET status = 'COMPLETED', winning_combination = ?
            WHERE id = ? AND status = 'ACTIVE'
            RETURNING id, status, winning_combination, created_at
            """;
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, winningCombination);
            ps.setLong(2, drawId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to complete draw", e);
        }
    }

    private Draw mapRow(ResultSet rs) throws SQLException {
        Draw draw = new Draw();
        draw.setId(rs.getLong("id"));
        draw.setStatus(rs.getString("status"));
        draw.setWinningCombination(rs.getString("winning_combination"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) draw.setCreatedAt(ts.toLocalDateTime());
        return draw;
    }
}
