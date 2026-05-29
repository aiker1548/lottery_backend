package com.lottery.model;

import java.time.LocalDateTime;

public class Draw {
    private Long id;
    private String status;
    private String winningCombination;
    private LocalDateTime createdAt;

    public Draw() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getWinningCombination() { return winningCombination; }
    public void setWinningCombination(String winningCombination) { this.winningCombination = winningCombination; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
