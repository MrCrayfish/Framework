package com.mrcrayfish.framework.platform;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mrcrayfish.framework.api.client.model.FrameworkModelBaker;
import com.mrcrayfish.framework.api.client.model.FrameworkModelResource;
import com.mrcrayfish.framework.api.client.model.NeoForgeModelResource;
import com.mrcrayfish.framework.platform.services.IClientHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Author: MrCrayfish
 */
public class NeoForgeClientHelper implements IClientHelper
{
    private static final CuboidModelElement.Deserializer BLOCK_PART_DESERIALIZER = new CuboidModelElement.Deserializer();

    @Override
    public CuboidModelElement deserializeBlockElement(JsonElement element, JsonDeserializationContext context)
    {
        return BLOCK_PART_DESERIALIZER.deserialize(element, CuboidModelElement.class, context);
    }

    @Override
    public <T> T getStandaloneModel(FrameworkModelResource<T> resource)
    {
        return Minecraft.getInstance().getModelManager().getStandaloneModel(((NeoForgeModelResource<T>) resource).standaloneKey());
    }

    @Override
    public <T> FrameworkModelResource<T> createModelResource(Identifier id, FrameworkModelBaker<T> baker)
    {
        return new NeoForgeModelResource<>(id, baker);
    }

    @Override
    public void setScrollingState(AbstractSelectionList<?> list, boolean state)
    {
        list.scrolling = state;
    }

    @Override
    public RenderPipeline finishOitPipeline(Identifier id, RenderPipeline.Builder pipelineBuilder, @Nullable OitStage stage, @Nullable Consumer<RenderPipeline.Builder> oitSetup, @Nullable Consumer<RenderPipeline.Builder> nonOitSetup, @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup, @Nullable String locationPostfix)
    {
        return RenderPipelines.finishDynamicPipeline(pipelineBuilder, id, stage != null, stage, nonOitSetup, oitSetup, oitAccumulateSetup, locationPostfix);
    }
}
