package com.example.technique;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public record SealSequence(int[] slots) {

    public SealSequence {
        slots = Arrays.copyOf(slots, slots.length);
    }

    public static SealSequence of(int... slots) {
        return new SealSequence(slots);
    }

    public boolean matches(List<Integer> input) {
        if (input.size() != slots.length) {
            return false;
        }

        for (int i = 0; i < slots.length; i++) {
            if (input.get(i) != slots[i]) {
                return false;
            }
        }

        return true;
    }

    public String toDisplayString() {
        return Arrays.stream(slots)
                .mapToObj(Integer::toString)
                .collect(Collectors.joining(" > "));
    }
}
