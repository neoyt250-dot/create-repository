package com.example.npcmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Common (server + client) entrypoint: registers the entity, its attributes and the command. */
public class NpcMod implements ModInitializer {
    public static final String MOD_ID = "npcmod";

    // Since 1.21.2 an EntityType must be built with its own registry key.
    public static final ResourceKey<EntityType<?>> NPC_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "npc"));

    public static final EntityType<NpcEntity> NPC = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            NPC_KEY,
            EntityType.Builder.of(NpcEntity::new, MobCategory.MISC) // MISC: never spawns naturally
                    .sized(0.6F, 1.8F)                              // player-sized hitbox
                    .clientTrackingRange(10)
                    .build(NPC_KEY));

    @Override
    public void onInitialize() {
        // Without default attributes a living entity crashes the game on spawn.
        FabricDefaultAttributeRegistry.register(NPC, NpcEntity.createAttributes());

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> NpcCommand.register(dispatcher));
    }
}
