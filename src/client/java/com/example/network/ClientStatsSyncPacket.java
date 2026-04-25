package com.example.network;

import com.example.stats.NinjaStats;
import com.example.technique.TechniqueElement;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ClientStatsSyncPacket {

    public static final NinjaStats CLIENT_STATS = new NinjaStats();

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StatsSyncPacket.SYNC_STATS, (client, handler, buf, responseSender) -> {
            int strength = buf.readInt();
            int speed = buf.readInt();
            int durability = buf.readInt();
            int chakra = buf.readInt();
            int chakraControl = buf.readInt();
            int lifeForce = buf.readInt();
            int weightPenalty = buf.readInt();
            float currentChakra = buf.readFloat();
            float maxChakra = buf.readFloat();
            Set<String> unlockedElementNames = buf.readCollection(HashSet::new, FriendlyByteBuf::readUtf);
            Set<String> unlockedTraits = buf.readCollection(HashSet::new, FriendlyByteBuf::readUtf);
            Set<String> learnedTechniques = buf.readCollection(HashSet::new, FriendlyByteBuf::readUtf);
            Map<String, Integer> techniqueMastery = buf.readMap(FriendlyByteBuf::readUtf, FriendlyByteBuf::readInt);
            Set<TechniqueElement> unlockedElements = unlockedElementNames.stream()
                    .map(name -> {
                        try {
                            return TechniqueElement.valueOf(name);
                        } catch (IllegalArgumentException ignored) {
                            return null;
                        }
                    })
                    .filter(element -> element != null)
                    .collect(Collectors.toSet());

            client.execute(() -> {
                CLIENT_STATS.setStrength(strength);
                CLIENT_STATS.setSpeed(speed);
                CLIENT_STATS.setDurability(durability);
                CLIENT_STATS.setChakra(chakra);
                CLIENT_STATS.setChakraControl(chakraControl);
                CLIENT_STATS.setLifeForce(lifeForce);
                CLIENT_STATS.setWeightPenalty(weightPenalty);
                CLIENT_STATS.setMaxChakra(maxChakra);
                CLIENT_STATS.setCurrentChakra(currentChakra);
                CLIENT_STATS.replaceUnlockedElements(unlockedElements);
                CLIENT_STATS.replaceUnlockedTraits(unlockedTraits);
                CLIENT_STATS.replaceLearnedTechniques(learnedTechniques);
                CLIENT_STATS.replaceTechniqueMastery(techniqueMastery);
            });
        });
    }
}
