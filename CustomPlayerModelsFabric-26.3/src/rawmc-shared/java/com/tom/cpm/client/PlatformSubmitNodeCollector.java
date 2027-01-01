package com.tom.cpm.client;

import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhase;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;

import com.mojang.blaze3d.vertex.PoseStack;

public abstract class PlatformSubmitNodeCollector implements OrderedSubmitNodeCollector {
	protected final OrderedSubmitNodeCollector collector;

	protected PlatformSubmitNodeCollector(OrderedSubmitNodeCollector collector) {
		this.collector = collector;
	}

	@Override
	public <T extends SubmitNode> void submitCustom(SubmitRenderPhase<T> phase, T node) {
		collector.submitCustom(phase, node);
	}

	@Override
	public void submitBlockModel(PoseStack poseStack, Function<ChunkSectionLayer, RenderType> renderTypeFunction,
			boolean translucent, List<BlockStateModelPart> parts, @Nullable Mesh mesh, int[] tintLayers,
			int lightCoords, int overlayCoords, int outlineColor) {
		collector.submitBlockModel(poseStack, renderTypeFunction, translucent, parts, mesh, tintLayers, lightCoords,
				overlayCoords, outlineColor);
	}

	@Override
	public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts, @Nullable Mesh mesh,
			int progress, boolean isBlockTranslucent) {
		collector.submitBreakingBlockModel(poseStack, parts, mesh, progress, isBlockTranslucent);
	}

	@Override
	public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int lightCoords, int overlayCoords,
			int outlineColor, int[] tintLayers, ItemQuads quads, @Nullable MeshView mesh, FoilType foilType) {
		collector.submitItem(poseStack, displayContext, lightCoords, overlayCoords, outlineColor, tintLayers, quads,
				mesh, foilType);
	}
}
