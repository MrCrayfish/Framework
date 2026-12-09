package test.openmodeldata;

import com.mrcrayfish.framework.api.client.FrameworkClientAPI;
import com.mrcrayfish.framework.api.serialize.DataHelper;
import com.mrcrayfish.framework.api.serialize.DataObject;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class ClientOpenModelDataTest implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Identifier.fromNamespaceAndPath("framework_test", "tint"), TestTintSource.MAP_CODEC);
        BlockColorRegistry.register(List.of(state -> {
            DataObject object = FrameworkClientAPI.getOpenModelData(state);
            return DataHelper.getIntOrDefault(object, "tint", -1);
        }), OpenModelDataTest.TEST_BLOCK.get());
    }
}
