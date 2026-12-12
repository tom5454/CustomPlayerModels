package com.tom.cpm.client;

import net.irisshaders.iris.pipeline.IrisPipelines;
import net.irisshaders.iris.pipeline.programs.ShaderKey;
import net.minecraft.client.renderer.oit.OitStage;

import com.mojang.blaze3d.pipeline.RenderPipeline;

public class IrisPipelineSetup {
	private static boolean registeredEyes;

	public static void setupEyes(RenderPipeline pipeline, OitStage stage) {
		if (stage == null && !registeredEyes) {
			IrisPipelines.assignPipeline(pipeline, ShaderKey.ENTITIES_EYES);
			IrisPipelines.assignPipelineShadow(pipeline, ShaderKey.SHADOW_ENTITIES_CUTOUT);
			registeredEyes = true;
		}
	}
}
