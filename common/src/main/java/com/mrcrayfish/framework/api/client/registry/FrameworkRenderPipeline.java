package com.mrcrayfish.framework.api.client.registry;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;

public abstract sealed class FrameworkRenderPipeline
{
    public static Simple simple(RenderPipeline pipeline, RenderPassLayout... layouts)
    {
        return new Simple(pipeline, layouts);
    }

    public abstract CompiledRenderPipeline compiled(RenderPassLayout.Subpass subpass);

    public static final class Simple extends FrameworkRenderPipeline
    {
        private final RenderPipeline pipeline;
        private final RenderPassLayout[] layouts;

        private Simple(RenderPipeline pipeline, RenderPassLayout... layouts)
        {
            this.pipeline = pipeline;
            this.layouts = layouts;
        }

        public RenderPipeline pipeline()
        {
            return this.pipeline;
        }

        public RenderPassLayout[] layouts()
        {
            return this.layouts;
        }

        @Override
        public CompiledRenderPipeline compiled(RenderPassLayout.Subpass subpass)
        {
            return RenderSystem.getCompiledPipeline(this.pipeline, subpass);
        }
    }
}
