package com.mrcrayfish.framework.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mrcrayfish.framework.client.ClientFrameworkFabric;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin
{
    @Inject(method = "dynamicPipelinesToPrecompile", at = @At(value = "RETURN"))
    private static void framework$AddOitPipelines(ShaderManager.PipelineCompilationContext context, CallbackInfoReturnable<Stream<PipelineCache.Key>> cir, @Local(name = "dynamicPipelines") List<PipelineCache.Key> keys, @Local(name = "improvedTransparency") boolean transparency)
    {
        ClientFrameworkFabric.OIT_PIPELINES.forEach(oit -> {
            RenderPipelines.precompiledOitPipelines(keys, oit.function(), transparency);
        });
    }
}
