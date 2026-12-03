package com.auradine.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;

/** Manages 5 physical tables as an int[] state array: 0 = Available, 1 = Occupied. */
@Service
public class TableService {

    public static final int TOTAL_TABLES = 5;
    private static final int AVAILABLE = 0;
    private static final int OCCUPIED = 1;

    private final int[] tableStates = new int[TOTAL_TABLES];

    public synchronized int[] getTableStates() {
        return Arrays.copyOf(tableStates, TOTAL_TABLES);
    }

    public synchronized boolean reserve(int tableNumber) {
        int index = indexOf(tableNumber);
        if (tableStates[index] != AVAILABLE) return false;
        tableStates[index] = OCCUPIED;
        return true;
    }

    public synchronized boolean release(int tableNumber) {
        int index = indexOf(tableNumber);
        if (tableStates[index] == AVAILABLE) return false;
        tableStates[index] = AVAILABLE;
        return true;
    }

    private int indexOf(int tableNumber) {
        if (tableNumber < 1 || tableNumber > TOTAL_TABLES) {
            throw new IllegalArgumentException("Invalid table number: " + tableNumber);
        }
        return tableNumber - 1;
    }
}
