//? if >=1.11.2 <1.13 {
/*package dev.u9g.minecraftdatagenerator.mixin;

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
    @Overwrite()
    public void appendCollisionBoxes(BlockState state, World world, BlockPos pos, Box entityBox, List<Box> boxes, @Nullable Entity entity, boolean isActualState) {
        boxes.add(EndPortalFrameBlockAccessor.portalFrame());
        boxes.add(EndPortalFrameBlockAccessor.eye());
    }
}
*///?}
