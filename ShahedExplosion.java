package com.silvxer.dronewarfare;

import java.util.Random;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

/** Визуальный эффект взрыва (из версии 0.2.0). Урон и разрушения делает сама сущность. */
public final class ShahedExplosion {
    private ShahedExplosion() {}

    private static final Random RANDOM = new Random();

    public static void play(ServerLevel level, double x, double y, double z) {
        level.sendParticles(ParticleTypes.FLASH, x, y + 0.5, z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y + 0.5, z, 1, 0, 0, 0, 0);

        for (int i = 0; i < 18; i++) {
            level.sendParticles(ParticleTypes.EXPLOSION,
                    x + (RANDOM.nextDouble() - 0.5) * 5, y + RANDOM.nextDouble() * 3, z + (RANDOM.nextDouble() - 0.5) * 5,
                    1, 0, 0, 0, 0);
        }

        // кольцо огня
        for (int i = 0; i < 48; i++) {
            double angle = (Math.PI * 2 * i) / 48;
            double radius = 1.0 + RANDOM.nextDouble() * 2.5;
            level.sendParticles(ParticleTypes.FLAME,
                    x + Math.cos(angle) * radius, y + 0.3 + RANDOM.nextDouble() * 1.5, z + Math.sin(angle) * radius,
                    1, 0.05, 0.05, 0.05, 0.08);
        }

        // дым и облако
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 1.0, z, 40, 1.8, 1.2, 1.8, 0.05);
        level.sendParticles(ParticleTypes.CLOUD, x, y + 0.8, z, 25, 1.5, 0.8, 1.5, 0.12);
        level.sendParticles(ParticleTypes.LAVA, x, y + 0.8, z, 20, 1.5, 0.6, 1.5, 0.2);
        level.sendParticles(ParticleTypes.SMOKE, x, y + 1.5, z, 40, 2.0, 1.5, 2.0, 0.04);
    }
}
