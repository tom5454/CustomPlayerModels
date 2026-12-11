package com.tom.cpm.web.client.render.modview;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.tom.cpl.gui.IGui;
import com.tom.cpl.math.Vec3f;
import com.tom.cpl.util.NamedElement;
import com.tom.cpl.util.Pair;
import com.tom.cpm.shared.MinecraftClientAccess;
import com.tom.cpm.shared.animation.AnimationEngine.AnimationMode;
import com.tom.cpm.shared.animation.AnimationType;
import com.tom.cpm.shared.animation.IAnimation;
import com.tom.cpm.shared.animation.StagedAnimation;
import com.tom.cpm.shared.animation.VanillaPose;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.editor.Editor;
import com.tom.cpm.shared.editor.anim.AnimKey;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData.Type;
import com.tom.cpm.shared.editor.anim.EditorAnim;
import com.tom.cpm.shared.gui.ViewportCamera;
import com.tom.cpm.shared.util.ErrorLog;
import com.tom.cpm.shared.util.ErrorLog.LogLevel;
import com.tom.cpm.shared.util.Log;
import com.tom.cpm.web.client.FS;

import elemental2.promise.Promise;

public class ProjectViewer implements Viewer {
	private Editor editor;
	private boolean loaded;
	private AnimStatusPanel status;
	private Set<PlayableAnim> animations = new HashSet<>();

	public ProjectViewer(IGui gui) {
		this.editor = new Editor();
		this.editor.setUI(gui);
		this.editor.loadDefaultPlayerModel();
		this.editor.camera.position = new Vec3f(2, 1.5f, 2);
	}

	@Override
	public ModelDefinition getSelectedDefinition() {
		return loaded ? editor.definition : null;
	}

	@Override
	public ViewportCamera getCamera() {
		return editor.camera;
	}

	@Override
	public void preRender() {
		editor.applyAnim = true;
		editor.playFullAnim = true;
		PreviewAnimationState state = status.collectState();
		editor.animsToPlay.clear();
		animations.forEach(a -> a.enable = false);
		if (state.currentPose != null) {
			editor.poseToApply = state.currentPose;
			for (PlayableAnim anim : animations) {
				if(anim.key.matches(editor.poseToApply)) {
					anim.enable = true;
				} else if(anim.key.pose == VanillaPose.GLOBAL) {
					anim.enable = true;
				}
			}
		}
		if(state.gesture != null) {
			for (PlayableAnim anim : animations) {
				if(anim.key.type == AnimationType.GESTURE && anim.key.name.equals(state.gesture)) {
					anim.enable = true;
				}
			}
		}
		editor.testPoses.clear();
		Stream.of(state.effects, state.slots.values(), state.layers.keySet()).flatMap(Collection::stream).distinct().forEach(p -> {
			if (p == null)return;
			editor.testPoses.add(p);
			for (PlayableAnim anim : animations) {
				if(anim.key.pose == p) {
					anim.enable = true;
				}
			}
		});
		for (PlayableAnim anim : animations) {
			if(anim.key.type == AnimationType.LAYER && (state.toggles.contains(anim.key.name) || state.groups.containsValue(anim.key.name))) {
				anim.enable = true;
			}
		}

		for (PlayableAnim anim : animations) {
			if(anim.key.type == AnimationType.VALUE_LAYER) {
				anim.enable = true;
			}
		}
		editor.animTestSliders.clear();
		editor.animTestSliders.putAll(state.values);
		for (VanillaPose p : VanillaPose.VALUES) {
			AnimationDisplayData d = AnimationDisplayData.getFor(p);
			if(d == null || d.type != Type.PROGRESS)continue;
			if (state.layers.containsKey(p)) {
				editor.animTestSliders.put("__pose", state.layers.getOrDefault(p, 0f));
			}
		}
		animations.stream().flatMap(PlayableAnim::get).sorted((a, b) -> Integer.compare(a.getPriority(), b.getPriority())).forEach(editor.animsToPlay::add);

		editor.preRender();
	}

	@Override
	public Promise<Void> load(String content) {
		return new Promise<>((res, rej) -> {
			FS.mount(content, "download.cpmproject");
			editor.load(new File("/mnt/download.cpmproject")).handle((v, ex) -> {
				if(ex != null) {
					Log.warn("Error loading project file", ex);
					ErrorLog.addFormattedLog(LogLevel.ERROR, "label.cpm.error.load", ex);
					rej.onInvoke(ex);
				} else {
					loaded = true;
					res.onInvoke((Void) null);
				}
				return null;
			});
		});
	}

