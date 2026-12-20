//? if >=1.8.9 {
package dev.u9g.minecraftdatagenerator.mixin;

import net.minecraft.entity.effect.StatusEffect;
//?}
//? if 1.8.9 {
/*import net.minecraft.util.Identifier;
*///?}
//? if >=1.8.9 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//?}
//? if 1.8.9 {
/*import java.util.Map;

*///?}
//? if >=1.8.9 {
@Mixin(StatusEffect.class)
public interface StatusEffectAccessor {
//?}
    //? if 1.8.9 {
    /*@Accessor("STATUS_EFFECTS_BY_ID")
    static Map<Identifier, StatusEffect> STATUS_EFFECTS_BY_ID() {
        throw new IllegalStateException();
    }

    *///?}
//? if >=1.8.9 {
    @Accessor("negative")
    boolean negative();
}
//?}
