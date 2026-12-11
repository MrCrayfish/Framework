package com.mrcrayfish.framework.api.registry;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.MapCodec;
import com.mrcrayfish.framework.api.menu.IMenuData;
import com.mrcrayfish.framework.platform.Services;
import com.mrcrayfish.framework.registry.RegisterConsumer;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.StatFormatter;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.apache.commons.lang3.function.TriFunction;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.*;

/**
 * Author: MrCrayfish
 */
@ApiStatus.NonExtendable
public class RegistryEntry<T>
{
    protected final WrappedRegistry<T> registry;
    protected final ResourceKey<@NotNull T> key;
    protected final Supplier<T> valueSupplier;

    @SuppressWarnings("unchecked")
    protected RegistryEntry(Registry<?> registry, Identifier key, Supplier<T> valueSupplier)
    {
        this((WrappedRegistry<T>) WrappedRegistry.wrapVanilla(registry), key, valueSupplier);
    }

    @SuppressWarnings("unchecked")
    protected RegistryEntry(Registry<?> registry, ResourceKey<?> key, Supplier<T> valueSupplier)
    {
        this((WrappedRegistry<T>) WrappedRegistry.wrapVanilla(registry), (ResourceKey<@NotNull T>) key, valueSupplier);
    }

    protected RegistryEntry(WrappedRegistry<T> registry, Identifier key, Supplier<T> valueSupplier)
    {
        this(registry, ResourceKey.create(registry.getKey(), key), valueSupplier);
    }

    protected RegistryEntry(WrappedRegistry<T> registry, ResourceKey<@NotNull T> key, Supplier<T> valueSupplier)
    {
        this.registry = registry;
        this.key = key;
        this.valueSupplier = valueSupplier;
    }

    private T instance;
    protected Holder<@NotNull T> holder;

    public T get()
    {
        if(this.instance == null)
            throw new IllegalStateException("Entry has not been created yet");
        return this.instance;
    }

    public Holder<@NotNull T> holder()
    {
        if(this.holder == null)
            throw new IllegalStateException("Entry has not been created yet");
        return this.holder;
    }

    protected T create()
    {
        if(this.instance != null)
            throw new IllegalStateException("Entry has already been created");
        this.instance = this.valueSupplier.get();
        return this.instance;
    }

    public WrappedRegistry<T> getRegistry()
    {
        return this.registry;
    }

    public ResourceKey<@NotNull Registry<@NotNull T>> getRegistryKey()
    {
        return this.registry.getKey();
    }

    public ResourceKey<@NotNull T> getKey()
    {
        return this.key;
    }

    public Identifier getId()
    {
        return this.key.identifier();
    }

    protected void invalidate()
    {
        this.instance = null;
        this.holder = null;
    }

    @ApiStatus.Internal
    public void register(RegisterConsumer<T> consumer)
    {
        this.invalidate();
        T value = this.create();
        consumer.accept(this.registry.getKey(), this.key, () -> value);
        this.holder = this.registry.getProxy().getHolder(this.key);
    }

