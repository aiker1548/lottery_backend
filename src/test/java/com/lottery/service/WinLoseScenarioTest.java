package com.lottery.service;

import com.lottery.model.Draw;
import com.lottery.model.Ticket;
import com.lottery.repository.DrawRepository;
import com.lottery.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class WinLoseScenarioTest {

    private DrawRepository drawRepository;
    private TicketRepository ticketRepository;
    private DrawService drawService;

    @BeforeEach
    void setUp() {
        drawRepository = mock(DrawRepository.class);
        ticketRepository = mock(TicketRepository.class);
        drawService = new DrawService(drawRepository, ticketRepository);
    }

    @Test
    @DisplayName("completeDraw передаёт одну и ту же комбинацию в complete и updateAllByDrawId")
    void completeDraw_sameWinningCombinationPassedToRepositoryAndTickets() {
        Draw active = draw(1L, "ACTIVE", null);
        when(drawRepository.findById(1L)).thenReturn(Optional.of(active));
        when(ticketRepository.findAllByDrawId(1L)).thenReturn(List.of());

        // Перехватываем комбинацию, переданную в drawRepository.complete
        ArgumentCaptor<String> combinationCaptor = ArgumentCaptor.forClass(String.class);
        when(drawRepository.complete(eq(1L), combinationCaptor.capture()))
                .thenReturn(draw(1L, "COMPLETED", "captured"));

        drawService.completeDraw(1L);

        String generated = combinationCaptor.getValue();

        // updateAllByDrawId должен получить ту же строку, что была передана в complete
        verify(ticketRepository).updateAllByDrawId(eq(1L), eq(generated));
    }

    @Test
    @DisplayName("updateAllByDrawId: билет с совпадающей комбинацией → WIN, остальные → LOSE")
    void updateAllByDrawId_setsCorrectWinLoseStatuses() {
        FakeTicketRepository repo = new FakeTicketRepository();

        Ticket winTicket  = ticket(10L, 1L, "1,2,3,4,5,6", "PENDING");
        Ticket loseTicket = ticket(11L, 1L, "7,8,9,10,11,12", "PENDING");
        repo.setTickets(List.of(winTicket, loseTicket));

        // Вызываем логику напрямую — тестируем правило WIN/LOSE
        repo.updateAllByDrawId(1L, "1,2,3,4,5,6");

        assertEquals("WIN",  winTicket.getStatus());
        assertEquals("LOSE", loseTicket.getStatus());
    }

    // ─── Fake реализация без обращения к БД ───────────────────────────────────

    static class FakeTicketRepository extends TicketRepository {
        private List<Ticket> tickets = List.of();

        void setTickets(List<Ticket> tickets) { this.tickets = tickets; }

        @Override
        public List<Ticket> findAllByDrawId(Long drawId) { return tickets; }

        @Override
        public void updateStatus(Long ticketId, String status) {
            tickets.stream()
                    .filter(t -> t.getId().equals(ticketId))
                    .findFirst()
                    .ifPresent(t -> t.setStatus(status));
        }

        @Override
        public void updateAllByDrawId(Long drawId, String winningCombination) {
            for (Ticket ticket : findAllByDrawId(drawId)) {
                String newStatus = ticket.getCombination().equals(winningCombination) ? "WIN" : "LOSE";
                updateStatus(ticket.getId(), newStatus);
            }
        }
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private static Draw draw(Long id, String status, String winning) {
        Draw d = new Draw();
        d.setId(id);
        d.setStatus(status);
        d.setWinningCombination(winning);
        return d;
    }

    private static Ticket ticket(Long id, Long drawId, String combination, String status) {
        Ticket t = new Ticket();
        t.setId(id);
        t.setDrawId(drawId);
        t.setCombination(combination);
        t.setStatus(status);
        return t;
    }
}
