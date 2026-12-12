package test.registry;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

@RegistryContainer(clientOnly = true)
public class ClientRegistryTest
{
    public static final ClientRegistryEntry<ParticleProvider<@NotNull SimpleParticleType>> MY_AWESOME_PARTICLE_PROVIDER = ClientRegistryEntry.particleProvider(RegistryTest.MY_AWESOME_PARTICLE_TYPE, spriteSet -> new ParticleProvider<>() {
        @Override
        public @Nullable Particle createParticle(SimpleParticleType type, ClientLevel level, double v, double v1, double v2, double v3, double v4, double v5, RandomSource rand) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    });
}
