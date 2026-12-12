package com.mrcrayfish.framework.client;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mrcrayfish.framework.mixin.client.RenderPipelinesAccessor;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public interface UpdatableRenderPipelines
{
    static void unlockStaticPipelines(Consumer<Set<PipelineCache.Key>> keyConsumer)
    {
        Set<PipelineCache.Key> keys = new HashSet<>();
        if(RenderPipelinesAccessor.getStaticPipelinesInit() != null)
        {
            keys.addAll(RenderPipelinesAccessor.getStaticPipelinesInit());
        }
        RenderPipelinesAccessor.setStaticPipelinesInit(keys);
        keyConsumer.accept(keys);
        RenderPipelinesAccessor.setStaticPipelines(keys);
        RenderPipelinesAccessor.setStaticPipelinesInit(null);
    }
}
