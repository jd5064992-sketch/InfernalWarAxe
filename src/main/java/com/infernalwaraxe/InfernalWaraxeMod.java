package com.infernalwaraxe;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

public final class InfernalWaraxeMod implements ModInitializer {
    public static final String MOD_ID = "infernalwaraxe";
    private static final Identifier DAMAGE_ID = Identifier.of(MOD_ID, "waraxe_damage");
    private static final Identifier SPEED_ID = Identifier.of(MOD_ID, "waraxe_speed");
    private static final RegistryKey<ItemGroup> COMBAT_TAB =
        RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.ofVanilla("combat"));

    public static final Item INFERNAL_WARAXE = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "infernal_waraxe"),
        new InfernalWaraxeItem(new Item.Settings()
            .maxCount(1)
            .fireproof()
            .attributeModifiers(AttributeModifiersComponent.builder()
                .add(EntityAttributes.ATTACK_DAMAGE,
                    new EntityAttributeModifier(DAMAGE_ID, 24.0, EntityAttributeModifier.Operation.ADD_VALUE),
                    AttributeModifierSlot.MAINHAND)
                .add(EntityAttributes.ATTACK_SPEED,
                    new EntityAttributeModifier(SPEED_ID, -2.4, EntityAttributeModifier.Operation.ADD_VALUE),
                    AttributeModifierSlot.MAINHAND)
                .build())
        )
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(COMBAT_TAB).register(entries -> entries.add(INFERNAL_WARAXE));
        ServerTickEvents.END_SERVER_TICK.register(InfernalAbilities::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient
                && hand == net.minecraft.util.Hand.MAIN_HAND
                && player.getMainHandStack().isOf(INFERNAL_WARAXE)
                && entity instanceof PlayerEntity defender
                && defender.isBlocking()) {
                defender.disableShield();
            }
            return ActionResult.PASS;
        });
    }
}
