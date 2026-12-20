//? if <1.20.5 {
/*package dev.u9g.minecraftdatagenerator.mixin;

import net.minecraft.block.Block;
import net.minecraft.item.MiningToolItem;
*///?}
//? if >=1.17 <1.19-alpha.19 {
/*import net.minecraft.tag.Tag;
*///?} elif >=1.19-alpha.19 <1.20 {
/*import net.minecraft.tag.TagKey;
*///?} elif >=1.20 <1.20.5 {
/*import net.minecraft.registry.tag.TagKey;
*///?}
//? if <1.20.5 {
/*import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

*///?}
//? if <1.17 {
/*import java.util.Set;

*///?}
//? if <1.20.5 {
/*@Mixin(MiningToolItem.class)
public interface MiningToolItemAccessor {

    @Accessor
*///?}
//? if <1.15 {
/*Set<Block> getEffectiveBlocks();
}
*///?} elif >=1.15 <1.17 {
/*Set<Block> getEffectiveBlocks();

    @Accessor
    float getMiningSpeed();
}
*///?} elif >=1.17 <1.19-alpha.19 {
/*Tag<Block> getEffectiveBlocks();

    @Accessor
    float getMiningSpeed();
}
*///?} elif >=1.19-alpha.19 <1.20.5 {
/*TagKey<Block> getEffectiveBlocks();

    @Accessor
    float getMiningSpeed();
}
*///?}