	@Override
	public void setup(AnimStatusPanel statusPanel) {
		this.status = statusPanel;
		editor.updateGui.add(() -> {
			statusPanel.clear();
			EnumSet<VanillaPose> poses = EnumSet.noneOf(VanillaPose.class);
			for (VanillaPose p : VanillaPose.VALUES) {
				if(p == VanillaPose.CUSTOM || p == VanillaPose.GLOBAL)continue;
				if (editor.animations.stream().anyMatch(a -> a.pose == p)) {
					poses.add(p);
					AnimationDisplayData d = AnimationDisplayData.getFor(p);
					if(d.type == Type.POSE || d.type == Type.POSE_SERVER) {
						if (p == VanillaPose.STANDING)
							statusPanel.addPose(p);
					}
				}
			}

			animations = editor.animations.stream().map(a -> Pair.of(new AnimKey(a), a)).filter(a -> a.getKey().type != null).
					collect(Collectors.groupingBy(Pair::getKey)).entrySet().stream().
					map(me -> new PlayableAnim(me.getKey(), me.getValue().stream().map(Pair::getValue).collect(Collectors.toList()))).
					collect(Collectors.toSet());

			Set<String> addedLayers = new HashSet<>();
			List<PlayableAnim> customLayersList = new ArrayList<>();
			animations.forEach(a -> {
				if(a.key.type.isCustom()) {
					if(a.key.type == AnimationType.CUSTOM_POSE) {
						String name = a.key.name;
						statusPanel.poses.add(new NamedElement<>(a.key.pose, k -> name));
					} else if(a.key.type.isLayer()) {
						addedLayers.add(a.key.name);
						customLayersList.add(a);
					} else if(a.key.type == AnimationType.GESTURE) {
						statusPanel.gestures.add(new NamedElement<>(a.key.name, Function.identity()));
					}
				}
			});
			customLayersList.stream().sorted(Comparator.comparing(p -> p.key.name)).forEach(a -> {
				float def = a.anims.get(0).layerDefault;
				if (a.key.type == AnimationType.VALUE_LAYER) {
					statusPanel.addValueLayer(a.key.name, def);
				} else if(a.anims.get(0).group != null) {
					statusPanel.addGroupLayer(a.anims.get(0).group, a.key.name, def > 0);
				} else {
					statusPanel.addLayer(a.key.name, def > 0);
				}
			});
			statusPanel.setPoseFilter(poses::contains);
			statusPanel.finish();
			statusPanel.textureList.setter(t -> {
				var et = editor.textures.get(t);
				if (et == null)return null;
				return et.provider;
			});
		});
	}

	private class PlayableAnim {
		private final List<EditorAnim> anims;
		private final AnimKey key;
		private StagedAnimation handler;
		private long playStartTime;
		private boolean enable, playing;
		private int duration;

		public PlayableAnim(AnimKey key, List<EditorAnim> anims) {
			this.anims = anims;
			this.key = key;
			if(anims.stream().anyMatch(e -> e.type.isStaged())) {
				handler = new StagedAnimation();
				anims.forEach(a -> {
					if(a.type == AnimationType.SETUP)handler.addPre(a);
					else if(a.type == AnimationType.FINISH)handler.addPost(a);
					else handler.addPlay(a, a.mustFinish);
				});
			}
			if(key.type == AnimationType.GESTURE) {
				duration = anims.stream().mapToInt(a -> a.loop ? 0 : a.duration).max().orElse(0);
			}
		}

		public Stream<TestAnim> get() {
			long playTime = MinecraftClientAccess.get().getPlayerRenderManager().getAnimationEngine().getTime();
			if(enable && !playing) {
				playStartTime = playTime;
				playing = true;
				if(handler != null) {
					handler.getAll().forEach(a -> a.prepare(AnimationMode.PLAYER));
				}
			} else if(!enable) {
				playing = false;
			}

			if(enable && key.type == AnimationType.GESTURE) {
				if(playTime - playStartTime > duration && !anims.stream().anyMatch(a -> a.loop))
					status.gestureFinished();
			}
			return (handler != null ?
					handler.getAll().stream().filter(v -> enable || !v.checkAndUpdateRemove(AnimationMode.PLAYER)) :
						(enable ? anims.stream() : Stream.<IAnimation>empty())
					).map(TestAnim::new);
		}

		private class TestAnim implements Runnable {
			private IAnimation anim;

			public TestAnim(IAnimation anim) {
				this.anim = anim;
			}

			@Override
			public void run() {
				long playTime = MinecraftClientAccess.get().getPlayerRenderManager().getAnimationEngine().getTime();
				anim.animate(null, playTime - playStartTime, editor.definition, AnimationMode.PLAYER);
			}

			public int getPriority() {
				return anim.getPriority(AnimationMode.PLAYER);
			}
		}
	}
}