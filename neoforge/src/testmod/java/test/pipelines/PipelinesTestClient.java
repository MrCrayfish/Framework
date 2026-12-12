package test.pipelines;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import com.mrcrayfish.framework.api.client.pipeline.FrameworkRenderPipeline;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Optional;

@RegistryContainer(clientOnly = true)
@EventBusSubscriber(modid = "pipelines_test", value = Dist.CLIENT)
public class PipelinesTestClient
{
    public static final FrameworkRenderPipeline.Simple MY_SIMPLE_PIPELINE = FrameworkRenderPipeline.simple(
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation("pipeline/entity_outline_blit")
            .withVertexShader("core/screentriangle")
            .withFragmentShader("core/blit_screen")
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ENTITY_OUTLINE_BLIT), 7))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build(),
        RenderPassLayouts.COLOR_DEPTH);

    public static final FrameworkRenderPipeline.Oit MY_OIT_PIPELINE = FrameworkRenderPipeline.oitBuilder(Identifier.fromNamespaceAndPath("pipelines_test", "oit_test"))
        .setup(() -> RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/world_border")
            .withFragmentShader("core/world_border")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS))
        .oitSetup(builder -> builder
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withShaderDefine("OIT_ADDITIVE"))
        .nonOitSetup(builder -> builder
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(BlendFunction.OVERLAY))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true)))
        .build();
}
