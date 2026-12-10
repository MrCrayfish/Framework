package com.mrcrayfish.framework.client;

import com.mrcrayfish.framework.api.client.model.FrameworkModelResource;
import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.framework.client.model.StandaloneModelManager;
import com.mrcrayfish.framework.platform.Services;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ClientRegistration
{
    public static void init(Map<Identifier, List<RegistryEntry<?>>> registryEntries)
    {
        Services.REGISTRATION.getRegistryObjects(FrameworkModelResource.class).forEach(resource -> {
            StandaloneModelManager.getInstance().register((FrameworkModelResource<?>) resource);
        });
    }
}
