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
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TicketServiceTest {

    private TicketRepository ticketRepository;
    private DrawRepository drawRepository;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        drawRepository = mock(DrawRepository.class);
        ticketService = new TicketService(ticketRepository, drawRepository);
    }

    // ─── createTicket ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Покупка билета — статус PENDING, комбинация отсортирована")
    void createTicket_success_pendingStatusAndSortedCombination() {
        when(drawRepository.findById(1L)).thenReturn(Optional.of(activeDraw(1L)));

        Ticket saved = ticketWith(10L, 1L, "3,7,14,23,28,41", "PENDING");
        when(ticketRepository.save(any())).thenReturn(saved);

        Ticket result = ticketService.createTicket(1L, List.of(41, 7, 3, 28, 14, 23));

        assertEquals("PENDING", result.getStatus());
        assertEquals("3,7,14,23,28,41", result.getCombination());

        // Verify the ticket was saved with sorted combination
        ArgumentCaptor<Ticket> cap = ArgumentCaptor.forClass(Ticket.class);
        verify(ticketRepository).save(cap.capture());
        assertEquals("3,7,14,23,28,41", cap.getValue().getCombination());
        assertEquals("PENDING", cap.getValue().getStatus());
        assertEquals(1L, cap.getValue().getDrawId());
    }

    @Test
    @DisplayName("Покупка билета в несуществующий тираж — NoSuchElementException")
    void createTicket_drawNotFound_throwsException() {
        when(drawRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> ticketService.createTicket(99L, List.of(1, 2, 3, 4, 5, 6)));
        verify(ticketRepository, never()).save(any());
    }

    @Test
    @DisplayName("Покупка билета в завершённый тираж — IllegalStateException")
    void createTicket_completedDraw_throwsException() {
        Draw completed = new Draw();
        completed.setId(1L);
        completed.setStatus("COMPLETED");
        when(drawRepository.findById(1L)).thenReturn(Optional.of(completed));

        assertThrows(IllegalStateException.class,
                () -> ticketService.createTicket(1L, List.of(1, 2, 3, 4, 5, 6)));
        verify(ticketRepository, never()).save(any());
    }

    // ─── Валидация комбинации ─────────────────────────────────────────────────

    @Test
    @DisplayName("Комбинация с менее чем 6 числами — IllegalArgumentException")
    void createTicket_tooFewNumbers_throwsException() {
        when(drawRepository.findById(1L)).thenReturn(Optional.of(activeDraw(1L)));

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.createTicket(1L, List.of(1, 2, 3, 4, 5)));
    }

    @Test
    @DisplayName("Комбинация с дублями — IllegalArgumentException")
    void createTicket_duplicateNumbers_throwsException() {
        when(drawRepository.findById(1L)).thenReturn(Optional.of(activeDraw(1L)));

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.createTicket(1L, List.of(1, 1, 3, 4, 5, 6)));
    }

    @Test
    @DisplayName("Число вне диапазона 1-45 — IllegalArgumentException")
    void createTicket_numberOutOfRange_throwsException() {
        when(drawRepository.findById(1L)).thenReturn(Optional.of(activeDraw(1L)));

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.createTicket(1L, List.of(0, 2, 3, 4, 5, 6)));
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.createTicket(1L, List.of(46, 2, 3, 4, 5, 6)));
    }

    @Test
    @DisplayName("Null комбинация — IllegalArgumentException")
    void createTicket_nullCombination_throwsException() {
        when(drawRepository.findById(1L)).thenReturn(Optional.of(activeDraw(1L)));

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.createTicket(1L, null));
    }

    // ─── getTicket ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Получение билета — возвращает данные с актуальным статусом")
    void getTicket_returnsTicket() {
        Ticket ticket = ticketWith(5L, 1L, "1,2,3,4,5,6", "WIN");
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicket(5L);

        assertEquals(5L, result.getId());
        assertEquals("WIN", result.getStatus());
    }

    @Test
    @DisplayName("Получение несуществующего билета — NoSuchElementException")
    void getTicket_notFound_throwsException() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> ticketService.getTicket(99L));
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private static Draw activeDraw(Long id) {
        Draw d = new Draw();
        d.setId(id);
        d.setStatus("ACTIVE");
        return d;
    }

    private static Ticket ticketWith(Long id, Long drawId, String combination, String status) {
        Ticket t = new Ticket();
        t.setId(id);
        t.setDrawId(drawId);
        t.setCombination(combination);
        t.setStatus(status);
        return t;
    }
}
