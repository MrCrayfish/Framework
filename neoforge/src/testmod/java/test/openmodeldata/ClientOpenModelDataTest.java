package test.openmodeldata;

import com.mrcrayfish.framework.api.client.FrameworkClientAPI;
import com.mrcrayfish.framework.api.serialize.DataObject;
import com.mrcrayfish.framework.api.serialize.DataType;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

@EventBusSubscriber(value = Dist.CLIENT, modid = "open_model_data_test")
public class ClientOpenModelDataTest
{
    @SubscribeEvent
    private static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event)
    {
        event.register(List.of(state -> {
            DataObject object = FrameworkClientAPI.getOpenModelData(state);
            if(object.has("tint", DataType.NUMBER)) {
                return object.getDataNumber("tint").asInt();
            }
            return 0xFFFFFF;
        }), OpenModelDataTest.TEST_BLOCK.get());
    }

    @SubscribeEvent
    private static void onRegisterItemTintSource(RegisterEvent event)
    {
        event.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE.key(), TestTintSource.ID, () -> TestTintSource.MAP_CODEC);
    }
}
