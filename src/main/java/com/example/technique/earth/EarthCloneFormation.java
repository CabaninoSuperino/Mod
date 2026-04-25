package com.example.technique.earth;

public enum EarthCloneFormation {
    FOLLOW,
    ATTACK,
    DEFEND;

    public static EarthCloneFormation fromOrdinal(int ordinal) {
        EarthCloneFormation[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return FOLLOW;
        }
        return values[ordinal];
    }
}
