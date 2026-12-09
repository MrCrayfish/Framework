package test.registry;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.ParticleResources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = "registry_test", value = Dist.CLIENT)
public class RegistryTestClient
{
    @SubscribeEvent
    private static void onRegisterParticleProviders(RegisterEvent event)
    {
        event.register(
                BuiltInClientRegistries.PARTICLE_PROVIDER.key(),
                RegistryTest.MY_AWESOME_PARTICLE_TYPE.getId(),
                () -> ParticleResources.instantiateSpriteParticleRegistration(RegistryTest.MY_AWESOME_PARTICLE_TYPE.get(), FlameParticle.Provider::new)
        );
    }
}