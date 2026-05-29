package com.lottery.repository;

import com.lottery.config.DatabaseConfig;
import com.lottery.model.Ticket;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketRepository {

    public Ticket save(Ticket ticket) {
        String sql = "INSERT INTO tickets (draw_id, combination, status) VALUES (?, ?, ?) RETURNING id, draw_id, combination, status, created_at";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ticket.getDrawId());
            ps.setString(2, ticket.getCombination());
            ps.setString(3, ticket.getStatus());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save ticket", e);
        }
    }

    public Optional<Ticket> findById(Long id) {
        String sql = "SELECT id, draw_id, combination, status, created_at FROM tickets WHERE id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find ticket", e);
        }
    }

    public List<Ticket> findAllByDrawId(Long drawId) {
        String sql = "SELECT id, draw_id, combination, status, created_at FROM tickets WHERE draw_id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, drawId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Ticket> tickets = new ArrayList<>();
                while (rs.next()) tickets.add(mapRow(rs));
                return tickets;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find tickets", e);
        }
    }

    public void updateStatus(Long ticketId, String status) {
        String sql = "UPDATE tickets SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, ticketId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update ticket status", e);
        }
    }

    public void updateAllByDrawId(Long drawId, String winningCombination) {
        List<Ticket> tickets = findAllByDrawId(drawId);
        for (Ticket ticket : tickets) {
            String newStatus = ticket.getCombination().equals(winningCombination) ? "WIN" : "LOSE";
            updateStatus(ticket.getId(), newStatus);
        }
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setId(rs.getLong("id"));
        ticket.setDrawId(rs.getLong("draw_id"));
        ticket.setCombination(rs.getString("combination"));
        ticket.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) ticket.setCreatedAt(ts.toLocalDateTime());
        return ticket;
    }
}
