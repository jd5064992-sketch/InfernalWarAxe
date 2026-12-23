package com.infernalwaraxe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class InfernalAbilities {
    private static final int LEAP_INTERVAL = 10;
    private static final double LEAP_POWER = 0.78;
    private static final double MAX_SHOCKWAVE_RADIUS = 18.0;
    private static final int SHOCKWAVE_TICKS = 18;
    private static final Map<UUID, Integer> leapTimers = new HashMap<>();
    private static final Map<UUID, ServerPlayerEntity> pendingSlams = new HashMap<>();
    private static final List<Shockwave> shockwaves = new ArrayList<>();

    private InfernalAbilities() {}

    public static void beginSlam(ServerPlayerEntity player) {
        UUID id = player.getUuid();
        if (pendingSlams.containsKey(id)) return;
        for (Shockwave wave : shockwaves) {
            if (wave.owner.getUuid().equals(id)) return;
        }
        pendingSlams.put(id, player);
        if (!player.isOnGround()) {
            Vec3d velocity = player.getVelocity();
            player.setVelocity(velocity.x * 0.35, -1.65, velocity.z * 0.35);
            player.velocityModified = true;
        } else {
            pendingSlams.remove(id);
            startShockwave(player);
        }
    }

    public static void tick(MinecraftServer server) {
        for (ServerWorld world : server.getWorlds()) {
            for (ServerPlayerEntity player : world.getPlayers()) {
                UUID id = player.getUuid();
                int cooldown = leapTimers.getOrDefault(id, 0);
                if (cooldown > 0) leapTimers.put(id, cooldown - 1);

                boolean holding = player.getMainHandStack().isOf(InfernalWaraxeMod.INFERNAL_WARAXE)
                    || player.getOffHandStack().isOf(InfernalWaraxeMod.INFERNAL_WARAXE);
                if (!holding || pendingSlams.containsKey(id) || cooldown > 0) continue;

                if (player.getY() < world.getTopY() - 3.0) {
                    Vec3d velocity = player.getVelocity();
                    player.setVelocity(velocity.x, LEAP_POWER, velocity.z);
                    player.velocityModified = true;
                    leapTimers.put(id, LEAP_INTERVAL);
                    world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        player.getX(), player.getY() + 0.2, player.getZ(), 3, 0.18, 0.12, 0.18, 0.015);
                }
            }
        }

        Iterator<Map.Entry<UUID, ServerPlayerEntity>> pending = pendingSlams.entrySet().iterator();
        while (pending.hasNext()) {
            ServerPlayerEntity player = pending.next().getValue();
            if (player.isRemoved() || !player.isAlive()) {
                pending.remove();
            } else if (player.isOnGround()) {
                pending.remove();
                startShockwave(player);
            }
        }

        Iterator<Shockwave> waves = shockwaves.iterator();
        while (waves.hasNext()) if (waves.next().tick()) waves.remove();
    }

    private static void startShockwave(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        double y = player.getY() + 0.12;
        shockwaves.add(new Shockwave(player, world, player.getX(), y, player.getZ()));
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE,
            SoundCategory.PLAYERS, 1.65F, 0.62F);
        world.spawnParticles(ParticleTypes.EXPLOSION, player.getX(), y, player.getZ(), 1, 0, 0, 0, 0);
        world.spawnParticles(ParticleTypes.LAVA, player.getX(), y, player.getZ(), 28, 1.0, 0.15, 1.0, 0.08);
    }

    private static final class Shockwave {
        private final ServerPlayerEntity owner;
        private final ServerWorld world;
        private final double x, y, z;
        private final Set<UUID> hit = new HashSet<>();
        private int age;

        private Shockwave(ServerPlayerEntity owner, ServerWorld world, double x, double y, double z) {
            this.owner = owner;
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private boolean tick() {
            age++;
            double radius = MAX_SHOCKWAVE_RADIUS * age / SHOCKWAVE_TICKS;
            double previous = MAX_SHOCKWAVE_RADIUS * (age - 1) / SHOCKWAVE_TICKS;
            int points = Math.max(18, (int) (radius * 8));
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2.0 * i / points;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, px, y, pz, 2, 0.08, 0.12, 0.08, 0.015);
                if ((i & 1) == 0) {
                    world.spawnParticles(ParticleTypes.FLAME, px, y + 0.05, pz, 1, 0.04, 0.08, 0.04, 0.01);
                }
            }

            Box area = new Box(x - radius - 1.0, y - 1.5, z - radius - 1.0,
                x + radius + 1.0, y + 3.0, z + radius + 1.0);
            for (Entity entity : world.getOtherEntities(owner, area)) {
                if (!(entity instanceof MobEntity mob) || !mob.isAlive() || hit.contains(mob.getUuid())) continue;
                double dx = mob.getX() - x;
                double dz = mob.getZ() - z;
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > radius + 0.8 || distance < Math.max(0.0, previous - 0.8)) continue;
                hit.add(mob.getUuid());
                double pushX = distance < 0.001 ? 0 : dx / distance;
                double pushZ = distance < 0.001 ? 0 : dz / distance;
                mob.setVelocity(pushX * 1.15, 0.48, pushZ * 1.15);
                mob.velocityModified = true;
                mob.damage(world, world.getDamageSources().playerAttack(owner), 1000.0F);
                world.spawnParticles(ParticleTypes.FLAME, mob.getX(), mob.getY() + 0.6, mob.getZ(),
                    14, 0.28, 0.35, 0.28, 0.07);
            }
            return age >= SHOCKWAVE_TICKS;
        }
    }
}
