package com.example.items.technique;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import com.example.technique.weapon.TechniqueHeldItemController;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.lang.reflect.Proxy;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class RasenganHeldItem extends Item implements TechniqueHeldItemMarker, GeoItem {

    private static final RawAnimation ROTATION_ANIM = RawAnimation.begin().thenLoop("rotation");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Supplier<Object> renderProvider = GeoItem.makeRenderer(this);
    private Object cachedRenderer;

    public RasenganHeldItem(Properties properties) {
        super(properties);
        GeoItem.registerSyncedAnimatable(this);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.fail(player.getItemInHand(hand));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide || stack.isEmpty()) {
            return;
        }

        if (entity instanceof ServerPlayer serverPlayer) {
            boolean activeRasengan = TechniqueHeldItemController.isActive(serverPlayer, "rasengan");
            if (!activeRasengan || !isSelected) {
                stack.setCount(0);
            }
            return;
        }

        stack.setCount(0);
    }

    @Override
    public boolean canBeDepleted() {
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public void createRenderer(Consumer<Object> consumer) {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
            consumer.accept(null);
            return;
        }

        try {
            Class<?> renderProviderClass = Class.forName("software.bernie.geckolib.animatable.client.RenderProvider");
            Object provider = Proxy.newProxyInstance(renderProviderClass.getClassLoader(), new Class[]{renderProviderClass},
                    (proxy, method, args) -> {
                        if ("getCustomRenderer".equals(method.getName())) {
                            if (cachedRenderer == null) {
                                cachedRenderer = Class.forName("com.example.client.render.RasenganHeldItemRenderer")
                                        .getDeclaredConstructor()
                                        .newInstance();
                            }

                            return cachedRenderer;
                        }

                        return null;
                    });
            consumer.accept(provider);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to create GeckoLib render provider for rasengan_orb", exception);
        }
    }

    @Override
    public Supplier<Object> getRenderProvider() {
        return this.renderProvider;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "rotation_controller", 0,
                state -> state.setAndContinue(ROTATION_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
