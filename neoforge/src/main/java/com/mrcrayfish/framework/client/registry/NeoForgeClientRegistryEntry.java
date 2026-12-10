package com.mrcrayfish.framework.client.registry;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class NeoForgeClientRegistryEntry<T> extends ClientRegistryEntry<T>
{
    NeoForgeClientRegistryEntry(Registry<?> registry, Identifier id, Supplier<T> valueSupplier)
    {
        super(registry, id, valueSupplier);
    }

    public static <T extends UnbakedModel> ClientRegistryEntry<UnbakedModelLoader<@NotNull T>> unbakedModelLoader(Identifier id, Supplier<UnbakedModelLoader<T>> factory)
    {
        return new NeoForgeClientRegistryEntry<>(NeoForgeClientRegistries.UNBAKED_MODEL_LOADER, id, factory);
    }
}
