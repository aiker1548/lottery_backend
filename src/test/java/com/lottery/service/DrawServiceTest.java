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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DrawServiceTest {

    private DrawRepository drawRepository;
    private TicketRepository ticketRepository;
    private DrawService drawService;

    @BeforeEach
    void setUp() {
        drawRepository = mock(DrawRepository.class);
        ticketRepository = mock(TicketRepository.class);
        drawService = new DrawService(drawRepository, ticketRepository);
    }

    // ─── createDraw ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Создание тиража — статус ACTIVE")
    void createDraw_returnsActiveDraw() {
        Draw saved = drawWith(1L, "ACTIVE", null);
        when(drawRepository.save(any())).thenReturn(saved);

        Draw result = drawService.createDraw();

        assertEquals("ACTIVE", result.getStatus());
        ArgumentCaptor<Draw> cap = ArgumentCaptor.forClass(Draw.class);
        verify(drawRepository).save(cap.capture());
        assertEquals("ACTIVE", cap.getValue().getStatus());
    }

    // ─── getActiveDraws ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Список активных тиражей возвращает только ACTIVE")
    void getActiveDraws_returnsListFromRepository() {
        List<Draw> expected = List.of(drawWith(1L, "ACTIVE", null), drawWith(2L, "ACTIVE", null));
        when(drawRepository.findAllActive()).thenReturn(expected);

        List<Draw> result = drawService.getActiveDraws();

        assertEquals(2, result.size());
        verify(drawRepository).findAllActive();
    }

    // ─── completeDraw ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Завершение тиража — статус COMPLETED, выигрышная комбинация сгенерирована")
    void completeDraw_setsCompletedStatusAndWinningCombination() {
        Draw active = drawWith(1L, "ACTIVE", null);
        Draw completed = drawWith(1L, "COMPLETED", "2,9,17,23,38,44");
        when(drawRepository.findById(1L)).thenReturn(Optional.of(active));
        when(drawRepository.complete(eq(1L), anyString())).thenReturn(completed);
        when(ticketRepository.findAllByDrawId(1L)).thenReturn(List.of());

        Draw result = drawService.completeDraw(1L);

        assertEquals("COMPLETED", result.getStatus());
        assertNotNull(result.getWinningCombination());
        verify(drawRepository).complete(eq(1L), anyString());
        verify(ticketRepository).updateAllByDrawId(eq(1L), anyString());
    }

    @Test
    @DisplayName("Завершение тиража — выигрышная комбинация содержит 6 чисел от 1 до 45")
    void completeDraw_winningCombinationIsValid() {
        Draw active = drawWith(1L, "ACTIVE", null);
        when(drawRepository.findById(1L)).thenReturn(Optional.of(active));
        when(ticketRepository.findAllByDrawId(1L)).thenReturn(List.of());

        // Capture the combination passed to drawRepository.complete
        ArgumentCaptor<String> combinationCaptor = ArgumentCaptor.forClass(String.class);
        Draw completed = drawWith(1L, "COMPLETED", "1,2,3,4,5,6");
        when(drawRepository.complete(eq(1L), combinationCaptor.capture())).thenReturn(completed);

        drawService.completeDraw(1L);

        String combination = combinationCaptor.getValue();
        String[] parts = combination.split(",");
        assertEquals(6, parts.length, "Комбинация должна содержать 6 чисел");

        int prev = 0;
        for (String part : parts) {
            int num = Integer.parseInt(part);
            assertTrue(num >= 1 && num <= 45, "Число должно быть от 1 до 45: " + num);
            assertTrue(num > prev, "Числа должны быть отсортированы и уникальны");
            prev = num;
        }
    }

    @Test
    @DisplayName("Завершение несуществующего тиража — NoSuchElementException")
    void completeDraw_drawNotFound_throwsException() {
        when(drawRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> drawService.completeDraw(99L));
    }

    @Test
    @DisplayName("Повторное завершение тиража — IllegalStateException")
    void completeDraw_alreadyCompleted_throwsException() {
        Draw completed = drawWith(1L, "COMPLETED", "1,2,3,4,5,6");
        when(drawRepository.findById(1L)).thenReturn(Optional.of(completed));

        assertThrows(IllegalStateException.class, () -> drawService.completeDraw(1L));
        verify(drawRepository, never()).complete(any(), any());
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private static Draw drawWith(Long id, String status, String winningCombination) {
        Draw d = new Draw();
        d.setId(id);
        d.setStatus(status);
        d.setWinningCombination(winningCombination);
        return d;
    }
}
