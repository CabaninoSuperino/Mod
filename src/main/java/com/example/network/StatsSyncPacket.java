package com.example.network;

import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class StatsSyncPacket {

    public static final ResourceLocation SYNC_STATS = new ResourceLocation("jitsufight", "sync_stats");
    private static final Map<UUID, Snapshot> LAST_SENT = new HashMap<>();
    private static final Map<UUID, Integer> LAST_SENT_TICK = new HashMap<>();
    private static final float CURRENT_CHAKRA_EPSILON = 0.01f;
    private static final float MAX_CHAKRA_EPSILON = 0.01f;

    public static void sendToClient(ServerPlayer player) {
        sendSnapshot(player, true);
    }

    public static void sendIfDirty(ServerPlayer player, int minIntervalTicks) {
        sendSnapshot(player, false, minIntervalTicks);
    }

    public static void clearCache(ServerPlayer player) {
        UUID playerId = player.getUUID();
        LAST_SENT.remove(playerId);
        LAST_SENT_TICK.remove(playerId);
    }

    private static void sendSnapshot(ServerPlayer player, boolean force) {
        sendSnapshot(player, force, 0);
    }

    private static void sendSnapshot(ServerPlayer player, boolean force, int minIntervalTicks) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        Snapshot snapshot = Snapshot.from(stats);
        UUID playerId = player.getUUID();

        if (!force) {
            Snapshot lastSnapshot = LAST_SENT.get(playerId);
            int lastTick = LAST_SENT_TICK.getOrDefault(playerId, Integer.MIN_VALUE / 4);
            if (snapshot.equals(lastSnapshot) || player.tickCount - lastTick < minIntervalTicks) {
                return;
            }
        }

        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(snapshot.strength);
        buf.writeInt(snapshot.speed);
        buf.writeInt(snapshot.durability);
        buf.writeInt(snapshot.chakra);
        buf.writeInt(snapshot.chakraControl);
        buf.writeInt(snapshot.lifeForce);
        buf.writeInt(snapshot.weightPenalty);
        buf.writeFloat(snapshot.currentChakra);
        buf.writeFloat(snapshot.maxChakra);
        buf.writeCollection(snapshot.unlockedElements, FriendlyByteBuf::writeUtf);
        buf.writeCollection(snapshot.unlockedTraits, FriendlyByteBuf::writeUtf);
        buf.writeCollection(snapshot.learnedTechniques, FriendlyByteBuf::writeUtf);
        buf.writeMap(snapshot.techniqueMastery, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeInt);

        ServerPlayNetworking.send(player, SYNC_STATS, buf);
        LAST_SENT.put(playerId, snapshot);
        LAST_SENT_TICK.put(playerId, player.tickCount);
    }

    private static final class Snapshot {
        private final int strength;
        private final int speed;
        private final int durability;
        private final int chakra;
        private final int chakraControl;
        private final int lifeForce;
        private final int weightPenalty;
        private final float currentChakra;
        private final float maxChakra;
        private final Set<String> unlockedElements;
        private final Set<String> unlockedTraits;
        private final Set<String> learnedTechniques;
        private final Map<String, Integer> techniqueMastery;

        private Snapshot(int strength, int speed, int durability, int chakra, int chakraControl, int lifeForce,
                         int weightPenalty, float currentChakra, float maxChakra,
                         Set<String> unlockedElements, Set<String> unlockedTraits,
                         Set<String> learnedTechniques, Map<String, Integer> techniqueMastery) {
            this.strength = strength;
            this.speed = speed;
            this.durability = durability;
            this.chakra = chakra;
            this.chakraControl = chakraControl;
            this.lifeForce = lifeForce;
            this.weightPenalty = weightPenalty;
            this.currentChakra = currentChakra;
            this.maxChakra = maxChakra;
            this.unlockedElements = unlockedElements;
            this.unlockedTraits = unlockedTraits;
            this.learnedTechniques = learnedTechniques;
            this.techniqueMastery = techniqueMastery;
        }

        private static Snapshot from(NinjaStats stats) {
            return new Snapshot(
                    stats.getStrength(),
                    stats.getSpeed(),
                    stats.getDurability(),
                    stats.getChakra(),
                    stats.getChakraControl(),
                    stats.getLifeForce(),
                    stats.getWeightPenalty(),
                    stats.getCurrentChakra(),
                    stats.getMaxChakra(),
                    stats.getUnlockedElements().stream().map(Enum::name).collect(Collectors.toSet()),
                    stats.getUnlockedTraits(),
                    stats.getLearnedTechniques(),
                    stats.getTechniqueMasteryMap()
            );
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof Snapshot other)) {
                return false;
            }
            return strength == other.strength
                    && speed == other.speed
                    && durability == other.durability
                    && chakra == other.chakra
                    && chakraControl == other.chakraControl
                    && lifeForce == other.lifeForce
                    && weightPenalty == other.weightPenalty
                    && Math.abs(currentChakra - other.currentChakra) <= CURRENT_CHAKRA_EPSILON
                    && Math.abs(maxChakra - other.maxChakra) <= MAX_CHAKRA_EPSILON
                    && unlockedElements.equals(other.unlockedElements)
                    && unlockedTraits.equals(other.unlockedTraits)
                    && learnedTechniques.equals(other.learnedTechniques)
                    && techniqueMastery.equals(other.techniqueMastery);
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(strength);
            result = 31 * result + Integer.hashCode(speed);
            result = 31 * result + Integer.hashCode(durability);
            result = 31 * result + Integer.hashCode(chakra);
            result = 31 * result + Integer.hashCode(chakraControl);
            result = 31 * result + Integer.hashCode(lifeForce);
            result = 31 * result + Integer.hashCode(weightPenalty);
            result = 31 * result + Math.round(currentChakra / CURRENT_CHAKRA_EPSILON);
            result = 31 * result + Math.round(maxChakra / Math.max(MAX_CHAKRA_EPSILON, 0.001f));
            result = 31 * result + unlockedElements.hashCode();
            result = 31 * result + unlockedTraits.hashCode();
            result = 31 * result + learnedTechniques.hashCode();
            result = 31 * result + techniqueMastery.hashCode();
            return result;
        }
    }
}
