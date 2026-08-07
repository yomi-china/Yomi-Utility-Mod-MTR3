package dev.yomi.mtryum.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.item.ItemGlassLiftDoor;
import dev.yomi.mtryum.item.ItemLiftAttributeCopier;
import dev.yomi.mtryum.item.ItemLiftAutoConnector;
import dev.yomi.mtryum.item.ItemLiftPartsLinkModifier;
import dev.yomi.mtryum.item.ItemOpaqueLiftDoor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class MtryumItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Mtryum.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> LIFT_FLOOR_SETTER = ITEMS.register(
            "lift_floor_setter",
            () -> new Item(new Item.Properties().stacksTo(1))
    );
    public static final RegistrySupplier<Item> MOD_LOGO = ITEMS.register(
            "mod_logo",
            () -> new Item(new Item.Properties().stacksTo(1))
    );
    public static final RegistrySupplier<Item> LIFT_BUTTON_AUTO_CONNECTOR = ITEMS.register(
            "lift_button_auto_connector",
            () -> new ItemLiftAutoConnector()
    );
    public static final RegistrySupplier<Item> ONBOARD_TOOL = ITEMS.register(
            "onboard_tool",
            () -> new Item(new Item.Properties().stacksTo(1))
    );
    public static final RegistrySupplier<Item> LIFT_PARTS_LINK_CONNECTOR = ITEMS.register(
            "lift_parts_link_connector",
            () -> new ItemLiftPartsLinkModifier(true)
    );
    public static final RegistrySupplier<Item> LIFT_PARTS_LINK_REMOVER = ITEMS.register(
            "lift_parts_link_remover",
            () -> new ItemLiftPartsLinkModifier(false)
    );
    public static final RegistrySupplier<Item> LIFT_ATTRIBUTE_COPIER = ITEMS.register(
            "lift_attribute_copier",
            () -> new ItemLiftAttributeCopier(new Item.Properties().stacksTo(1))
    );
    public static final RegistrySupplier<Item> LIFT_ARRIVAL_LIGHT = ITEMS.register(
            "lift_arrival_light",
            () -> new BlockItem(MtryumBlocks.LIFT_ARRIVAL_LIGHT_BLOCK.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> LIFT_ARRIVAL_SOUND_PLAYER = ITEMS.register(
            "lift_arrival_sound_player",
            () -> new BlockItem(MtryumBlocks.LIFT_ARRIVAL_SOUND_PLAYER_BLOCK.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> MITSUBISHI_STYLE_LIFT_BUTTONS = ITEMS.register(
            "mitsubishi_style_lift_buttons",
            () -> new BlockItem(MtryumBlocks.MITSUBISHI_STYLE_LIFT_BUTTONS.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> TK_STYLE_LIFT_BUTTONS = ITEMS.register(
            "tk_style_lift_buttons",
            () -> new BlockItem(MtryumBlocks.TK_STYLE_LIFT_BUTTONS.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> OTIS3_STYLE_LIFT_BUTTONS = ITEMS.register(
            "otis_3200_style_lift_buttons",
            () -> new BlockItem(MtryumBlocks.OTIS3_STYLE_LIFT_BUTTONS.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> KONE_MONOSPACE_LIFT_BUTTONS = ITEMS.register(
            "kone_monospace_lift_buttons",
            () -> new BlockItem(MtryumBlocks.KONE_MONOSPACE_LIFT_BUTTONS.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> LIFT_FLOOR_MONITOR = ITEMS.register(
            "lift_floor_monitor",
            () -> new BlockItem(MtryumBlocks.LIFT_FLOOR_MONITOR.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> MLFM = ITEMS.register(
            "mitsubishi_floor_monitor",
            () -> new BlockItem(MtryumBlocks.MLFM.get(), new Item.Properties())
    );
    public static final RegistrySupplier<Item> OPAQUE_LIFT_DOOR_1 = ITEMS.register(
            "opaque_lift_door_1",
            () -> new ItemOpaqueLiftDoor(new Item.Properties())
    );
    public static final RegistrySupplier<Item> GLASS_LIFT_DOOR_1 = ITEMS.register(
            "glass_lift_door_1",
            () -> new ItemGlassLiftDoor(new Item.Properties())
    );

    public static void register() {
        ITEMS.register();
    }
}
