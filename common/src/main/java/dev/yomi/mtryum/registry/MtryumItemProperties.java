package dev.yomi.mtryum.registry;

import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class MtryumItemProperties {
    
    @FunctionalInterface
    public interface PropertyRegistrar {
        void register(Item item, ResourceLocation id, ClampedItemPropertyFunction function);
    }

    public static void registerAll(PropertyRegistrar registrar) {
        registrar.register(
                MtryumItems.LIFT_PARTS_LINK_CONNECTOR.get(),
                new ResourceLocation("mtryum", "linking"),
                (stack, level, entity, seed) -> stack.getOrCreateTag().contains("pos") ? 1.0F : 0.0F
        );
        registrar.register(
                MtryumItems.LIFT_PARTS_LINK_REMOVER.get(),
                new ResourceLocation("mtryum", "linking"),
                (stack, level, entity, seed) -> stack.getOrCreateTag().contains("pos") ? 1.0F : 0.0F
        );
        registrar.register(
                MtryumItems.LIFT_ATTRIBUTE_COPIER.get(),
                new ResourceLocation("mtryum", "copied"),
                (stack, level, entity, seed) -> {
                    final net.minecraft.nbt.CompoundTag tag = stack.getTag();
                    return (tag != null && tag.getBoolean("copied")) ? 1.0F : 0.0F;
                }
        );
    }
}
