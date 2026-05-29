package com.lottery.service;

import com.lottery.model.Draw;
import com.lottery.repository.DrawRepository;
import com.lottery.repository.TicketRepository;

import java.util.*;
import java.util.stream.Collectors;

public class DrawService {

    private final DrawRepository drawRepository;
    private final TicketRepository ticketRepository;
    private final Random random = new Random();

    public DrawService(DrawRepository drawRepository, TicketRepository ticketRepository) {
        this.drawRepository = drawRepository;
        this.ticketRepository = ticketRepository;
    }

    public Draw createDraw() {
        Draw draw = new Draw();
        draw.setStatus("ACTIVE");
        return drawRepository.save(draw);
    }

    public List<Draw> getActiveDraws() {
        return drawRepository.findAllActive();
    }

    public Draw completeDraw(Long drawId) {
        Optional<Draw> existing = drawRepository.findById(drawId);
        if (existing.isEmpty()) {
            throw new NoSuchElementException("Draw not found: " + drawId);
        }
        if (!"ACTIVE".equals(existing.get().getStatus())) {
            throw new IllegalStateException("Draw is already completed");
        }

        String winningCombination = generateCombination();
        Draw completed = drawRepository.complete(drawId, winningCombination);
        if (completed == null) {
            throw new IllegalStateException("Draw is already completed");
        }

        ticketRepository.updateAllByDrawId(drawId, winningCombination);
        return completed;
    }

    // Generates 6 unique sorted numbers from 1 to 45
    private String generateCombination() {
        Set<Integer> nums = new TreeSet<>();
        while (nums.size() < 6) {
            nums.add(random.nextInt(45) + 1);
        }
        return nums.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