    /**
     * Creates a registry entry using a custom registry.
     *
     * <p>Please note that the object type of the FrameworkRegistry argument is a wildcard and
     * unrestricted. This is to allow this method to be more flexible in cases where the type of the
     * supplied value does not strictly match the registry type.</p>
     *
     * <p>For example, a registry may be created as {@code FrameworkRegistry<MyObject<?>>} but the
     * supplied object type is {@code MyObject<String>}. The registry is expecting {@code MyObject<?>},
     * but it would not be possible to add {@code MyObject<String>} if this method expected the
     * supplied value type to exactly match the type of the registry. It is more useful that the type
     * of the {@code RegistryEntry} preserves its type, so that when calling {@code RegistryEntry#get()}
     * it will return {@code MyObject<String>}, rather than a wildcard.</p>
     *
     * @param registry the registry to bound this entry to
     * @param id       a resource location representing the id of the value. Must be unique
     * @param supplier a supplier which provides an instance of the value
     * @param <T>      the type of the object being registered
     * @return a registry entry that represents the registered object
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> RegistryEntry<T> custom(FrameworkRegistry registry, Identifier id, Supplier<T> supplier)
    {
        return new RegistryEntry<>(registry, id, supplier);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> RegistryEntry<T> custom(FrameworkRegistry registry, ResourceKey<@NotNull T> key, Supplier<T> supplier)
    {
        return new RegistryEntry<>(registry, key, supplier);
    }

    public static <T extends Attribute> RegistryEntry<T> attribute(Identifier id, Supplier<T> attributeFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.ATTRIBUTE, id, attributeFactory);
    }

    public static <T extends Attribute> RegistryEntry<T> attribute(ResourceKey<@NotNull Attribute> key, Supplier<T> attributeFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.ATTRIBUTE, key, attributeFactory);
    }

    public static <T extends Block> BlockRegistryEntry<T, @Nullable BlockItem> block(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesFactory)
    {
        return block(ResourceKey.create(Registries.BLOCK, id), blockFactory, blockPropertiesFactory);
    }

    public static <T extends Block> BlockRegistryEntry<T, @Nullable BlockItem> block(ResourceKey<@NotNull Block> key, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesFactory)
    {
        return new BlockRegistryEntry<>(BuiltInRegistries.BLOCK, key, () -> {
            BlockBehaviour.Properties properties = blockPropertiesFactory.get();
            return blockFactory.apply(properties.setId(key));
        }, _ -> null);
    }

    public static <T extends Block> BlockRegistryEntry<T, BlockItem> blockWithItem(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesFactory)
    {
        return blockWithItem(ResourceKey.create(Registries.BLOCK, id), blockFactory, blockPropertiesFactory);
    }

    public static <T extends Block> BlockRegistryEntry<T, BlockItem> blockWithItem(ResourceKey<@NotNull Block> key, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesFactory)
    {
        return new BlockRegistryEntry<>(BuiltInRegistries.BLOCK, key, () -> {
            BlockBehaviour.Properties properties = blockPropertiesFactory.get();
            return blockFactory.apply(properties.setId(key));
        }, t -> {
            ResourceKey<@NotNull Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
            return new BlockItem(t, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
        });
    }

    public static <T extends Block, E extends BlockItem> BlockRegistryEntry<T, E> blockWithItem(Identifier id, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesFactory, BiFunction<T, Item.Properties, E> itemFactory, Supplier<Item.Properties> itemPropertiesFactory)
    {
        return blockWithItem(ResourceKey.create(Registries.BLOCK, id), blockFactory, blockPropertiesFactory, itemFactory, itemPropertiesFactory);
    }

    public static <T extends Block, E extends BlockItem> BlockRegistryEntry<T, E> blockWithItem(ResourceKey<@NotNull Block> key, Function<BlockBehaviour.Properties, T> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesFactory, BiFunction<T, Item.Properties, E> itemFactory, Supplier<Item.Properties> itemPropertiesFactory)
    {
        return new BlockRegistryEntry<>(BuiltInRegistries.BLOCK, key, () -> {
            BlockBehaviour.Properties blockProperties = blockPropertiesFactory.get();
            return blockFactory.apply(blockProperties.setId(key));
        }, t -> {
            Item.Properties itemProperties = itemPropertiesFactory.get();
            ResourceKey<@NotNull Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
            return itemFactory.apply(t, itemProperties.useBlockDescriptionPrefix().setId(itemKey));
        });
    }

    public static <T extends BlockEntity> RegistryEntry<BlockEntityType<@NotNull T>> blockEntity(Identifier id, BiFunction<BlockPos, BlockState, T> blockEntityFactory, Supplier<Block[]> validBlocks)
    {
        return new RegistryEntry<>(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, () -> Services.REGISTRATION.createBlockEntityType(blockEntityFactory, validBlocks));
    }

    public static <T extends BlockEntity> RegistryEntry<BlockEntityType<@NotNull T>> blockEntity(ResourceKey<@NotNull BlockEntityType<?>> key, BiFunction<BlockPos, BlockState, T> blockEntityFactory, Supplier<Block[]> validBlocks)
    {
        return new RegistryEntry<>(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, () -> Services.REGISTRATION.createBlockEntityType(blockEntityFactory, validBlocks));
    }

    public static <A extends SerializableArgument<?>> RegistryEntry<SerializableArgument.Type<@NotNull A>> commandArgumentType(Identifier id, MapCodec<@NotNull A> codec, StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull A> streamCodec)
    {
        return commandArgumentType(ResourceKey.create(Registries.COMMAND_ARGUMENT_TYPE, id), codec, streamCodec);
    }

    public static <A extends SerializableArgument<?>> RegistryEntry<SerializableArgument.Type<@NotNull A>> commandArgumentType(ResourceKey<SerializableArgument.@NotNull Type<?>> key, MapCodec<@NotNull A> codec, StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull A> streamCodec)
    {
        return new RegistryEntry<>(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, key, () -> new SerializableArgument.Type<>(codec, streamCodec));
    }

    public static <A extends SerializableArgument<?>> RegistryEntry<SerializableArgument.Type<@NotNull A>> commandArgumentType(Identifier id, Supplier<SerializableArgument.Type<@NotNull A>> supplier)
    {
        return new RegistryEntry<>(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, ResourceKey.create(Registries.COMMAND_ARGUMENT_TYPE, id), supplier);
    }

    public static RegistryEntry<CreativeModeTab> creativeModeTab(Identifier id, Consumer<CreativeModeTab.Builder> builderConsumer)
    {
        return creativeModeTab(ResourceKey.create(Registries.CREATIVE_MODE_TAB, id), builderConsumer);
    }

    public static RegistryEntry<CreativeModeTab> creativeModeTab(ResourceKey<@NotNull CreativeModeTab> key, Consumer<CreativeModeTab.Builder> builderConsumer)
    {
        return new RegistryEntry<>(BuiltInRegistries.CREATIVE_MODE_TAB, key, () -> {
            CreativeModeTab.Builder builder = Services.REGISTRATION.createCreativeModeTabBuilder();
            builderConsumer.accept(builder);
            return builder.build();
        });
    }

    public static CustomStatRegistryEntry customStat(Identifier id, StatFormatter formatter)
    {
        return customStat(ResourceKey.create(Registries.CUSTOM_STAT, id), formatter);
    }

    public static CustomStatRegistryEntry customStat(ResourceKey<@NotNull Identifier> key, StatFormatter formatter)
    {
        return new CustomStatRegistryEntry(BuiltInRegistries.CUSTOM_STAT, key, formatter);
    }

    public static <T> RegistryEntry<DataComponentType<@NotNull T>> dataComponentType(Identifier id, UnaryOperator<DataComponentType.Builder<@NotNull T>> builderOperator)
    {
        return dataComponentType(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, id), builderOperator);
    }

    public static <T> RegistryEntry<DataComponentType<@NotNull T>> dataComponentType(ResourceKey<@NotNull DataComponentType<?>> key, UnaryOperator<DataComponentType.Builder<@NotNull T>> builderOperator)
    {
        return new RegistryEntry<>(BuiltInRegistries.DATA_COMPONENT_TYPE, key, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    public static <T extends DispenseBehavior> RegistryEntry<MapCodec<@NotNull T>> dispenseBehaviourType(Identifier id, Supplier<MapCodec<@NotNull T>> supplier)
    {
        return dispenseBehaviourType(ResourceKey.create(Registries.DISPENSE_BEHAVIOR_TYPE, id), supplier);
    }

    public static <T extends DispenseBehavior> RegistryEntry<MapCodec<@NotNull T>> dispenseBehaviourType(ResourceKey<@NotNull MapCodec<? extends @NotNull DispenseBehavior>> key, Supplier<MapCodec<@NotNull T>> supplier)
    {
        return new RegistryEntry<>(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, key, supplier);
    }

    public static <T> RegistryEntry<DataComponentType<@NotNull T>> enchantmentEffectComponentType(Identifier id, UnaryOperator<DataComponentType.Builder<@NotNull T>> builderOperator)
    {
        return enchantmentEffectComponentType(ResourceKey.create(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, id), builderOperator);
    }

    public static <T> RegistryEntry<DataComponentType<@NotNull T>> enchantmentEffectComponentType(ResourceKey<@NotNull DataComponentType<?>> key, UnaryOperator<DataComponentType.Builder<@NotNull T>> builderOperator)
    {
        return new RegistryEntry<>(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, key, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    public static <T extends Entity> RegistryEntry<EntityType<@NotNull T>> entityType(Identifier id, Supplier<EntityType.Builder<@NotNull T>> entityTypeFactory)
    {
        return entityType(ResourceKey.create(Registries.ENTITY_TYPE, id), entityTypeFactory);
    }

    public static <T extends Entity> RegistryEntry<EntityType<@NotNull T>> entityType(ResourceKey<@NotNull EntityType<?>> key, Supplier<EntityType.Builder<@NotNull T>> entityTypeFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.ENTITY_TYPE, key, () -> entityTypeFactory.get().build(key));
    }

    public static <T extends Fluid> RegistryEntry<T> fluid(Identifier id, Supplier<T> fluidFactory)
    {
        return fluid(ResourceKey.create(Registries.FLUID, id), fluidFactory);
    }

    public static <T extends Fluid> RegistryEntry<T> fluid(ResourceKey<@NotNull Fluid> key, Supplier<T> fluidFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.FLUID, key, fluidFactory);
    }

    public static <T extends Item> RegistryEntry<T> item(Identifier id, Function<Item.Properties, T> itemFactory, Supplier<Item.Properties> itemPropertiesFactory)
    {
        return item(ResourceKey.create(Registries.ITEM, id), itemFactory, itemPropertiesFactory);
    }

    public static <T extends Item> RegistryEntry<T> item(ResourceKey<@NotNull Item> key, Function<Item.Properties, T> itemFactory, Supplier<Item.Properties> itemPropertiesFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.ITEM, key, () -> {
            Item.Properties itemProperties = itemPropertiesFactory.get();
            return itemFactory.apply(itemProperties.setId(key));
        });
    }

    public static <T extends LootItemFunction> RegistryEntry<MapCodec<T>> lootFunctionType(Identifier id, Supplier<MapCodec<T>> codecFactory)
    {
        return lootFunctionType(ResourceKey.create(Registries.LOOT_FUNCTION_TYPE, id), codecFactory);
    }

    public static <T extends LootItemFunction> RegistryEntry<MapCodec<T>> lootFunctionType(ResourceKey<@NotNull MapCodec<? extends LootItemFunction>> key, Supplier<MapCodec<T>> codecFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.LOOT_FUNCTION_TYPE, key, codecFactory);
    }

    public static <T extends AbstractContainerMenu> RegistryEntry<MenuType<@NotNull T>> menuType(Identifier id, BiFunction<Integer, Inventory, T> menuFactory)
    {
        return menuType(ResourceKey.create(Registries.MENU, id), menuFactory);
    }

    public static <T extends AbstractContainerMenu> RegistryEntry<MenuType<@NotNull T>> menuType(ResourceKey<@NotNull MenuType<?>> key, BiFunction<Integer, Inventory, T> menuFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.MENU, key, () -> Services.REGISTRATION.createMenuType(menuFactory));
    }

    public static <T extends AbstractContainerMenu, D extends IMenuData<D>> RegistryEntry<MenuType<@NotNull T>> menuTypeWithData(Identifier id, StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull D> dataCodec, TriFunction<Integer, Inventory, D, T> menuFactory)
    {
        return menuTypeWithData(ResourceKey.create(Registries.MENU, id), dataCodec, menuFactory);
    }

    public static <T extends AbstractContainerMenu, D extends IMenuData<D>> RegistryEntry<MenuType<@NotNull T>> menuTypeWithData(ResourceKey<@NotNull MenuType<?>> key, StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull D> dataCodec, TriFunction<Integer, Inventory, D, T> menuFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.MENU, key, () -> Services.REGISTRATION.createMenuTypeWithData(dataCodec, menuFactory));
    }

    public static <T extends MobEffect> RegistryEntry<T> mobEffect(Identifier id, Supplier<T> mobEffectFactory)
    {
        return mobEffect(ResourceKey.create(Registries.MOB_EFFECT, id), mobEffectFactory);
    }

    public static <T extends MobEffect> RegistryEntry<T> mobEffect(ResourceKey<@NotNull MobEffect> key, Supplier<T> mobEffectFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.MOB_EFFECT, key, mobEffectFactory);
    }

    public static <T extends ParticleType<?>> RegistryEntry<T> particleType(Identifier id, Supplier<T> particleTypeFactory)
    {
        return particleType(ResourceKey.create(Registries.PARTICLE_TYPE, id), particleTypeFactory);
    }

    public static <T extends ParticleType<?>> RegistryEntry<T> particleType(ResourceKey<@NotNull ParticleType<?>> key, Supplier<T> particleTypeFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.PARTICLE_TYPE, key, particleTypeFactory);
    }

    public static <T extends Potion> RegistryEntry<T> potion(Identifier id, Supplier<T> potionFactory)
    {
        return potion(ResourceKey.create(Registries.POTION, id), potionFactory);
    }

    public static <T extends Potion> RegistryEntry<T> potion(ResourceKey<@NotNull Potion> key, Supplier<T> potionFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.POTION, key, potionFactory);
    }

    public static <T extends RecipeDisplay, D extends RecipeDisplay.Type<@NotNull T>> RegistryEntry<D> recipeDisplay(Identifier id, Supplier<D> recipeDisplayFactory)
    {
        return recipeDisplay(ResourceKey.create(Registries.RECIPE_DISPLAY, id), recipeDisplayFactory);
    }

    public static <T extends RecipeDisplay, D extends RecipeDisplay.Type<@NotNull T>> RegistryEntry<D> recipeDisplay(ResourceKey<RecipeDisplay.@NotNull Type<?>> key, Supplier<D> recipeDisplayFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.RECIPE_DISPLAY, key, recipeDisplayFactory);
    }

    public static RegistryEntry<RecipeBookCategory> recipeBookCategory(Identifier id)
    {
        return recipeBookCategory(ResourceKey.create(Registries.RECIPE_BOOK_CATEGORY, id));
    }

    public static RegistryEntry<RecipeBookCategory> recipeBookCategory(ResourceKey<@NotNull RecipeBookCategory> key)
    {
        return new RegistryEntry<>(BuiltInRegistries.RECIPE_BOOK_CATEGORY, key, RecipeBookCategory::new);
    }

    public static <T extends Recipe<?>> RegistryEntry<RecipeType<@NotNull T>> recipeType(Identifier id)
    {
        return recipeType(ResourceKey.create(Registries.RECIPE_TYPE, id));
    }

    public static <T extends Recipe<?>> RegistryEntry<RecipeType<@NotNull T>> recipeType(ResourceKey<@NotNull RecipeType<?>> key)
    {
        return new RegistryEntry<>(BuiltInRegistries.RECIPE_TYPE, key, () -> new RecipeType<>() {
            @Override
            public String toString() {
                return key.identifier().getPath();
            }
        });
    }

    public static <T extends RecipeSerializer<?>> RegistryEntry<T> recipeSerializer(Identifier id, Supplier<T> recipeSerializerFactory)
    {
        return recipeSerializer(ResourceKey.create(Registries.RECIPE_SERIALIZER, id), recipeSerializerFactory);
    }

    public static <T extends RecipeSerializer<?>> RegistryEntry<T> recipeSerializer(ResourceKey<@NotNull RecipeSerializer<?>> key, Supplier<T> recipeSerializerFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.RECIPE_SERIALIZER, key, recipeSerializerFactory);
    }

    public static <T extends SoundEvent> RegistryEntry<T> soundEvent(Identifier id, Function<Identifier, Supplier<T>> soundEventFactory)
    {
        return soundEvent(ResourceKey.create(Registries.SOUND_EVENT, id), soundEventFactory);
    }

    public static <T extends SoundEvent> RegistryEntry<T> soundEvent(ResourceKey<SoundEvent> key, Function<Identifier, Supplier<T>> soundEventFactory)
    {
        return new RegistryEntry<>(BuiltInRegistries.SOUND_EVENT, key, soundEventFactory.apply(key.identifier()));
    }
}
