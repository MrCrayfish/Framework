package com.mrcrayfish.framework.api.client.registry;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.framework.api.registry.WrappedRegistry;
import com.mrcrayfish.framework.platform.ClientServices;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

@ApiStatus.NonExtendable
public class ClientRegistryEntry<T> extends RegistryEntry<T>
{
    @SuppressWarnings("unchecked")
    protected ClientRegistryEntry(Registry<?> registry, Identifier key, Supplier<T> valueSupplier)
    {
        this((WrappedRegistry<T>) WrappedRegistry.wrapVanilla(registry), key, valueSupplier);
    }

    @SuppressWarnings("unchecked")
    protected ClientRegistryEntry(Registry<?> registry, ResourceKey<?> key, Supplier<T> valueSupplier)
    {
        this((WrappedRegistry<T>) WrappedRegistry.wrapVanilla(registry), (ResourceKey<@NotNull T>) key, valueSupplier);
    }

    protected ClientRegistryEntry(WrappedRegistry<T> registry, Identifier key, Supplier<T> valueSupplier)
    {
        this(registry, ResourceKey.create(registry.getKey(), key), valueSupplier);
    }

    protected ClientRegistryEntry(WrappedRegistry<T> registry, ResourceKey<@NotNull T> key, Supplier<T> valueSupplier)
    {
        super(registry, key, valueSupplier);
    }

    public static <T extends BlockEntity, S extends BlockEntityRenderState> ClientRegistryEntry<BlockEntityRendererProvider<@NotNull T, @NotNull S>> blockEntityRendererProvider(RegistryEntry<BlockEntityType<@NotNull T>> entry, Supplier<BlockEntityRendererProvider<@NotNull T, @NotNull S>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, entry.getId(), factory);
    }

    public static <T extends Entity> ClientRegistryEntry<EntityRendererProvider<@NotNull T>> entityRendererProvider(RegistryEntry<EntityType<@NotNull T>> entry, Supplier<EntityRendererProvider<@NotNull T>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.ENTITY_RENDERER, entry.getId(), factory);
    }

    public static <T extends ItemModel.Unbaked> ClientRegistryEntry<MapCodec<@NotNull T>> itemModelType(Identifier id, Supplier<MapCodec<@NotNull T>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.ITEM_MODEL_TYPE, id, factory);
    }

    public static <T extends ItemTintSource> ClientRegistryEntry<MapCodec<@NotNull T>> itemTintSourceType(Identifier id, Supplier<MapCodec<@NotNull T>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, id, factory);
    }

    public static <T extends AbstractContainerMenu, S extends Screen & MenuAccess<@NotNull T>> ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull T, @NotNull S>> menuScreen(RegistryEntry<MenuType<@NotNull T>> entry, Supplier<MenuScreens.ScreenConstructor<@NotNull T, @NotNull S>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.MENU_SCREEN, entry.getId(), factory);
    }

    public static <T extends ParticleOptions, P extends ParticleType<@NotNull T>> ClientRegistryEntry<ParticleProvider<@NotNull T>> particleProvider(RegistryEntry<P> entry, Supplier<ParticleProvider<@NotNull T>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.PARTICLE_PROVIDER, entry.getId(), factory);
    }

    public static <T extends ParticleOptions, P extends ParticleType<@NotNull T>> ClientRegistryEntry<ParticleProvider<@NotNull T>> particleProvider(RegistryEntry<P> entry, Function<SpriteSet, ParticleProvider<@NotNull T>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.PARTICLE_PROVIDER, entry.getId(), () -> {
            return ClientServices.CLIENT.createParticleProvider(entry, factory);
        });
    }

    public static <T, U extends SpecialModelRenderer.Unbaked<@NotNull T>> ClientRegistryEntry<MapCodec<@NotNull U>> specialModelRendererType(Identifier id, Supplier<MapCodec<@NotNull U>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, id, factory);
    }

    public static <T extends SpriteSource> ClientRegistryEntry<MapCodec<@NotNull T>> spriteSource(Identifier id, Supplier<MapCodec<@NotNull T>> factory)
    {
        return new ClientRegistryEntry<>(BuiltInClientRegistries.SPRITE_SOURCE_TYPE, id, factory);
    }
}
