package test.openmodeldata;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.framework.api.client.FrameworkClientAPI;
import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.serialize.DataObject;
import com.mrcrayfish.framework.api.serialize.DataType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RegistryContainer(clientOnly = true)
@EventBusSubscriber(value = Dist.CLIENT, modid = "open_model_data_test")
public class ClientOpenModelDataTest
{
    public static final ClientRegistryEntry<MapCodec<@NotNull TestTintSource>> TEST_TINT_SOURCE = ClientRegistryEntry.itemTintSourceType(TestTintSource.ID, () -> TestTintSource.MAP_CODEC);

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
}
