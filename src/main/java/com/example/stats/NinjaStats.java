package com.example.stats;

import com.example.technique.TechniqueElement;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class NinjaStats {

    private int strength = 1;
    private int speed = 1;
    private int durability = 1;
    private int chakra = 1;
    private int chakraControl = 1;
    private int lifeForce = 20;
    private int weightPenalty = 0;
    private final Map<String, Integer> techniqueMastery = new HashMap<>();
    private final Set<String> learnedTechniques = new HashSet<>();
    private final Set<TechniqueElement> unlockedElements = new HashSet<>();
    private final Set<String> unlockedTraits = new HashSet<>();
    private String earthCloneFormation = "FOLLOW";

    private float currentChakra = 100f;
    private float maxChakra = 100f;
    public NinjaStats() {
    }

    public float getSafeChakraReserve() {
        return 20.0f + chakraControl * 5.0f;
    }

    public float getFatigueStart() {
        return Math.max(getSafeChakraReserve(), maxChakra * 0.08f);
    }

    public float getFatigueProgress() {
        float fatigueStart = getFatigueStart();
        if (currentChakra >= fatigueStart) {
            return 0.0f;
        }
        return Math.max(0.0f, 1.0f - (currentChakra / Math.max(1.0f, fatigueStart)));
    }

    public float getStrengthMultiplier() {
        return 1.0f - getFatigueProgress() * 0.25f;
    }

    public float getSpeedMultiplier() {
        return 1.0f - getFatigueProgress() * 0.35f;
    }

    public float getControlMultiplier() {
        return 1.0f - getFatigueProgress() * 0.45f;
    }

    public int getEffectiveStrength() {
        return Math.max(0, Math.round(strength * getStrengthMultiplier()));
    }

    public int getEffectiveSpeed() {
        return Math.max(0, Math.round(speed * getSpeedMultiplier()));
    }

    public int getEffectiveDurability() {
        return durability;
    }

    public int getEffectiveChakra() {
        return (int) maxChakra;
    }

    public int getEffectiveControl() {
        return Math.max(0, Math.round(chakraControl * getControlMultiplier()));
    }

    public float getLifeForceFoodEfficiency() {
        if (lifeForce <= 20) {
            return Math.max(0.4f, lifeForce / 20.0f);
        }
        return 1.0f + (lifeForce - 20) * 0.08f;
    }

    public float getLifeForceExhaustionResistance() {
        if (lifeForce <= 20) {
            return Math.max(0.4f, lifeForce / 20.0f);
        }
        return 1.0f + (lifeForce - 20) * 0.08f;
    }

    public int getLifeForceHealIntervalTicks() {
        int delta = lifeForce - 20;
        if (delta >= 0) {
            return Math.max(6, 16 - delta);
        }
        return Math.min(60, 16 + Math.abs(delta) * 2);
    }

    public int getStrength() { return strength; }
    public int getSpeed() { return speed; }
    public int getDurability() { return durability; }
    public int getChakra() { return chakra; }
    public int getChakraControl() { return chakraControl; }
    public int getLifeForce() { return lifeForce; }
    public float getCurrentChakra() { return currentChakra; }
    public float getMaxChakra() { return maxChakra; }
    public int getWeightPenalty() { return weightPenalty; }
    public int getTechniqueMastery(String techniqueId) { return techniqueMastery.getOrDefault(techniqueId, 0); }
    public boolean knowsTechnique(String techniqueId) { return learnedTechniques.contains(techniqueId); }
    public Set<String> getLearnedTechniques() { return Set.copyOf(learnedTechniques); }
    public Map<String, Integer> getTechniqueMasteryMap() { return Map.copyOf(techniqueMastery); }
    public Set<TechniqueElement> getUnlockedElements() { return Set.copyOf(unlockedElements); }
    public Set<String> getUnlockedTraits() { return Set.copyOf(unlockedTraits); }
    public String getEarthCloneFormation() { return earthCloneFormation; }

    public void setStrength(int v) { strength = v; }
    public void setSpeed(int v) { speed = v; }
    public void setDurability(int v) { durability = v; }
    public void setChakra(int v) { chakra = v; }
    public void setChakraControl(int v) { chakraControl = v; }
    public void setLifeForce(int v) { lifeForce = Math.max(1, v); }
    public void setCurrentChakra(float v) { currentChakra = Math.max(0, Math.min(v, maxChakra)); }
    public void setMaxChakra(float v) { maxChakra = v; }
    public void setWeightPenalty(int v) { weightPenalty = v; }
    public void setEarthCloneFormation(String formation) {
        earthCloneFormation = (formation == null || formation.isBlank()) ? "FOLLOW" : formation;
    }

    public void setTechniqueMastery(String techniqueId, int value) {
        techniqueMastery.put(techniqueId, Math.max(0, Math.min(100, value)));
    }

    public void increaseTechniqueMastery(String techniqueId, int amount) {
        setTechniqueMastery(techniqueId, getTechniqueMastery(techniqueId) + amount);
    }

    public boolean hasElement(TechniqueElement element) {
        return element == null
                || element == TechniqueElement.NONE
                || element == TechniqueElement.CHAKRA
                || element == TechniqueElement.YIN
                || element == TechniqueElement.YANG
                || unlockedElements.contains(element);
    }

    public boolean hasTrait(String traitId) {
        return traitId == null || traitId.isBlank() || unlockedTraits.contains(traitId);
    }

    public void learnTechnique(String techniqueId) {
        learnedTechniques.add(techniqueId);
    }

    public void unlockElement(TechniqueElement element) {
        if (element != null
                && element != TechniqueElement.NONE
                && element != TechniqueElement.CHAKRA
                && element != TechniqueElement.YIN
                && element != TechniqueElement.YANG) {
            unlockedElements.add(element);
        }
    }

    public void clearUnlockedElements() {
        unlockedElements.clear();
    }

    public void replaceUnlockedElements(Set<TechniqueElement> elements) {
        unlockedElements.clear();
        for (TechniqueElement element : elements) {
            unlockElement(element);
        }
    }

    public void unlockTrait(String traitId) {
        if (traitId != null && !traitId.isBlank()) {
            unlockedTraits.add(traitId);
        }
    }

    public void clearUnlockedTraits() {
        unlockedTraits.clear();
    }

    public void replaceUnlockedTraits(Set<String> traits) {
        unlockedTraits.clear();
        for (String trait : traits) {
            unlockTrait(trait);
        }
    }

    public void replaceLearnedTechniques(Set<String> techniqueIds) {
        learnedTechniques.clear();
        learnedTechniques.addAll(techniqueIds);
    }

    public void replaceTechniqueMastery(Map<String, Integer> masteryMap) {
        techniqueMastery.clear();
        techniqueMastery.putAll(masteryMap);
    }

    public void clearTechniqueCatalog() {
        learnedTechniques.clear();
        techniqueMastery.clear();
    }

    public boolean useChakra(float amount) {
        if (currentChakra >= amount) {
            currentChakra -= amount;
            return true;
        }
        return false;
    }

    public void regenChakra(float amount) {
        currentChakra = Math.min(maxChakra, currentChakra + amount);
        if (maxChakra - currentChakra <= 0.05f) {
            currentChakra = maxChakra;
        }
    }

    public float getSafetyThreshold() {
        return getFatigueStart();
    }

    public float getExhaustionCoefficient() {
        return getFatigueProgress();
    }

    public boolean upgradeStat(String stat, net.minecraft.world.entity.player.Player player) {
        if (!isUpgradeableStat(stat)) {
            return false;
        }

        int cost = getCost(stat);
        if (player.experienceLevel < cost) {
            return false;
        }

        player.giveExperienceLevels(-cost);
        switch (stat) {
            case "strength" -> strength++;
            case "speed" -> speed++;
            case "durability" -> durability++;
            case "chakra" -> {
                chakra++;
                maxChakra = 100f + (chakra - 1) * 50f;
                currentChakra = maxChakra;
            }
            case "chakraControl" -> chakraControl++;
            default -> {
            }
        }
        return true;
    }

    public boolean isUpgradeableStat(String stat) {
        return switch (stat) {
            case "strength", "speed", "durability", "chakra", "chakraControl" -> true;
            default -> false;
        };
    }

    public int getCost(String stat) {
        int current = switch (stat) {
            case "strength" -> strength;
            case "speed" -> speed;
            case "durability" -> durability;
            case "chakra" -> chakra;
            case "chakraControl" -> chakraControl;
            default -> 1;
        };
        return current * 2;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("strength", strength);
        tag.putInt("speed", speed);
        tag.putInt("durability", durability);
        tag.putInt("chakra", chakra);
        tag.putInt("chakraControl", chakraControl);
        tag.putInt("lifeForce", lifeForce);
        tag.putFloat("currentChakra", currentChakra);
        tag.putFloat("maxChakra", maxChakra);
        tag.putInt("weightPenalty", weightPenalty);
        tag.putString("EarthCloneFormation", earthCloneFormation);

        CompoundTag masteryTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : techniqueMastery.entrySet()) {
            masteryTag.putInt(entry.getKey(), entry.getValue());
        }
        tag.put("TechniqueMastery", masteryTag);

        CompoundTag learnedTag = new CompoundTag();
        int index = 0;
        for (String techniqueId : learnedTechniques) {
            learnedTag.putString("technique_" + index, techniqueId);
            index++;
        }
        tag.put("LearnedTechniques", learnedTag);

        CompoundTag elementsTag = new CompoundTag();
        index = 0;
        for (TechniqueElement element : unlockedElements) {
            elementsTag.putString("element_" + index, element.name());
            index++;
        }
        tag.put("UnlockedElements", elementsTag);

        CompoundTag traitsTag = new CompoundTag();
        index = 0;
        for (String trait : unlockedTraits) {
            traitsTag.putString("trait_" + index, trait);
            index++;
        }
        tag.put("UnlockedTraits", traitsTag);
        return tag;
    }

    public void load(CompoundTag tag) {
        strength = tag.getInt("strength");
        speed = tag.getInt("speed");
        durability = tag.getInt("durability");
        chakra = tag.getInt("chakra");
        chakraControl = tag.getInt("chakraControl");
        lifeForce = tag.contains("lifeForce") ? Math.max(1, tag.getInt("lifeForce")) : 20;
        maxChakra = tag.contains("maxChakra") ? tag.getFloat("maxChakra") : 100f;
        currentChakra = tag.contains("currentChakra") ? tag.getFloat("currentChakra") : maxChakra;
        weightPenalty = tag.getInt("weightPenalty");
        earthCloneFormation = tag.contains("EarthCloneFormation") ? tag.getString("EarthCloneFormation") : "FOLLOW";

        techniqueMastery.clear();
        if (tag.contains("TechniqueMastery")) {
            CompoundTag masteryTag = tag.getCompound("TechniqueMastery");
            for (String key : masteryTag.getAllKeys()) {
                techniqueMastery.put(key, masteryTag.getInt(key));
            }
        }

        learnedTechniques.clear();
        if (tag.contains("LearnedTechniques")) {
            CompoundTag learnedTag = tag.getCompound("LearnedTechniques");
            for (String key : learnedTag.getAllKeys()) {
                learnedTechniques.add(learnedTag.getString(key));
            }
        }

        unlockedElements.clear();
        if (tag.contains("UnlockedElements")) {
            CompoundTag elementsTag = tag.getCompound("UnlockedElements");
            for (String key : elementsTag.getAllKeys()) {
                try {
                    unlockElement(TechniqueElement.valueOf(elementsTag.getString(key)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        unlockedTraits.clear();
        if (tag.contains("UnlockedTraits")) {
            CompoundTag traitsTag = tag.getCompound("UnlockedTraits");
            for (String key : traitsTag.getAllKeys()) {
                unlockTrait(traitsTag.getString(key));
            }
        }

    }
}
