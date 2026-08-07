package dev.yomi.mtryum.forge.client;

import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.MtryumClient;
import dev.yomi.mtryum.block.LiftArrivalSoundPlayerEntity;
import dev.yomi.mtryum.block.TKClassicFloorMonitorEntity;
import dev.yomi.mtryum.network.SetSoundIndexPacket;
import dev.yomi.mtryum.registry.MtryumBlockEntities;
import dev.yomi.mtryum.registry.MtryumBlocks;
import dev.yomi.mtryum.registry.MtryumCustomFontManager;
import dev.yomi.mtryum.registry.MtryumItemProperties;
import dev.yomi.mtryum.render.RenderGlassLiftDoor;
import dev.yomi.mtryum.render.RenderMLFM;
import dev.yomi.mtryum.render.RenderOpaqueLiftDoor;
import dev.yomi.mtryum.render.RendererCustomFont;
import dev.yomi.mtryum.render.RendererKoneMonospaceLiftButtons;
import dev.yomi.mtryum.render.RendererLiftArrivalLight;
import dev.yomi.mtryum.render.RendererMitsubishiStyleLiftButtons;
import dev.yomi.mtryum.render.RendererOTIS3StyleLiftButtons;
import dev.yomi.mtryum.render.RendererTKClassicFloorMonitor;
import dev.yomi.mtryum.render.RendererTKClassicLiftButtons;
import dev.yomi.mtryum.screen.LiftArrivalSoundPlayerScreen;
import dev.yomi.mtryum.screen.TKClassicFloorMonitorScreen;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Mtryum.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MtryumForgeClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            Mtryum.initClient();
            MtryumItemProperties.registerAll(ItemProperties::register);

            setRenderLayers();
            registerRenderers();
            SetSoundIndexPacket.registerClient();
        });

        MinecraftForge.EVENT_BUS.addListener(MtryumForgeClient::onClientTick);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            MtryumCustomFontManager.getInstance().clearCache();
            RendererCustomFont.cleanupAll();
        });
    }

    @SuppressWarnings("removal")
    private static void setRenderLayers() {
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.LIFT_ARRIVAL_LIGHT_BLOCK.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.LIFT_ARRIVAL_SOUND_PLAYER_BLOCK.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.LIFT_FLOOR_MONITOR.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.MLFM.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.MITSUBISHI_STYLE_LIFT_BUTTONS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.TK_STYLE_LIFT_BUTTONS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.OTIS3_STYLE_LIFT_BUTTONS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.KONE_MONOSPACE_LIFT_BUTTONS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.OPAQUE_LIFT_DOOR_1.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(MtryumBlocks.GLASS_LIFT_DOOR_1.get(), RenderType.cutout());
    }

    private static void registerRenderers() {
        BlockEntityRenderers.register(
                MtryumBlockEntities.LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY.get(),
                context -> new RendererLiftArrivalLight()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.LIFT_FLOOR_MONITOR.get(),
                ctx -> new RendererTKClassicFloorMonitor()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.MLFM_ENTITY.get(),
                ctx -> new RenderMLFM()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.MITSUBISHI_STYLE_LIFT_BUTTONS_ENTITY.get(),
                context -> new RendererMitsubishiStyleLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.TK_STYLE_LIFT_BUTTONS_ENTITY.get(),
                context1 -> new RendererTKClassicLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.OTIS3_STYLE_LIFT_BUTTONS_ENTITY.get(),
                context -> new RendererOTIS3StyleLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.KONE_MONOSPACE_LIFT_BUTTONS_ENTITY.get(),
                context -> new RendererKoneMonospaceLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.OPAQUE_LIFT_DOOR_TILE_ENTITY.get(),
                RenderOpaqueLiftDoor::new
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.GLASS_LIFT_DOOR_TILE_ENTITY.get(),
                RenderGlassLiftDoor::new
        );
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client.player == null) return;

        if (client.screen == null) {
            BlockPos pendingFM = MtryumClient.getAndClearPendingFMScreenPos();
            if (pendingFM != null) {
                if (client.level != null) {
                    BlockEntity entity = client.level.getBlockEntity(pendingFM);
                    if (entity instanceof TKClassicFloorMonitorEntity) {
                        client.setScreen(new TKClassicFloorMonitorScreen(pendingFM));
                    }
                }
            }

            BlockPos pendingASP = MtryumClient.getAndClearPendingASPScreenPos();
            if (pendingASP != null) {
                if (client.level != null) {
                    BlockEntity entity = client.level.getBlockEntity(pendingASP);
                    if (entity instanceof LiftArrivalSoundPlayerEntity) {
                        client.setScreen(new LiftArrivalSoundPlayerScreen(pendingASP));
                    }
                }
            }
        }
    }
}
