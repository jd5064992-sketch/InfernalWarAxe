package com.infernalwaraxe;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class InfernalWaraxeMod implements ModInitializer {
    public static final String MOD_ID = "infernalwaraxe";
    public static final Item INFERNAL_WARAXE = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "infernal_waraxe"),
        new InfernalWaraxeItem(new Item.Settings().maxCount(1))
    );

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(InfernalAbilities::tick);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (hand != Hand.MAIN_HAND || !player.getStackInHand(hand).isOf(INFERNAL_WARAXE)) {
                return ActionResult.PASS;
            }
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
                InfernalAbilities.slam(serverPlayer);
            }
            return ActionResult.SUCCESS;
        });
    }
}
