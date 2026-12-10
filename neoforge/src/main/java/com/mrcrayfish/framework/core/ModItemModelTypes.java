package com.mrcrayfish.framework.core;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.client.model.FrameworkItemModel;
import org.jetbrains.annotations.NotNull;

@RegistryContainer(clientOnly = true)
public class ModItemModelTypes
{
    public static final ClientRegistryEntry<MapCodec<FrameworkItemModel.@NotNull Unbaked>> FRAMEWORK_ITEM_MODEL = ClientRegistryEntry.itemModelType(FrameworkItemModel.ID, () -> FrameworkItemModel.Unbaked.MAP_CODEC);
}
