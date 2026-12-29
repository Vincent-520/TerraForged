package com.terraforged.mod.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.terraforged.mod.worldgen.biome.SimulatedClimate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whether rain or snow is seen falling. See {@link SimulatedClimate}. */
@Mixin(ClientLevel.class)
public class MixinWeatherEffectRenderer {
    @ModifyExpressionValue(method = "getPrecipitationAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSeaLevel()I"))
    private int terraforged$coolingLevel(int seaLevel) {
        return SimulatedClimate.coolingLevel((Level) (Object) this, seaLevel);
    }
}
