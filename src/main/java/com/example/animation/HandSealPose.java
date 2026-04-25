package com.example.animation;

public enum HandSealPose {
    NONE,
    SEAL_ONE,
    SEAL_TWO,
    SEAL_THREE,
    SEAL_FOUR,
    SEAL_FIVE,
    SEAL_SIX,
    SEAL_SEVEN,
    SEAL_EIGHT;

    public static HandSealPose fromHotbarSlot(int slotIndex) {
        return switch (slotIndex) {
            case 0 -> SEAL_ONE;
            case 1 -> SEAL_TWO;
            case 2 -> SEAL_THREE;
            case 3 -> SEAL_FOUR;
            case 4 -> SEAL_FIVE;
            case 5 -> SEAL_SIX;
            case 6 -> SEAL_SEVEN;
            default -> SEAL_EIGHT;
        };
    }

    public static HandSealPose fromOrdinal(int ordinal) {
        HandSealPose[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return NONE;
        }
        return values[ordinal];
    }
}
