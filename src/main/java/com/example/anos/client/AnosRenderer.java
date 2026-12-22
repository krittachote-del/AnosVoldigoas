package com.example.anos.client;

import com.example.anos.entity.AnosVoldigoadEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Placeholder renderer: uses the wither skeleton model and texture until a custom model is made. */
public class AnosRenderer extends HumanoidMobRenderer<AnosVoldigoadEntity, HumanoidModel<AnosVoldigoadEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/skeleton/wither_skeleton.png");

    public AnosRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.WITHER_SKELETON)), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(AnosVoldigoadEntity entity) {
        return TEXTURE;
    }
}
