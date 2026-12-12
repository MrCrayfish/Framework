package com.mrcrayfish.framework.platform.services;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mrcrayfish.framework.api.client.model.FrameworkModelBaker;
import com.mrcrayfish.framework.api.client.model.FrameworkModelResource;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Author: MrCrayfish
 */
public interface IClientHelper
{
    /**
     * Platform specific method to deserialize a block element instance
     *
     * @param element the json element of the block element
     * @param context the gson deserialization context
     * @return a block element instance
     */
    CuboidModelElement deserializeBlockElement(JsonElement element, JsonDeserializationContext context);

    /**
     * Gets a BakedModel in the ModelManager using a ModelIdentifier
     *
     * @param key the identifier of the baked model
     * @return the baked model or missing model if location doesn't exist
     */
    <T> T getStandaloneModel(FrameworkModelResource<T> key);

    /**
     *
     * @param id
     * @param baker
     * @return
     * @param <T>
     */
    <T> FrameworkModelResource<T> createModelResource(Identifier id, FrameworkModelBaker<T> baker);

    /**
     * Sets the scrolling state of AbstractSelectionList. This field is private, so field is exposed
     * using AW/AT on subprojects.
     *
     * @param list  the AbstractSelectionList to update
     * @param state the new scrolling state
     */
    void setScrollingState(AbstractSelectionList<?> list, boolean state);

    /**
     * Call to platform to finish an oit pipeline since the method is not accessible without
     * reflection, however NeoForge and Fabric expose it by default.
     *
     * @param id                 the id of the oit pipeline
     * @param pipelineBuilder    the render pipeline builder
     * @param stage              the oit stage or null
     * @param oitSetup           an optional setup when improved transparency is active
     * @param nonOitSetup        an optional setup when improved transparency is disabled
     * @param oitAccumulateSetup an optional setup for the accumulate stage of oit
     * @param locationPostfix    an optional string to append the location when building the pipeline
     * @return a finalised {@link RenderPipeline} instance
     */
    RenderPipeline finishOitPipeline(Identifier id, RenderPipeline.Builder pipelineBuilder, @Nullable OitStage stage, @Nullable Consumer<RenderPipeline.Builder> oitSetup, @Nullable Consumer<RenderPipeline.Builder> nonOitSetup, @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup, @Nullable String locationPostfix);

    <T extends ParticleOptions, P extends ParticleType<T>> ParticleProvider<@NotNull T> createParticleProvider(RegistryEntry<P> entry, Function<SpriteSet, ParticleProvider<T>> factory);
}
