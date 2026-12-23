package com.infernalwaraxe;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class InfernalAbilities {
    private static final Map<UUID, Integer> LEAP_COOLDOWNS = new HashMap<>();
    private static final double SHOCKWAVE_RADIUS = 18.0;

    private InfernalAbilities() {}

    public static void tick(MinecraftServer server) {
        for (ServerWorld world : server.getWorlds()) {
            for (ServerPlayerEntity player : world.getPlayers()) {
                UUID id = player.getUuid();
                int cooldown = LEAP_COOLDOWNS.getOrDefault(id, 0);
                if (cooldown > 0) LEAP_COOLDOWNS.put(id, cooldown - 1);

                boolean holdingAxe = player.getMainHandStack().isOf(InfernalWaraxeMod.INFERNAL_WARAXE)
                    || player.getOffHandStack().isOf(InfernalWaraxeMod.INFERNAL_WARAXE);
                if (!holdingAxe || cooldown > 0 || player.isOnGround()) continue;

                double ceiling = world.getTopY() - 3.0;
                if (player.getY() >= ceiling || player.getVelocity().y > -0.03) continue;

                player.setVelocity(player.getVelocity().x, 0.72, player.getVelocity().z);
                player.velocityModified = true;
                LEAP_COOLDOWNS.put(id, 12);
            }
        }
    }

    public static void slam(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        Vec3d origin = player.getPos();
        player.setVelocity(0.0, -1.35, 0.0);
        player.velocityModified = true;

        // A short delayed impact is approximated by an immediate entity-only shockwave.
        Box area = new Box(
            origin.x - SHOCKWAVE_RADIUS, origin.y - 2.0, origin.z - SHOCKWAVE_RADIUS,
            origin.x + SHOCKWAVE_RADIUS, origin.y + 4.0, origin.z + SHOCKWAVE_RADIUS
        );
        for (Entity entity : world.getOtherEntities(player, area)) {
            if (!(entity instanceof MobEntity mob) || !mob.isAlive()) continue;
            double dx = mob.getX() - origin.x;
            double dz = mob.getZ() - origin.z;
            if (dx * dx + dz * dz > SHOCKWAVE_RADIUS * SHOCKWAVE_RADIUS) continue;
            mob.damage(world.getDamageSources().playerAttack(player), 100000.0F);
        }
    }
}
