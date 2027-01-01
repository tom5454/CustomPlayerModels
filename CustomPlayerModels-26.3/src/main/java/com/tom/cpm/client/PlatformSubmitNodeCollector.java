package com.tom.cpm.client;

import java.util.List;

import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.neoforged.neoforge.client.submit.RenderPhaseKey;

import com.mojang.blaze3d.vertex.PoseStack;

public abstract class PlatformSubmitNodeCollector implements OrderedSubmitNodeCollector {
	protected final OrderedSubmitNodeCollector collector;

	protected PlatformSubmitNodeCollector(OrderedSubmitNodeCollector collector) {
		this.collector = collector;
	}

	@Override
	public <T extends SubmitNode, S extends T> void submitSpecial(RenderPhaseKey<T> phaseKey, S submitNode) {
		collector.submitSpecial(phaseKey, submitNode);
	}

	@Override
	public void submitMultiLayerBlockModel(PoseStack poseStack, List<BlockStateModelPart> modelParts,
			boolean translucent, int[] tintLayers, int lightCoords, int overlayCoords, int outlineColor) {
		collector.submitMultiLayerBlockModel(poseStack, modelParts, translucent, tintLayers, lightCoords,
				overlayCoords, outlineColor);
	}
}
