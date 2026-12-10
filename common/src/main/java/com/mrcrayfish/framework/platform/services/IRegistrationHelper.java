package com.mrcrayfish.framework.platform.services;

import com.mrcrayfish.framework.api.menu.IMenuData;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.function.TriFunction;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Author: MrCrayfish
 */
public interface IRegistrationHelper
{
    default void init() {};

    <T> List<T> getRegistryObjects(Class<T> objectType);

    <T extends BlockEntity> BlockEntityType<@NotNull T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> function, Supplier<Block[]> validBlocksSupplier);

    <T extends AbstractContainerMenu> MenuType<@NotNull T> createMenuType(BiFunction<Integer, Inventory, T> function);

    <T extends AbstractContainerMenu, D extends IMenuData<D>> MenuType<@NotNull T> createMenuTypeWithData(StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull D> codec, TriFunction<Integer, Inventory, D, T> function);

    CreativeModeTab.Builder createCreativeModeTabBuilder();
}
