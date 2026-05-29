package com.lottery.dto;

import java.util.List;

public class CreateTicketRequest {
    private List<Integer> combination;

    public List<Integer> getCombination() { return combination; }
    public void setCombination(List<Integer> combination) { this.combination = combination; }
}
