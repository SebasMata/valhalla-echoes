package com.mataflex;

import com.mataflex.entity.DraugrRenderer;
import com.mataflex.entity.MysticalVikingRenderer;
import com.mataflex.item.ModItems;
import com.mataflex.model.HornedHelmetModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class ValhallaEchoesClient implements ClientModInitializer {

	public static final ModelLayerLocation HORNED_HELMET_LAYER =
			new ModelLayerLocation(
					Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "horned_helmet"), "main"
			);

	private static final Identifier HORNED_HELMET_TEXTURE = Identifier.fromNamespaceAndPath(
			ValhallaEchoes.MOD_ID,
			"textures/entity/equipment/humanoid/horned_helmet_texture.png"
	);

	private static EntityModelSet cachedModelSet;
	private static HornedHelmetModel cachedHelmetModel;

	private static HornedHelmetModel getOrBakeHelmetModel() {
		EntityModelSet currentModels = Minecraft.getInstance().getEntityModels();
		if (cachedHelmetModel == null || cachedModelSet != currentModels) {
			HornedHelmetModel model = new HornedHelmetModel(currentModels.bakeLayer(HORNED_HELMET_LAYER));
			model.head.visible = true;
			model.hat.visible = false;
			cachedHelmetModel = model;
			cachedModelSet = currentModels;
		}
		return cachedHelmetModel;
	}

	@Override
	public void onInitializeClient() {

		EntityRenderers.register(
				ValhallaEchoes.MYSTICAL_VIKING,
				MysticalVikingRenderer::new
		);

		EntityRenderers.register(
				ValhallaEchoes.DRAUGR,
				DraugrRenderer::new
		);

		ModelLayerRegistry.registerModelLayer(
				HORNED_HELMET_LAYER,
				HornedHelmetModel::createArmorLayer
		);

		ArmorRenderer.register((poseStack, submitNodeCollector, itemStack, humanoidRenderState, equipmentSlot, light, humanoidModel) -> {
			HornedHelmetModel helmetModel = getOrBakeHelmetModel();
			RenderType renderLayer = helmetModel.renderType(HORNED_HELMET_TEXTURE);
			OrderedSubmitNodeCollector orderedCollector = submitNodeCollector.order(0);

			ArmorRenderer.submitTransformCopyingModel(
					humanoidModel,
					humanoidRenderState,
					helmetModel,
					humanoidRenderState,
					true,
					orderedCollector,
					poseStack,
					renderLayer,
					light,
					OverlayTexture.NO_OVERLAY,
					0xFFFFFFFF,
					null,
					0
			);
		}, ModItems.HORNED_HELMET);
	}
}