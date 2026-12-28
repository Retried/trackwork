package edn.stratodonut.trackwork.tracks.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import edn.stratodonut.trackwork.client.TrackworkPartialModels;
import edn.stratodonut.trackwork.tracks.blocks.OleoWheelBlock;
import edn.stratodonut.trackwork.tracks.blocks.OleoWheelBlock.VisualVariant;
import edn.stratodonut.trackwork.tracks.blocks.OleoWheelBlockEntity;
import com.simibubi.create.foundation.render.CachedBufferer;
import com.simibubi.create.foundation.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.*;

import static org.valkyrienskies.mod.common.util.VectorConversionsMCKt.toJOMLF;
import static org.valkyrienskies.mod.common.util.VectorConversionsMCKt.toMinecraft;

public class OleoWheelRenderer extends SafeBlockEntityRenderer<OleoWheelBlockEntity> {
    public OleoWheelRenderer(BlockEntityRendererProvider.Context context) {
        // DO NOTHING
    }

    @Override
    protected void renderSafe(OleoWheelBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource bufferSource, int light, int overlay) {
        BlockState state = be.getBlockState();
        float angleForBE = be.getFreeWheelAngle(partialTicks);
        Direction trackDir = state.getValue(OleoWheelBlock.AXLE_FACING);

        float axisMult = (trackDir.getAxis() == Direction.Axis.X) ? 1 : -1;

        float horizontalOffset = be.getPointHorizontalOffset();
        float axialOffset = be.getPointAxialOffset();

        boolean springFlip = trackDir.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
        if (!springFlip)
            angleForBE *= -1;
        else {
            horizontalOffset *= -1;
            axialOffset *= -1;
        }

        float wheelTravel = be.getWheelTravel(partialTicks) - be.getWheelRadius();

        Vector3fc strutDir = toJOMLF(state.getValue(OleoWheelBlock.STRUT_FACING).getNormal()).negate();
        Vector3fc axleDir = toJOMLF(state.getValue(OleoWheelBlock.AXLE_FACING).getNormal());
        Vector3fc crossDir = strutDir.cross(axleDir, new Vector3f());

        Quaternionf quat = new Quaternionf()
                .setFromNormalized(new Matrix3f(crossDir, strutDir, axleDir)).normalize();

        Quaternion rotation = toMinecraft(quat);

        VisualVariant v = state.getValue(OleoWheelBlock.VISUAL_VARIANT);

        float strutOffset = 0;
        if (v == VisualVariant.single) {
            strutOffset = 6/16f;
        }

        SuperByteBuffer strut_upper = CachedBufferer.partial(TrackworkPartialModels.OLEO_STRUT_UPPER, state);
        strut_upper.centre()
                .multiply(rotation)
                .translate(horizontalOffset * -axisMult, 0, axialOffset + strutOffset)
                .unCentre();
        strut_upper.light(light)
                .renderInto(ms, bufferSource.getBuffer(RenderType.cutout()));

        SuperByteBuffer strut_lower = CachedBufferer.partial(TrackworkPartialModels.OLEO_STRUT_LOWER, state);
        strut_lower.centre()
                .multiply(rotation)
                .translate(horizontalOffset * -axisMult, -wheelTravel - 0.5 + 0.5, axialOffset + strutOffset)
                .unCentre();
        strut_lower.light(light)
                .renderInto(ms, bufferSource.getBuffer(RenderType.cutout()));

        SuperByteBuffer wheels = CachedBufferer.partial(
                (v == VisualVariant.single) ? TrackworkPartialModels.OLEO_WHEEL_SINGLE : TrackworkPartialModels.OLEO_WHEEL_TWIN,
                state
        );
        wheels.centre()
                .multiply(rotation)
                .translate(horizontalOffset * -axisMult, -wheelTravel - 0.5, axialOffset)
                .rotateY(be.getSteeringValue() * 30)
                .rotateZ(-angleForBE)
                .unCentre();

        wheels.light(light)
                .renderInto(ms, bufferSource.getBuffer(RenderType.cutout()));
    }
}
