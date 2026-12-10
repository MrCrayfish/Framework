package com.mrcrayfish.framework.platform;

import com.mrcrayfish.framework.api.menu.IMenuData;
import com.mrcrayfish.framework.api.network.FrameworkNetworkBuilder;
import com.mrcrayfish.framework.platform.network.NeoForgeNetworkBuilder;
import com.mrcrayfish.framework.platform.services.INetworkHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

import java.awt.*;
import java.util.OptionalInt;

/**
 * Author: MrCrayfish
 */
public class NeoForgeNetworkHelper implements INetworkHelper
{
    @Override
    public FrameworkNetworkBuilder createNetworkBuilder(Identifier id, int version)
    {
        return new NeoForgeNetworkBuilder(id, version);
    }

    @Override
    public <D extends IMenuData<D>> OptionalInt openMenuWithData(ServerPlayer player, MenuProvider provider, D data)
    {
        return player.openMenu(new MenuProvider()
        {
            @Override
            public @Nullable AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player)
            {
                return provider.createMenu(windowId, inventory, player);
            }

            @Override
            public Component getDisplayName()
            {
                return provider.getDisplayName();
            }

            @Override
            public void writeClientSideData(ServerPlayer player, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer)
            {
                data.codec().encode(buffer, data);
            }
        });
    }
}
