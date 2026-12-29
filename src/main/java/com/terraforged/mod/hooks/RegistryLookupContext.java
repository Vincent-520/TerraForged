package com.terraforged.mod.hooks;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

public record RegistryLookupContext(HolderGetter.Provider delegate, RegistryAccess access) implements HolderGetter.Provider, RegistryContext {
    @Override
    public <T> Optional<? extends HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> key) {
        return delegate.lookup(key);
    }

    @Override
    public RegistryAccess terraforged$getRegistries() {
        return access;
    }

    @Override
    public void terraforged$setRegistries(RegistryAccess access) {
        throw new UnsupportedOperationException();
    }
}
