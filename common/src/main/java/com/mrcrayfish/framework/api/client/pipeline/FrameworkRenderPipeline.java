package com.mrcrayfish.framework.api.client.pipeline;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mrcrayfish.framework.platform.ClientServices;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract sealed class FrameworkRenderPipeline<PARAM>
{
    public static FrameworkRenderPipeline.Simple simple(RenderPipeline pipeline, RenderPassLayout... layouts)
    {
        return new Simple(pipeline, layouts);
    }

    public static Oit.Builder oitBuilder(Identifier id)
    {
        return new Oit.Builder(id);
    }

    public abstract CompiledRenderPipeline compiled(PARAM param);

    public static final class Simple extends FrameworkRenderPipeline<RenderPassLayout.Subpass>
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

    public static final class Oit extends FrameworkRenderPipeline<OitStage>
    {
        private final Identifier id;
        private final Supplier<RenderPipeline.Builder> builder;
        private final @Nullable Consumer<RenderPipeline.Builder> oitSetup;
        private final @Nullable Consumer<RenderPipeline.Builder> nonOitSetup;
        private final @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup;
        private final @Nullable String locationPostfix;

        private Oit(Identifier id, Supplier<RenderPipeline.Builder> builder, @Nullable Consumer<RenderPipeline.Builder> oitSetup, @Nullable Consumer<RenderPipeline.Builder> nonOitSetup, @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup, @Nullable String locationPostfix)
        {
            this.id = id;
            this.builder = builder;
            this.oitSetup = oitSetup;
            this.nonOitSetup = nonOitSetup;
            this.oitAccumulateSetup = oitAccumulateSetup;
            this.locationPostfix = locationPostfix;
        }

        public Function<@Nullable OitStage, RenderPipeline> function()
        {
            return s -> RenderPipelines.dynamicPipeline(s, this.id.toShortString(), stage -> {
                var pipelineBuilder = this.builder.get();
                return ClientServices.CLIENT.finishOitPipeline(
                    this.id,
                    pipelineBuilder,
                    stage,
                    this.oitSetup,
                    this.nonOitSetup,
                    this.oitAccumulateSetup,
                    this.locationPostfix
                );
            });
        }

        @Override
        public CompiledRenderPipeline compiled(OitStage stage)
        {
            return RenderSystem.getCompiledPipeline(this.function().apply(stage), stage.subpass());
        }

        public static class Builder
        {
            private final Identifier id;
            private Supplier<RenderPipeline.Builder> builder;
            private @Nullable Consumer<RenderPipeline.Builder> oitSetup;
            private @Nullable Consumer<RenderPipeline.Builder> nonOitSetup;
            private @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup;
            private @Nullable String locationPostfix;

            private Builder(Identifier id)
            {
                this.id = id;
            }

            public Builder setup(Supplier<RenderPipeline.Builder> builder)
            {
                this.builder = builder;
                return this;
            }

            public Builder oitSetup(Consumer<RenderPipeline.Builder> oitSetup)
            {
                this.oitSetup = oitSetup;
                return this;
            }

            public Builder nonOitSetup(Consumer<RenderPipeline.Builder> nonOitSetup)
            {
                this.nonOitSetup = nonOitSetup;
                return this;
            }

            public Builder oitAccumulateSetup(Consumer<RenderPipeline.Builder> oitAccumulateSetup)
            {
                this.oitAccumulateSetup = oitAccumulateSetup;
                return this;
            }

            public Builder locationPostfix(String locationPostfix)
            {
                this.locationPostfix = locationPostfix;
                return this;
            }

            public Oit build()
            {
                Preconditions.checkNotNull(this.builder, "Missing setup function");
                return new Oit(this.id, this.builder, this.oitSetup, this.nonOitSetup, this.oitAccumulateSetup, this.locationPostfix);
            }
        }
    }
}
