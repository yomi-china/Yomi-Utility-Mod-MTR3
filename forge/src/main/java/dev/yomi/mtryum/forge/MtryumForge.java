package dev.yomi.mtryum.forge;

import dev.architectury.platform.forge.EventBuses;
import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.item.ItemLiftFloorSetter;
import dev.yomi.mtryum.registry.MtryumItems;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Mtryum.MOD_ID)
public final class MtryumForge {
    @SuppressWarnings("removal")
    public MtryumForge() {
        EventBuses.registerModEventBus(Mtryum.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());
        Mtryum.init();
        MinecraftForge.EVENT_BUS.register(MtryumForge.class);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(MtryumItems.LIFT_FLOOR_SETTER.get())) return;

        BlockHitResult hitResult = new BlockHitResult(
                Vec3.atCenterOf(event.getPos()),
                event.getFace(),
                event.getPos(),
                false
        );

        InteractionResult result = ItemLiftFloorSetter.onBlockUse(
                event.getEntity(),
                event.getLevel(),
                event.getHand(),
                hitResult
        );

        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }
}
