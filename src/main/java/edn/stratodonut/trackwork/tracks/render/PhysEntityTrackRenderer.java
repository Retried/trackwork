package edn.stratodonut.trackwork.tracks.render;

import com.jozufozu.flywheel.backend.Backend;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import edn.stratodonut.trackwork.TrackworkConfigs;
import edn.stratodonut.trackwork.client.TrackworkPartialModels;
import edn.stratodonut.trackwork.tracks.blocks.PhysEntityTrackBlockEntity;
import edn.stratodonut.trackwork.tracks.blocks.TrackBaseBlock;
import com.simibubi.create.foundation.utility.AnimationTickHolder;
import com.simibubi.create.foundation.render.CachedBufferer;
import com.simibubi.create.foundation.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class PhysEntityTrackRenderer extends KineticBlockEntityRenderer<PhysEntityTrackBlockEntity> {

    public PhysEntityTrackRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    protected void renderSafe(PhysEntityTrackBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

        // The super method leaves the shaft to an instance when instancing is on, but there is none for this block
        if (Backend.canUseInstancing(be.getLevel())) {
            BlockState shaftState = getRenderedBlockState(be);
            RenderType type = getRenderType(be, shaftState);
            if (type != null)
                renderRotatingBuffer(be, getRotatedModel(be, shaftState), ms, buffer.getBuffer(type), light);
        }

        BlockState state = be.getBlockState();
        Direction.Axis rotationAxis = getRotationAxisOf(be);
        BlockPos visualPos = be.getBlockPos();
        float angleForBE = getAngleForBE(be, visualPos, rotationAxis);
        Direction.Axis trackAxis = state.getValue(TrackBaseBlock.AXIS);

        if (trackAxis == Direction.Axis.X)
            angleForBE *= -1;

        SuperByteBuffer cogs = be.getWheelRadius() < 0.6f ?
                CachedBufferer.partial(TrackworkPartialModels.COGS, state) :
                be.getWheelRadius() > 0.8f ? CachedBufferer.partial(TrackworkPartialModels.LARGE_COGS, state) :
                    CachedBufferer.partial(TrackworkPartialModels.MED_COGS, state);
        cogs.centre()
                .rotateY(trackAxis == Direction.Axis.X ? 0 : 90)
                .rotateX(-angleForBE)
                .translate(0, 9 / 16f, 0)
                .unCentre();

        cogs.light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        if (be.getAssembled()) TrackBeltRenderer.renderBelt(be, partialTicks, ms, buffer, light, new TrackBeltRenderer.ScalableScroll(be, (float) (be.getSpeed() * (be.getWheelRadius() / 0.5)), trackAxis));
    }

    public static float getAngleForBE(KineticBlockEntity be, final BlockPos pos, Direction.Axis axis) {
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float offset = getRotationOffsetForPosition(be, pos, axis);
        return (time * be.getSpeed() * 3f / 10 + offset) % 360;
    }

    @Override
    protected BlockState getRenderedBlockState(PhysEntityTrackBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }

    @Override
    public int getViewDistance() {
        return TrackworkConfigs.client().trackRenderDist.get();
    }
}
