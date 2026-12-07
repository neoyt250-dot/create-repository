package com.example.npcmod;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

/** Client-only entrypoint: binds the NPC entity type to its renderer. */
public class NpcModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // If this method is not accessible in your setup, use Fabric API's
        // EntityRendererRegistry.register(type, provider) instead.
        EntityRenderers.register(NpcMod.NPC, NpcRenderer::new);
    }
}
