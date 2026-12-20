package dev.u9g.minecraftdatagenerator.mixin;

import dev.u9g.minecraftdatagenerator.MinecraftDataGenerator;
import dev.u9g.minecraftdatagenerator.util.DGU;
import net.minecraft.MinecraftVersion;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftDedicatedServer.class)
public class ReadyMixin {
    //? if <1.21 {
    /*@Inject(method = "setupServer()Z", at = @At("HEAD"))
    private void constructor(CallbackInfoReturnable<Boolean> cir) {
        ((MinecraftDedicatedServer) (Object) this).setServerPort(0);
    }
    *///?}

    @Inject(method = "setupServer()Z", at = @At("TAIL"))
    private void init(CallbackInfoReturnable<Boolean> cir) {
        MinecraftDataGenerator.start(
                //? if <1.16 {
                /*MinecraftVersion.create().getName(),
                DGU.getCurrentlyRunningServer().getRunDirectory().toPath()
                *///?} elif 1.16 {
                /*MinecraftVersion.field_25319.getName(),
                DGU.getCurrentlyRunningServer().getRunDirectory().toPath()
                *///?} elif 1.17 {
                /*MinecraftVersion.GAME_VERSION.getName(),
                DGU.getCurrentlyRunningServer().getRunDirectory().toPath()
                *///?} elif >=1.18 <1.21 {
                /*MinecraftVersion.CURRENT.getName(),
                DGU.getCurrentlyRunningServer().getRunDirectory().toPath()
                *///?} else {
                MinecraftVersion.CURRENT.getName(),
                DGU.getCurrentlyRunningServer().getRunDirectory()
                //?}
        );
    }
}
