package com.berkayinan.birlesme;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BirlesmeMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        for (int i = 0; i < BirlesmeMod.KARAKTERLER.size(); i++) {
            final int sira = i;
            e.registerEntityRenderer(BirlesmeMod.KARAKTERLER.get(i).get(), ctx -> new Cizici(ctx, sira));
        }
    }

    private static class Cizici extends HumanoidMobRenderer<Karakter, PlayerModel<Karakter>> {
        private final ResourceLocation doku;
        private final float olcek;

        Cizici(EntityRendererProvider.Context ctx, int sira) {
            super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false),
                    0.5f * BirlesmeMod.BOYUT[sira]);
            doku = new ResourceLocation(BirlesmeMod.ID, "textures/entity/k" + (sira + 1) + ".png");
            olcek = BirlesmeMod.BOYUT[sira];
        }

        @Override
        protected void scale(Karakter k, PoseStack poz, float kismi) {
            poz.scale(olcek, olcek, olcek);
        }

        @Override
        public ResourceLocation getTextureLocation(Karakter k) {
            return doku;
        }
    }
}
