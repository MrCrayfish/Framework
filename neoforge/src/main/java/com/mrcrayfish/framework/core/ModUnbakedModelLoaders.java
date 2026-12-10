package com.mrcrayfish.framework.core;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.client.model.geometry.OpenModelGeometry;
import com.mrcrayfish.framework.client.registry.NeoForgeClientRegistryEntry;
import com.mrcrayfish.framework.util.Utils;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;

@RegistryContainer(clientOnly = true)
public class ModUnbakedModelLoaders
{
    public static final ClientRegistryEntry<UnbakedModelLoader<OpenModelGeometry>> OPEN_MODEL_LOADER = NeoForgeClientRegistryEntry.unbakedModelLoader(Utils.rl("open_model"), OpenModelGeometry.Loader::new);
}
