package com.tom.cpm.web.client.render.modview;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import com.tom.cpl.util.NamedElement;
import com.tom.cpm.shared.MinecraftClientAccess;
import com.tom.cpm.shared.animation.AnimationEngine.AnimationMode;
import com.tom.cpm.shared.animation.AnimationHandler;
import com.tom.cpm.shared.animation.AnimationRegistry;
import com.tom.cpm.shared.animation.AnimationState;
import com.tom.cpm.shared.animation.AnimationTrigger;
import com.tom.cpm.shared.animation.VanillaPose;
import com.tom.cpm.shared.config.Player;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.definition.ModelDefinition.ModelLoadingState;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData.Type;
import com.tom.cpm.shared.gui.ViewportCamera;
import com.tom.cpm.shared.io.ModelFile;
import com.tom.cpm.shared.parts.anim.menu.BoolParameterToggleButtonData;
import com.tom.cpm.shared.parts.anim.menu.DropdownButtonData;
import com.tom.cpm.shared.parts.anim.menu.GestureButtonType;
import com.tom.cpm.shared.parts.anim.menu.LegacyDropdownButtonData;
import com.tom.cpm.shared.parts.anim.menu.ValueParameterButtonData;
import com.tom.cpm.shared.util.Log;
import com.tom.cpm.web.client.WebMC;
import com.tom.cpm.web.client.java.Java;
import com.tom.cpm.web.client.util.GameProfile;

import elemental2.promise.Promise;

public class ModelViewer implements Viewer {
	private ModelFile fileData;
	private ViewportCamera cam;
	private GameProfile profile;
	private Player<?> player;
	private CompletableFuture<Void> finishedLoading = new CompletableFuture<>();
	private AnimationHandler animHandler;
	private AnimStatusPanel status;

	public ModelViewer() {
		cam = new ViewportCamera();
		cam.reset();
		animHandler = new AnimationHandler(this::getSelectedDefinition, AnimationMode.GUI);
		profile = new GameProfile(UUID.randomUUID(), "Web");
	}

	@Override
	public ModelDefinition getSelectedDefinition() {
		if(player == null)return null;
		ModelDefinition d = player.getModelDefinition();
		if (d != null && !finishedLoading.isDone()) {
			finishedLoading.complete(null);
		}
		if(d != null) {
			return d;
		}
		d = player.getModelDefinition0();
		if(d != null) {
			ModelLoadingState st = d.getResolveState();
			if(st == ModelLoadingState.NEW || st == ModelLoadingState.RESOLVING || st == ModelLoadingState.ERRORRED)
				return null;
		}
		return null;
	}

	@Override
	public ViewportCamera getCamera() {
		return cam;
	}

	@Override
	public void preRender() {
		ModelDefinition def = getSelectedDefinition();
		if (def != null) {
			try {
				AnimationRegistry reg = def.getAnimations();
				AnimationState state = status.collectState().liveState(reg);
				long time = MinecraftClientAccess.get().getPlayerRenderManager().getAnimationEngine().getTime();
				reg.tickAnimated(time, true);
				List<AnimationTrigger> anim = reg.getPoseAnimations(state.currentPose);
				animHandler.addAnimations(state, anim, state.currentPose);
				state.collectAnimations(p -> animHandler.addAnimations(state, reg.getPoseAnimations(p), p), reg);
				animHandler.animate(state, time);
			} catch (Exception e) {
				Log.warn("Error animating model", e);
				def.resetAnimationPos();
				animHandler.clear();
			}
		}
	}

	@Override
	public Promise<Void> load(String content) {
		return new Promise<>((res, rej) -> {
			try {
				fileData = ModelFile.load(new ByteArrayInputStream(Base64.getDecoder().decode(content)));
				initModel();
				Java.cfToPromise(res, rej, finishedLoading);
			} catch (IOException e1) {
				rej.onInvoke(e1);
			}
		});
	}

	@SuppressWarnings("unchecked")
	private void initModel() {
		if(fileData != null)MinecraftClientAccess.get().getDefinitionLoader().setModel(profile, fileData.getDataBlock(), false);
		player = MinecraftClientAccess.get().getDefinitionLoader().loadPlayer(profile, "gui");
	}

	@Override
	public void setup(AnimStatusPanel statusPanel) {
		this.status = statusPanel;
		finishedLoading.thenRunAsync(() -> {
			statusPanel.clear();
			EnumSet<VanillaPose> poses = EnumSet.noneOf(VanillaPose.class);
			ModelDefinition def = getSelectedDefinition();
			for (VanillaPose p : VanillaPose.VALUES) {
				if(p == VanillaPose.CUSTOM || p == VanillaPose.GLOBAL)continue;
				if (def.getAnimations().hasPoseAnimations(p)) {
					poses.add(p);
					AnimationDisplayData d = AnimationDisplayData.getFor(p);
					if(d.type == Type.POSE || d.type == Type.POSE_SERVER) {
						if (p == VanillaPose.STANDING || def.getAnimations().hasPoseAnimations(p))
							statusPanel.addPose(p);
					}
				}
			}
			def.getAnimations().getCustomPoses().values().forEach(statusPanel::addPose);
			String none = statusPanel.getGui().i18nFormat("label.cpm.layerNone");
			for (var a : def.getAnimations().getNamedActions()) {
				if (a.getType() == GestureButtonType.GESTURE) {
					statusPanel.gestures.add(new NamedElement<>(a.getName(), Function.identity()));
				} else if (a.getType() == GestureButtonType.BOOL_PARAMETER_TOGGLE) {
					BoolParameterToggleButtonData d = (BoolParameterToggleButtonData) a;
					boolean dv = (def.getAnimations().getParams().getDefaultParam(d.parameter) & d.mask) == d.mask;
					statusPanel.addLayer(a.getName(), dv);
				} else if (a.getType() == GestureButtonType.VALUE_PARAMETER_SLIDER) {
					ValueParameterButtonData d = (ValueParameterButtonData) a;
					statusPanel.addValueLayer(a.getName(), d.getDefaultValue());
				} else if (a.getType() == GestureButtonType.DROPDOWN) {
					if (a instanceof LegacyDropdownButtonData d) {
						for (var e : d.parameters.entrySet()) {
							int dv = def.getAnimations().getParams().getDefaultParam(e.getValue());
							statusPanel.addGroupLayer(a.getName(), e.getValue() == -1 ? none : e.getKey(), e.getValue() == -1 || dv > 0);
						}
					} else {
						DropdownButtonData d = (DropdownButtonData) a;
						int dv = def.getAnimations().getParams().getDefaultParam(d.parameter);
						for (int i = 0; i < d.opts.size(); i++) {
							String s = d.opts.get(i);
							statusPanel.addGroupLayer(a.getName(), s, i == dv);
						}
					}
				}
			}
			statusPanel.setPoseFilter(poses::contains);
			statusPanel.finish();
			statusPanel.textureList.setter(t -> def.getTexture(t, true));
		}, WebMC.getInstance()::executeOnGameThread);
	}
}