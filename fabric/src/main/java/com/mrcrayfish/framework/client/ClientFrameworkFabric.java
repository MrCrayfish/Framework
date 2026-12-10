package com.mrcrayfish.framework.client;

import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mrcrayfish.framework.FrameworkData;
import com.mrcrayfish.framework.api.LogicalEnvironment;
import com.mrcrayfish.framework.api.client.registry.FrameworkRenderPipeline;
import com.mrcrayfish.framework.api.util.TaskRunner;
import com.mrcrayfish.framework.client.model.FabricFrameworkBlockStateModel;
import com.mrcrayfish.framework.client.model.FrameworkBlockStateModel;
import com.mrcrayfish.framework.client.model.geometry.OpenModelGeometry;
import com.mrcrayfish.framework.config.ConfigWatcher;
import com.mrcrayfish.framework.platform.Services;
import com.mrcrayfish.framework.util.Utils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Objects;

/**
 * Author: MrCrayfish
 */
public class ClientFrameworkFabric implements ClientModInitializer
{
    public static final Identifier OPEN_MODEL_ID = Utils.rl("open_model");

    @Override
    public void onInitializeClient()
    {
        TaskRunner.setExecutor(LogicalEnvironment.CLIENT, Minecraft.getInstance());
        CustomUnbakedBlockStateModel.register(FrameworkBlockStateModel.ID, FabricFrameworkBlockStateModel.Unbaked.MAP_CODEC);
        UnbakedModelDeserializer.register(OpenModelGeometry.Loader.ID, new OpenModelGeometry.Loader());
        ModelLoadingPlugin.register(new FrameworkModelLoadingPlugin());
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Utils.rl("json_data_manager"), JsonDataManager.getInstance());
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            FrameworkData.setLoaded();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigWatcher.get().stop();
        });
        Services.REGISTRATION.getRegistryObjects(FrameworkRenderPipeline.class).forEach(pipeline -> {
            if(Objects.requireNonNull(pipeline) instanceof FrameworkRenderPipeline.Simple s) {
                RenderPassLayout[] layouts = s.layouts();
                if(layouts.length < 1) {
                    throw new IllegalStateException("A pipeline must have at least one RenderPassLayout");
                }
                RenderPassLayout[] additional = layouts.length > 1 ? ArrayUtils.subarray(layouts, 1, layouts.length) : new RenderPassLayout[0];
                RenderPipelines.precompiled(s.pipeline(), layouts[0], additional);
                return;
            }
            throw new IllegalStateException("Unexpected value: " + pipeline);
        });
    }
}
