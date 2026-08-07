package dev.yomi.mtryum.render;

import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.block.KoneMonospaceLiftButtonsBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

public class RendererKoneMonospaceLiftButtons extends RendererAbstractLiftButtons<KoneMonospaceLiftButtonsBlockEntity> {

    private static final ResourceLocation KONE_BUTTON_NORMAL = new ResourceLocation(Mtryum.MOD_ID, "textures/button/kone_normal.png");
    private static final ResourceLocation KONE_BUTTON_PRESSED = new ResourceLocation(Mtryum.MOD_ID, "textures/button/kone_pressed.png");
    private static final ResourceLocation MONOSPACE_ARROW = new ResourceLocation(Mtryum.MOD_ID, "textures/arrow/monospace_arrow.png");

    public RendererKoneMonospaceLiftButtons() {
        super();

        this.buttonNormalTexture = KONE_BUTTON_NORMAL;
        this.buttonPressedTexture = KONE_BUTTON_PRESSED;
        this.arrowTexture = MONOSPACE_ARROW;
        this.floorNumberColor = 0xFFFFFFFF;
        this.arrowColor = 0xFFFFFFFF;
        this.buttonTintColor = 0xFFFFFF;
        this.fontName = "kone-57-segment-lcd";
        this.defaultFloorText = "--";
        this.baseYOffset = -0.135f;
        this.floorNumberY = 0.78f;
        this.floorNumberXOffset = 0.5f;
        this.arrowY = 0.88f;
        this.buttonUpY = 0.48f;
        this.buttonDownY = 0.35f;
        this.buttonSize = 0.068f;
        this.arrowWidth = 0.125f;
        this.arrowHeight = 0.125f;
        this.depthOffset = 0.002f;
        this.floorScaleTwoChars = 0.001f;
        this.floorScaleThreeChars = 0.00085f;
        this.floorScaleExtraReduction = 0.0001f;
        this.floorScaleMin = 0.0001f;
        this.arrowScale = 0.0008f;
        this.arrowRenderMode = ArrowRenderMode.TEXTURE;
        this.singleButtonOffset = 0.06f;
        this.enableCustomSpacing = true;
        this.characterSpacing = 2.0f;
        this.letterSpacingFactor = 1.0f;

        this.linkR = 255;
        this.linkG = 140;
        this.linkB = 0;

        // 双电梯参数
        this.dualDisplayOffset = 0.095f;
        this.dualFloorScaleTwoChars = 0.0009f;
        this.dualFloorScaleThreeChars = 0.00085f;
        this.dualFloorScaleExtraReduction = 0.0001f;
        this.dualFloorScaleMin = 0.0001f;
        this.dualArrowScale = 0.0008f;
        this.dualArrowWidth = 0.125f;
        this.dualArrowHeight = 0.125f;
    }

    @NotNull
    @Override
    protected String getFacingPropertyName() {
        return "facing";
    }

    @Override
    protected Direction getFacingFromState(BlockState state) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        return super.getFacingFromState(state);
    }
}