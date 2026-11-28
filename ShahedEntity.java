package com.silvxer.dronewarfare;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Шахед: летит по прямой, поворачивает туда, куда смотрит пилот (если у него в руке пульт).
 * Взрывается при столкновении, при попадании по нему, по таймеру или по команде пульта.
 */
public class ShahedEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(ShahedEntity.class, EntityDataSerializers.INT);

    private UUID ownerUuid;
    private Vec3 heading = new Vec3(0, 0, 1);
    private int flightTicks;
    private boolean detonated;

    public ShahedEntity(EntityType<? extends ShahedEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_ID, -1);
    }

    /** Сетевой id владельца (для клиента: чтобы очки знали, на какой дрон переключать камеру). */
    public int getOwnerId() {
        return this.entityData.get(OWNER_ID);
    }

    /** Запуск: задаёт владельца и стартовое направление. */
    public void launch(Player owner, Vec3 direction) {
        this.ownerUuid = owner.getUUID();
        this.entityData.set(OWNER_ID, owner.getId());
        this.heading = direction.normalize();
        this.applyRotationFromHeading();
        ShahedControl.bind(owner.getUUID(), this.getUUID());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel && !this.detonated) {
            this.serverFlight(serverLevel);
        }
    }

    private void serverFlight(ServerLevel level) {
        this.flightTicks++;

        // 1. Куда лететь
        Player pilot = this.ownerUuid == null ? null : level.getPlayerByUUID(this.ownerUuid);
        if (this.flightTicks >= ModConfig.LAUNCH_TICKS && pilot != null && holdsRemote(pilot)) {
            Vec3 target = pilot.getLookAngle();
            this.heading = this.heading.scale(0.88).add(target.scale(0.12)).normalize();
        }

        // 2. Разгон -> крейсерская скорость
        double speed = Math.min(ModConfig.MAX_SPEED, 0.3 + this.flightTicks * 0.045);
        Vec3 velocity = this.heading.scale(speed);
        this.setDeltaMovement(velocity);
        this.applyRotationFromHeading();
        this.move(MoverType.SELF, velocity);

        // 3. Выхлоп
        Vec3 tail = this.position().subtract(this.heading.scale(1.1)).add(0, 0.25, 0);
        level.sendParticles(ParticleTypes.SMOKE, tail.x, tail.y, tail.z, 1, 0.02, 0.02, 0.02, 0.0);
        if (this.flightTicks % 2 == 0) {
            level.sendParticles(ParticleTypes.FLAME, tail.x, tail.y, tail.z, 1, 0.02, 0.02, 0.02, 0.0);
        }

        // 4. Условия взрыва (первые несколько тиков игнорируем, чтобы не рвануться об самого пилота)
        if (this.flightTicks > 6) {
            if (this.horizontalCollision || this.verticalCollision) {
                this.detonate();
                return;
            }
            List<Entity> hit = level.getEntities(this, this.getBoundingBox().inflate(0.6),
                    e -> e instanceof LivingEntity
                            && e.isAlive()
                            && !(e instanceof ShahedEntity)
                            && !(this.flightTicks <= ModConfig.LAUNCH_TICKS && e.getUUID().equals(this.ownerUuid)));
            if (!hit.isEmpty()) {
                this.detonate();
                return;
            }
        }
        if (this.flightTicks >= ModConfig.MAX_FLIGHT_TICKS) {
            this.detonate();
        }
    }

    private void applyRotationFromHeading() {
        float yaw = (float) (Mth.atan2(-this.heading.x, this.heading.z) * Mth.RAD_TO_DEG);
        float pitch = (float) (-Mth.atan2(this.heading.y, this.heading.horizontalDistance()) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    private static boolean holdsRemote(Player player) {
        return player.getMainHandItem().is(ModItems.REMOTE_CONTROL)
                || player.getOffhandItem().is(ModItems.REMOTE_CONTROL);
    }

    /** Взрыв. Безопасно вызывать несколько раз. */
    public void detonate() {
        if (this.detonated || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.detonated = true;
        double x = this.getX();
        double y = this.getY(0.5);
        double z = this.getZ();
        ShahedExplosion.play(level, x, y, z);
        level.explode(this, x, y, z, ModConfig.EXPLOSION_POWER,
                ModConfig.EXPLOSION_BREAKS_BLOCKS ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        this.discard();
    }

    /** Любое попадание по дрону = взрыв. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.flightTicks > 5) {
            this.detonate();
        }
        return true;
    }

    /** Мы двигаем дрон сами в serverFlight, ванильная физика мобов не нужна. */
    @Override
    public void travel(Vec3 travelVector) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
