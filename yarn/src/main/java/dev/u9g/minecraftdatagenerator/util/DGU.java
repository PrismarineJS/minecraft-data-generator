package dev.u9g.minecraftdatagenerator.util;

import net.fabricmc.loader.api.FabricLoader;
//? if <1.15 {
/*import net.minecraft.item.ItemConvertible;
*///?} elif 1.15 {
/*import net.minecraft.item.Item;
*///?}
//? if <1.16 {
/*import net.minecraft.item.ItemStack;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Language;
import net.minecraft.world.World;
//? if <1.16 {
/*import net.minecraft.world.dimension.DimensionType;
*///?}
//? if <1.17 {
/*import org.jetbrains.annotations.NotNull;
*///?}

public class DGU {
    @SuppressWarnings("deprecation")
    public static MinecraftServer getCurrentlyRunningServer() {
        return (MinecraftServer) FabricLoader.getInstance().getGameInstance();
    }

    public static String translateText(String translationKey) {
    //? if <1.16 {
    /*return Language.getInstance().translate(translationKey);
    }

    @NotNull
    *///?} elif 1.16 {
    /*return Language.getInstance().get(translationKey);
    }

    @NotNull
    *///?} else {
        return Language.getInstance().get(translationKey);
    }

    //?}
    public static World getWorld() {
//? if <1.15 {
/*return getCurrentlyRunningServer().getWorld(DimensionType.OVERWORLD);
    }

    public static ItemStack stackFor(ItemConvertible ic) {
        return new ItemStack(ic);
    }
}
*///?} elif 1.15 {
/*return getCurrentlyRunningServer().getWorld(DimensionType.OVERWORLD);
    }

    public static ItemStack asStack(Item item) {
        return new ItemStack(item);
    }
}
*///?} else {
        return getCurrentlyRunningServer().getOverworld();
    }
}
//?}
