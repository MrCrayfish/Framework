package com.mrcrayfish.framework.platform;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mrcrayfish.framework.api.client.model.FabricModelResource;
import com.mrcrayfish.framework.api.client.model.FrameworkModelBaker;
import com.mrcrayfish.framework.api.client.model.FrameworkModelResource;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.framework.platform.services.IClientHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.impl.client.particle.FabricSpriteSetImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Author: MrCrayfish
 */
public class FabricClientHelper implements IClientHelper
{
    private static final JsonDeserializer<CuboidModelElement> BLOCK_PART_DESERIALIZER = createBlockElementDeserializerInstance();

    @Override
    public CuboidModelElement deserializeBlockElement(JsonElement element, JsonDeserializationContext context)
    {
        return BLOCK_PART_DESERIALIZER.deserialize(element, CuboidModelElement.class, context);
    }

    @Override
    public <T> T getStandaloneModel(FrameworkModelResource<T> resource)
    {
        return Minecraft.getInstance().getModelManager().getModel(((FabricModelResource<T>) resource).extraModelKey());
    }

    @Override
    public <T> FrameworkModelResource<T> createModelResource(Identifier id, FrameworkModelBaker<T> baker)
    {
        return new FabricModelResource<>(id, baker);
    }

    @Override
    public void setScrollingState(AbstractSelectionList<?> list, boolean state)
    {
        list.scrolling = state;
    }

    @Override
    public RenderPipeline finishOitPipeline(Identifier id, RenderPipeline.Builder pipelineBuilder, @Nullable OitStage stage, @Nullable Consumer<RenderPipeline.Builder> oitSetup, @Nullable Consumer<RenderPipeline.Builder> nonOitSetup, @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup, @Nullable String locationPostfix)
    {
        String key = id.toShortString().replace(":", "_"); // Fabric things.............
        return RenderPipelines.finishDynamicPipeline(pipelineBuilder, key, stage != null, stage, nonOitSetup, oitSetup, oitAccumulateSetup, locationPostfix);
    }

    @Override
    public <T extends ParticleOptions, P extends ParticleType<T>> ParticleProvider<@NotNull T> createParticleProvider(RegistryEntry<P> entry, Function<SpriteSet, ParticleProvider<T>> factory)
    {
        var spriteSet = new ParticleResources.MutableSpriteSet();
        ResourceKey<@NotNull ParticleProvider<?>> key = ResourceKey.create(ClientRegistries.PARTICLE_PROVIDER, entry.getId());
        ParticleResources.SPRITE_SETS.put(key, spriteSet);
        //noinspection UnstableApiUsage
        return factory.apply(new FabricSpriteSetImpl(spriteSet));
    }

    @SuppressWarnings("unchecked")
    private static JsonDeserializer<CuboidModelElement> createBlockElementDeserializerInstance()
    {
        try
        {
            Class<?> innerClass = Class.forName(CuboidModelElement.class.getName() + "$Deserializer");
            Constructor<?> constructor = innerClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (JsonDeserializer<CuboidModelElement>) constructor.newInstance();
        }
        catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
}
