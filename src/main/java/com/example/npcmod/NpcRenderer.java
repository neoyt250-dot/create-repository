package com.example.npcmod;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.ArmorModelSet;
import net.minecraft.resources.Identifier;

/**
 * Draws the NPC with the vanilla player model and the Steve skin.
 * HumanoidMobRenderer already adds the held-item and head-item layers;
 * we only add the armor layer.
 *
 * NOTE: render APIs change almost every release. If a line below fails to compile,
 * open vanilla's ZombieRenderer (run `./gradlew genSources`) and copy how it builds
 * its HumanoidArmorLayer in 26.1.2.
 */
public class NpcRenderer extends HumanoidMobRenderer<NpcEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {

    private static final Identifier TEXTURE =
            Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");

    public NpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);

        this.addLayer(new HumanoidArmorLayer<>(
                this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new),
                context.getEquipmentRenderer()));
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return TEXTURE;
    }
}
