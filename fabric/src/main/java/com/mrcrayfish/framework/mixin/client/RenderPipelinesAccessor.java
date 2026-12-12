package com.mrcrayfish.framework.mixin.client;

import com.mojang.blaze3d.pipeline.PipelineCache;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor
{
    @Accessor("STATIC_PIPELINES_TO_PRECOMPILE")
    static Set<PipelineCache.Key> getStaticPipelines()
    {
        throw new AssertionError();
    }

    @Accessor("STATIC_PIPELINES_TO_PRECOMPILE_INIT")
    static Set<PipelineCache.Key> getStaticPipelinesInit()
    {
        throw new AssertionError();
    }

    @Mutable
    @Accessor("STATIC_PIPELINES_TO_PRECOMPILE")
    static void setStaticPipelines(Set<PipelineCache.Key> keys)
    {
        throw new AssertionError();
    }

    @Mutable
    @Accessor("STATIC_PIPELINES_TO_PRECOMPILE_INIT")
    static void setStaticPipelinesInit(Set<PipelineCache.Key> keys)
    {
        throw new AssertionError();
    }
}
