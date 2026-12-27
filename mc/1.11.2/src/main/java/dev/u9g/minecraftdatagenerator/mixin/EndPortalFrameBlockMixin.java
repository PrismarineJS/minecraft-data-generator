package dev.u9g.minecraftdatagenerator.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.List;

@Mixin(EndPortalFrameBlock.class)
public class EndPortalFrameBlockMixin {
    /**
     * @author minecraft-data-generator contributors
     * @reason Return only the boxes for the requested frame state at its placed position.
     */
    @Overwrite()
    public void appendCollisionBoxes(BlockState state, World world, BlockPos pos, Box entityBox, List<Box> boxes, @Nullable Entity entity, boolean isActualState) {
        Box frame = EndPortalFrameBlockAccessor.portalFrame().offset(pos);
        if (frame.intersects(entityBox)) boxes.add(frame);
        if (state.get(EndPortalFrameBlock.EYE)) {
            Box eye = EndPortalFrameBlockAccessor.eye().offset(pos);
            if (eye.intersects(entityBox)) boxes.add(eye);
        }
    }
}
