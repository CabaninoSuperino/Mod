package com.example.technique;

public final class TechniqueVfxBudget {

    private static volatile Quality quality = Quality.NORMAL;

    private TechniqueVfxBudget() {
    }

    public static Quality getQuality() {
        return quality;
    }

    public static void setQuality(Quality newQuality) {
        quality = newQuality == null ? Quality.NORMAL : newQuality;
    }

    public static Quality cycleQuality() {
        quality = switch (quality) {
            case LOW -> Quality.NORMAL;
            case NORMAL -> Quality.HIGH;
            case HIGH -> Quality.LOW;
        };
        return quality;
    }

    public static int scaleParticles(int baseCount) {
        return Math.max(1, Math.round(baseCount * quality.particleMultiplier));
    }

    public static int scaleSegments(int baseSegments, int minSegments) {
        return Math.max(minSegments, Math.round(baseSegments * quality.segmentMultiplier));
    }

    public static boolean shouldEmit(int index, int interval) {
        int effectiveInterval = Math.max(1, interval * quality.emissionIntervalMultiplier);
        return index % effectiveInterval == 0;
    }

    public enum Quality {
        LOW(0.6f, 0.75f, 2),
        NORMAL(1.0f, 1.0f, 1),
        HIGH(1.3f, 1.15f, 1);

        private final float particleMultiplier;
        private final float segmentMultiplier;
        private final int emissionIntervalMultiplier;

        Quality(float particleMultiplier, float segmentMultiplier, int emissionIntervalMultiplier) {
            this.particleMultiplier = particleMultiplier;
            this.segmentMultiplier = segmentMultiplier;
            this.emissionIntervalMultiplier = emissionIntervalMultiplier;
        }

        public String getDisplayName() {
            return switch (this) {
                case LOW -> "LOW";
                case NORMAL -> "NORMAL";
                case HIGH -> "HIGH";
            };
        }
    }
}
