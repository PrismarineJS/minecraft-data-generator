//? if >=1.8.9 <1.13 {
/*package dev.u9g.minecraftdatagenerator.mixin;

import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

*///?}
//? if 1.8.9 {
/*import java.util.Set;

*///?}
//? if >=1.8.9 <1.13 {
/*@Mixin(Biome.class)
public interface BiomeAccessor {
*///?}
    //? if 1.8.9 {
    /*@Accessor("BIOMESET")
    static Set<Biome> BIOMESET() {
        throw new IllegalStateException();
    }

    *///?}
//? if >=1.8.9 <1.13 {
/*@Accessor("waterColor")
    int waterColor();

    @Accessor("name")
    String name();
}
*///?}
