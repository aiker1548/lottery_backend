package com.lottery.service;

import com.lottery.model.Draw;
import com.lottery.model.Ticket;
import com.lottery.repository.DrawRepository;
import com.lottery.repository.TicketRepository;

import java.util.*;
import java.util.stream.Collectors;

public class TicketService {

    private final TicketRepository ticketRepository;
    private final DrawRepository drawRepository;

    public TicketService(TicketRepository ticketRepository, DrawRepository drawRepository) {
        this.ticketRepository = ticketRepository;
        this.drawRepository = drawRepository;
    }

    public Ticket createTicket(Long drawId, List<Integer> numbers) {
        Draw draw = drawRepository.findById(drawId)
                .orElseThrow(() -> new NoSuchElementException("Draw not found: " + drawId));

        if (!"ACTIVE".equals(draw.getStatus())) {
            throw new IllegalStateException("Cannot buy ticket for a completed draw");
        }

        validateCombination(numbers);

        String combination = numbers.stream()
                .sorted()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        Ticket ticket = new Ticket();
        ticket.setDrawId(drawId);
        ticket.setCombination(combination);
        ticket.setStatus("PENDING");
        return ticketRepository.save(ticket);
    }

    public Ticket getTicket(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NoSuchElementException("Ticket not found: " + ticketId));
    }

    private void validateCombination(List<Integer> numbers) {
        if (numbers == null || numbers.size() != 6) {
            throw new IllegalArgumentException("Combination must contain exactly 6 numbers");
        }
        Set<Integer> unique = new HashSet<>(numbers);
        if (unique.size() != 6) {
            throw new IllegalArgumentException("Combination must not contain duplicates");
        }
        for (int n : numbers) {
            if (n < 1 || n > 45) {
                throw new IllegalArgumentException("Each number must be between 1 and 45");
            }
        }
    }
}
