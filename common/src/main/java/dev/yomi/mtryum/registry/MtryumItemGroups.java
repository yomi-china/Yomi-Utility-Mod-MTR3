package dev.yomi.mtryum.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.yomi.mtryum.Mtryum;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class MtryumItemGroups {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Mtryum.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> TOOL_GROUP = CREATIVE_TABS.register(
            "tool_group",
            () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.mtryum.tool_group"))
                    .icon(() -> new ItemStack(MtryumItems.MOD_LOGO.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(new ItemStack(MtryumItems.LIFT_FLOOR_SETTER.get()));
                        output.accept(new ItemStack(MtryumItems.LIFT_BUTTON_AUTO_CONNECTOR.get()));
                        output.accept(new ItemStack(MtryumItems.LIFT_PARTS_LINK_CONNECTOR.get()));
                        output.accept(new ItemStack(MtryumItems.LIFT_PARTS_LINK_REMOVER.get()));
                        output.accept(new ItemStack(MtryumItems.ONBOARD_TOOL.get()));
                        output.accept(new ItemStack(MtryumItems.LIFT_ATTRIBUTE_COPIER.get()));
                    })
                    .build()
    );

    public static final RegistrySupplier<CreativeModeTab> BLOCK_GROUP = CREATIVE_TABS.register(
            "block_group",
            () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
                    .title(Component.translatable("itemGroup.mtryum.block_group"))
                    .icon(() -> new ItemStack(MtryumItems.MOD_LOGO.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(new ItemStack(MtryumItems.LIFT_ARRIVAL_LIGHT.get()));
                        output.accept(new ItemStack(MtryumItems.LIFT_ARRIVAL_SOUND_PLAYER.get()));
                        output.accept(new ItemStack(MtryumItems.LIFT_FLOOR_MONITOR.get()));
                        output.accept(new ItemStack(MtryumItems.MLFM.get()));
                        output.accept(new ItemStack(MtryumItems.MITSUBISHI_STYLE_LIFT_BUTTONS.get()));
                        output.accept(new ItemStack(MtryumItems.TK_STYLE_LIFT_BUTTONS.get()));
                        output.accept(new ItemStack(MtryumItems.OTIS3_STYLE_LIFT_BUTTONS.get()));
                        output.accept(new ItemStack(MtryumItems.KONE_MONOSPACE_LIFT_BUTTONS.get()));
                        output.accept(new ItemStack(MtryumItems.OPAQUE_LIFT_DOOR_1.get()));
                        output.accept(new ItemStack(MtryumItems.GLASS_LIFT_DOOR_1.get()));
                    })
                    .build()
    );

    public static void register() {
        CREATIVE_TABS.register();
    }
}
