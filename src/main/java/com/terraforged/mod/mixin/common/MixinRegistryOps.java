/*
 * MIT License
 *
 * Copyright (c) 2021 TerraForged
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.terraforged.mod.mixin.common;

import com.terraforged.mod.hooks.BuiltinHook;
import com.terraforged.mod.hooks.RegistryAccessUtil;
import com.terraforged.mod.hooks.RegistryLookupContext;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryDataLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(RegistryDataLoader.class)
public class MixinRegistryOps {
    @ModifyVariable(method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/List;Ljava/util/List;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static List<RegistryDataLoader.RegistryData<?>> extendRegistries(List<RegistryDataLoader.RegistryData<?>> registries) {
        return BuiltinHook.extend(registries);
    }

    @Inject(method = "createContext(Ljava/util/List;Ljava/util/List;)Lnet/minecraft/core/HolderGetter$Provider;", at = @At("RETURN"), cancellable = true)
    private static void captureContext(List<HolderLookup.RegistryLookup<?>> base, List<?> tasks, CallbackInfoReturnable<HolderGetter.Provider> cir) {
        var loading = tasks.stream().map(task -> ((RegistryLoaderAccessor) task).terraforged$getRegistry()).filter(r -> r instanceof HolderLookup.RegistryLookup<?>).map(r -> (HolderLookup.RegistryLookup<?>) r);
        var access = RegistryAccessUtil.fromLookups(Stream.concat(base.stream(), loading));
        cir.setReturnValue(new RegistryLookupContext(cir.getReturnValue(), access));
    }
}
