package com.example;

import com.example.command.DebugCommands;
import com.example.effect.ModEffects;
import com.example.items.ModEntities;
import com.example.items.ModItems;
import com.example.server.ServerOptimizationConfig;
import com.example.technique.clone.IllusionCloneEntity;
import com.example.technique.earth.EarthCloneEntity;
import com.example.technique.weapon.TechniqueHeldItemController;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.recipe.ModRecipes;
import com.example.network.StatsPacket;
import com.example.network.PlayerAnimationPacket;
import com.example.network.TechniquePacket;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.example.network.StatsSyncPacket;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.GeckoLib;

public class JitsuFight implements ModInitializer {
	public static final String MOD_ID = "jitsufight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		GeckoLib.initialize();
		ServerOptimizationConfig.load();
		ModEffects.register();
		ModEntities.register();
		FabricDefaultAttributeRegistry.register(ModEntities.ILLUSION_CLONE, IllusionCloneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ModEntities.EARTH_CLONE, EarthCloneEntity.createAttributes());
		ModItems.initialize();
		ModRecipes.register();
		LOGGER.info("Naruto Mod loaded!");
		StatsPacket.registerServer();
		PlayerAnimationPacket.registerServer();
		TechniquePacket.registerServer();
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			ItemStack held = player.getMainHandItem();
			if (held.is(ModItems.TEST_DRILL)) {
				if (!level.isClientSide) {
					level.destroyBlock(pos, false, player);
				}
				return false;
			}
			return true;
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			StatsSyncPacket.sendToClient(handler.player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			TechniqueHeldItemController.stop(handler.player);
			StatsSyncPacket.clearCache(handler.player);
			TechniquePacket.clearRateLimit(handler.player);
		});
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				DebugCommands.register(dispatcher, registryAccess));
	}

}
