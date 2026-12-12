package com.mrcrayfish.framework.client;

import com.mrcrayfish.framework.Constants;
import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.framework.api.LogicalEnvironment;
import com.mrcrayfish.framework.api.client.model.NeoForgeModelResource;
import com.mrcrayfish.framework.api.client.pipeline.FrameworkRenderPipeline;
import com.mrcrayfish.framework.api.util.TaskRunner;
import com.mrcrayfish.framework.client.model.StandaloneModelManager;
import com.mrcrayfish.framework.platform.Services;
import com.mrcrayfish.framework.platform.network.NeoForgeNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Author: MrCrayfish
 */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class ClientFrameworkNeoForge
{
    @SubscribeEvent
    private static void onClientSetup(FMLClientSetupEvent event)
    {
        TaskRunner.setExecutor(LogicalEnvironment.CLIENT, Minecraft.getInstance());
        NeoForge.EVENT_BUS.register(new ClientNeoForgeEvents());
        NeoForge.EVENT_BUS.register(new ClientOverlayEvents());
    }

    @SubscribeEvent
    private static void registerKeyMappings(RegisterKeyMappingsEvent event)
    {
        Services.REGISTRATION.getRegistryObjects(KeyMapping.class).forEach(event::register);
    }

    @SubscribeEvent
    private static void registerReloadListener(AddClientReloadListenersEvent event)
    {
        event.addListener(JsonDataManager.ID, JsonDataManager.getInstance());
    }

    @SubscribeEvent
    private static void onRegisterAdditionalModels(ModelEvent.RegisterStandalone event)
    {
        StandaloneModelManager.getInstance().load(resource -> {
            resource.clearCache(); // Make sure models are reset
            registerStandaloneModel(event::register, (NeoForgeModelResource<?>) resource);
        });
    }

    // Fighting generics one method at a time
    private static <T> void registerStandaloneModel(BiConsumer<StandaloneModelKey<T>, UnbakedStandaloneModel<T>> consumer, NeoForgeModelResource<T> key)
    {
        consumer.accept(key.standaloneKey(), key.unbakedModel());
    }

    /*@SubscribeEvent
    private static void onRegisterItemModels(RegisterItemModelsEvent event)
    {
        event.register(FrameworkItemModel.ID, FrameworkItemModel.Unbaked.MAP_CODEC);
    }

    @SubscribeEvent
    private static void onRegisterItemModels(RegisterBlockStateModels event)
    {
        event.registerModel(FrameworkBlockStateModel.ID, NeoForgeFrameworkBlockStateModel.Unbaked.MAP_CODEC);
    }*/

    @SubscribeEvent
    private static void onRegisterRenderPipelines(RegisterRenderPipelinesEvent event)
    {
        Services.REGISTRATION.getRegistryObjects(FrameworkRenderPipeline.class).forEach(pipeline -> {
            if(Objects.requireNonNull(pipeline) instanceof FrameworkRenderPipeline.Simple s) {
                event.registerStaticPipeline(s.pipeline(), s.layouts());
                return;
            }
            if(Objects.requireNonNull(pipeline) instanceof FrameworkRenderPipeline.Oit o) {
                event.registerDynamicPipelines((registrar, context) -> {
                    if(context.options().improvedTransparency) {
                        registrar.registerOit(oitStage -> o.function().apply(oitStage));
                    } else {
                        // TODO maybe optional?
                        registrar.register(o.function().apply(null), RenderPassLayouts.COLOR_DEPTH);
                    }
                });
                return;
            }
            throw new IllegalStateException("Unexpected value: " + pipeline);
        });
    }

    @SubscribeEvent
    private static void onRegisterClientPayloadHandler(RegisterClientPayloadHandlersEvent event)
    {
        Registration.getNetworks().forEach(network -> {
            ((NeoForgeNetwork) network).registerClientPayloads(event);
        });
    }
}
