package com.tom.cpm.client;

import java.util.function.Function;

import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;

public class CustomRenderTypes {

	public static final LineRenderPipelineVariant TRANSLUCENT_ALWAYS = new LineRenderPipelineVariant(
			"translucent_no_depth_write", new ColorTargetState(BlendFunction.TRANSLUCENT), new DepthStencilState(CompareOp.ALWAYS_PASS, false), true
			);

	public static final RenderType LINES_NO_DEPTH = RenderType.create(
			"cpm:lines_no_depth",
			RenderSetup.nonOitBuilder(RenderPipelines.lines(new RenderPipelines.LinesParameters(TRANSLUCENT_ALWAYS, null)))
			.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
			.createRenderSetup()
			);

	public static final EntityRenderPipelineVariant EYES = new EntityRenderPipelineVariant(
			"eyes",
			new ColorTargetState(BlendFunction.TRANSLUCENT),
			new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false),
			EntityRenderPipelineVariant.Lighting.NONE,
			true,
			false,
			true,
			true,
			false,
			true,
			false,
			false,
			true
			);

	private static final Function<Identifier, RenderType> GLOWING_EYES = Util.memoize(identifier -> {
		final RenderSetup renderSetup9 = RenderSetup.builder(stage -> {
			var pipeline = RenderPipelines.entity(new RenderPipelines.EntityParameters(EYES, stage));
			if (CustomPlayerModelsClient.irisLoaded)IrisPipelineSetup.setupEyes(pipeline, stage);
			return pipeline;
		}).withTexture("Sampler0", identifier)
				.sortOnUpload()
				.createRenderSetup();
		return RenderType.create("eyes", renderSetup9);
	});

	public static final RenderType ENTITY_COLOR = RenderTypes.entityTranslucent(Identifier.parse("cpm:textures/white.png"));

	public static final RenderType ENTITY_COLOR_EYES = glowingEyes(Identifier.parse("cpm:textures/white.png"));

	public static RenderType entityColorTranslucent() {
		return ENTITY_COLOR;
	}

	public static RenderType entityColorEyes() {
		return ENTITY_COLOR_EYES;
	}

	public static RenderType linesNoDepth() {
		return LINES_NO_DEPTH;
	}

	public static RenderType glowingEyes(Identifier rl) {
		return GLOWING_EYES.apply(rl);
	}
}
