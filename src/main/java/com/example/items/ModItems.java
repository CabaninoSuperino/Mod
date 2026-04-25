package com.example.items;

import com.example.items.kunai.ExplosiveKunaiItem;
import com.example.items.kunai.KunaiItem;
import com.example.items.scroll.TechniqueScrollItem;
import com.example.items.technique.RasenganHeldItem;
import com.example.items.tool.TestDrillItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import com.example.JitsuFight;
import com.example.items.shuriken.ShurikenItem;
import com.example.items.senbon.SenbonItem;
import com.example.items.senbon.SenbonProjectile;

public class ModItems {

    public static final Item KUNAI = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "kunai"),
            new KunaiItem(new Item.Properties().stacksTo(1)));

    public static final Item EXPLOSIVE_KUNAI = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "explosive_kunai"),
            new ExplosiveKunaiItem(new Item.Properties().stacksTo(1)));

    public static final Item SHURIKEN = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "shuriken"),
            new ShurikenItem(new Item.Properties().stacksTo(16)));

    public static final Item SENBON = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "senbon"),
            new SenbonItem(new Item.Properties().stacksTo(16), SenbonProjectile.SenbonType.NORMAL));

    public static final Item SENBON_POISON = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "senbon_poison"),
            new SenbonItem(new Item.Properties().stacksTo(16), SenbonProjectile.SenbonType.POISON));

    public static final Item SENBON_SLOWNESS = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "senbon_slowness"),
            new SenbonItem(new Item.Properties().stacksTo(16), SenbonProjectile.SenbonType.SLOWNESS));

    public static final Item SENBON_WEAKNESS = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "senbon_weakness"),
            new SenbonItem(new Item.Properties().stacksTo(16), SenbonProjectile.SenbonType.WEAKNESS));

    public static final Item RASENGAN_ORB = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "rasengan_orb"),
            new RasenganHeldItem(new Item.Properties().stacksTo(1)));

    public static final Item TEST_DRILL = Registry.register(
            BuiltInRegistries.ITEM,
            new ResourceLocation(JitsuFight.MOD_ID, "test_drill"),
            new TestDrillItem(new Item.Properties().stacksTo(1)));

    public static final Item FIREBALL_SCROLL = registerTechniqueScroll("fireball_scroll", "fireball");
    public static final Item WATER_BULLET_SCROLL = registerTechniqueScroll("water_bullet_scroll", "water_bullet");
    public static final Item WATER_WALKING_SCROLL = registerTechniqueScroll("water_walking_scroll", "water_walking");
    public static final Item ILLUSION_CLONE_SCROLL = registerTechniqueScroll("illusion_clone_scroll", "illusion_clone");
    public static final Item EARTH_WALL_SCROLL = registerTechniqueScroll("earth_wall_scroll", "earth_wall");
    public static final Item COBBLESTONE_WALL_SCROLL = registerTechniqueScroll("cobblestone_wall_scroll", "cobblestone_wall");
    public static final Item EARTH_CLONE_SCROLL = registerTechniqueScroll("earth_clone_scroll", "earth_clone");
    public static final Item EARTH_CLONE_FOLLOW_SCROLL = registerTechniqueScroll("earth_clone_follow_scroll", "earth_clone_follow");
    public static final Item EARTH_CLONE_ATTACK_SCROLL = registerTechniqueScroll("earth_clone_attack_scroll", "earth_clone_attack");
    public static final Item EARTH_CLONE_DEFEND_SCROLL = registerTechniqueScroll("earth_clone_defend_scroll", "earth_clone_defend");
    public static final Item SHUNSHIN_SCROLL = registerTechniqueScroll("shunshin_scroll", "shunshin");
    public static final Item RASENGAN_SCROLL = registerTechniqueScroll("rasengan_scroll", "rasengan");


    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> {
                    entries.accept(KUNAI);
                    entries.accept(EXPLOSIVE_KUNAI);
                    entries.accept(SHURIKEN);
                    entries.accept(SENBON);
                    entries.accept(SENBON_POISON);
                    entries.accept(SENBON_SLOWNESS);
                    entries.accept(SENBON_WEAKNESS);
                    entries.accept(TEST_DRILL);
                    entries.accept(FIREBALL_SCROLL);
                    entries.accept(WATER_BULLET_SCROLL);
                    entries.accept(WATER_WALKING_SCROLL);
                    entries.accept(ILLUSION_CLONE_SCROLL);
                    entries.accept(EARTH_WALL_SCROLL);
                    entries.accept(COBBLESTONE_WALL_SCROLL);
                    entries.accept(EARTH_CLONE_SCROLL);
                    entries.accept(EARTH_CLONE_FOLLOW_SCROLL);
                    entries.accept(EARTH_CLONE_ATTACK_SCROLL);
                    entries.accept(EARTH_CLONE_DEFEND_SCROLL);
                    entries.accept(SHUNSHIN_SCROLL);
                    entries.accept(RASENGAN_SCROLL);
                });

    }

    private static Item registerTechniqueScroll(String itemId, String techniqueId) {
        return Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation(JitsuFight.MOD_ID, itemId),
                new TechniqueScrollItem(techniqueId, new Item.Properties().stacksTo(1))
        );
    }
}
