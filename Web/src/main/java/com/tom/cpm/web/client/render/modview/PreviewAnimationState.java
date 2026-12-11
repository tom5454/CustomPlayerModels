package com.tom.cpm.web.client.render.modview;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import com.tom.cpl.util.Hand;
import com.tom.cpl.util.HandAnimation;
import com.tom.cpm.shared.animation.AnimationEngine.AnimationMode;
import com.tom.cpm.shared.animation.AnimationRegistry;
import com.tom.cpm.shared.animation.AnimationState;
import com.tom.cpm.shared.animation.AnimationState.VRState;
import com.tom.cpm.shared.animation.CustomPose;
import com.tom.cpm.shared.animation.IPose;
import com.tom.cpm.shared.animation.ServerAnimationState;
import com.tom.cpm.shared.animation.VanillaPose;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData.Slot;
import com.tom.cpm.shared.model.render.PlayerModelSetup.ArmPose;
import com.tom.cpm.shared.parts.anim.menu.BoolParameterToggleButtonData;
import com.tom.cpm.shared.parts.anim.menu.CustomPoseGestureButtonData;
import com.tom.cpm.shared.parts.anim.menu.DropdownButtonData;
import com.tom.cpm.shared.parts.anim.menu.GestureButtonType;
import com.tom.cpm.shared.parts.anim.menu.LegacyDropdownButtonData;
import com.tom.cpm.shared.parts.anim.menu.ValueParameterButtonData;

public class PreviewAnimationState {
	private final AnimationState state = new AnimationState(AnimationMode.GUI);
	public IPose currentPose;
	public String gesture;
	public Map<VanillaPose, Float> layers = new HashMap<>();
	public VanillaPose left, right;
	public List<VanillaPose> effects = new ArrayList<>();
	public Map<Slot, VanillaPose> slots = new HashMap<>();
	public Map<String, Float> values = new HashMap<>();
	public Set<String> toggles = new HashSet<>();
	public Map<String, String> groups = new HashMap<>();

	public AnimationState liveState(AnimationRegistry reg) {
		state.resetModel();
		state.resetPlayer();
		state.syncState = new ServerAnimationState();
		state.currentPose = currentPose;
		state.gestureData = reg.getParams().createSyncParams();
		state.mainHand = Hand.RIGHT;
		state.activeHand = Hand.RIGHT;
		state.swingingHand = Hand.RIGHT;
		if (currentPose instanceof CustomPose p) {
			for (var btn : reg.getNamedActions()) {
				if (btn instanceof CustomPoseGestureButtonData b && b.isPose() && b.getName().equals(p.getName())) {
					if (b.layerCtrl) {
						state.encodedState = b.gid;
					}
					state.gestureData[0] = (byte) b.id;
				}
			}
		}
		if (gesture != null) {
			for (var btn : reg.getNamedActions()) {
				if (btn instanceof CustomPoseGestureButtonData b && !b.isPose() && b.getName().equals(gesture)) {
					if (b.layerCtrl) {
						state.encodedState = b.gid;
					}
					state.gestureData[1] = (byte) b.id;
				}
			}
		}
		Stream.of(effects, slots.values(), layers.keySet()).flatMap(Collection::stream).distinct().forEach(p -> {
			if (p == null)return;
			switch (p) {
			case ARMOR_BODY: state.wearingBody = true; break;
			case ARMOR_BOOTS: state.wearingBoots = true; break;
			case ARMOR_HEAD: state.wearingHelm = true; break;
			case ARMOR_LEGS: state.wearingLegs = true; break;
			case BLOCKING_LEFT: state.leftArm = ArmPose.BLOCK; break;
			case BLOCKING_RIGHT: state.rightArm = ArmPose.BLOCK; break;
			case BOW_LEFT:
				state.leftArm = ArmPose.BOW_AND_ARROW;
				state.bowPullback = layers.getOrDefault(p, 0f);
				state.activeHand = Hand.LEFT;
				break;
			case BOW_RIGHT:
				state.rightArm = ArmPose.BOW_AND_ARROW;
				state.bowPullback = layers.getOrDefault(p, 0f);
				state.activeHand = Hand.RIGHT;
				break;
			case BRUSH_LEFT: state.leftArm = ArmPose.BRUSH; break;
			case BRUSH_RIGHT: state.rightArm = ArmPose.BRUSH; break;
			case CROSSBOW_CH_LEFT:
				state.leftArm = ArmPose.CROSSBOW_CHARGE;
				state.bowPullback = layers.getOrDefault(p, 0f);
				state.activeHand = Hand.LEFT;
				break;
			case CROSSBOW_CH_RIGHT:
				state.rightArm = ArmPose.CROSSBOW_CHARGE;
				state.bowPullback = layers.getOrDefault(p, 0f);
				state.activeHand = Hand.RIGHT;
				break;
			case CROSSBOW_LEFT: state.leftArm = ArmPose.CROSSBOW_HOLD; break;
			case CROSSBOW_RIGHT: state.rightArm = ArmPose.CROSSBOW_HOLD; break;
			case EATING_LEFT:
				state.usingAnimation = HandAnimation.EAT;
				state.activeHand = Hand.LEFT;
				break;
			case EATING_RIGHT:
				state.usingAnimation = HandAnimation.EAT;
				state.activeHand = Hand.RIGHT;
				break;
			case FIRST_PERSON_MOD: state.firstPersonMod = true; break;
			case FREEZING: state.isFreezing = true; break;
			case HOLDING_LEFT: state.leftArm = ArmPose.ITEM; break;
			case HOLDING_RIGHT: state.rightArm = ArmPose.ITEM; break;
			case HURT: state.hurtTime = 1; break;
			case INVISIBLE: state.invisible = true; break;
			case IN_GUI: state.inGui = true; break;
			case IN_MENU: state.syncState.inMenu = true; break;
			case ON_FIRE: state.isBurning = true; break;
			case PARROT_LEFT: state.parrotLeft = true; break;
			case PARROT_RIGHT: state.parrotRight = true; break;
			case PUNCH_LEFT:
				state.attackTime = layers.getOrDefault(p, 0f);
				state.swingingHand = Hand.LEFT;
				break;
			case PUNCH_RIGHT:
				state.attackTime = layers.getOrDefault(p, 0f);
				state.swingingHand = Hand.RIGHT;
				break;
			case SPEAR_LEFT:
				state.usingAnimation = HandAnimation.SPEAR;
				state.activeHand = Hand.LEFT;
				state.leftArm = ArmPose.SPEAR;
				break;
			case SPEAR_RIGHT:
				state.usingAnimation = HandAnimation.SPEAR;
				state.activeHand = Hand.RIGHT;
				state.rightArm = ArmPose.SPEAR;
				break;
			case SPYGLASS_LEFT:
				state.leftArm = ArmPose.SPYGLASS;
				state.activeHand = Hand.LEFT;
				break;
			case SPYGLASS_RIGHT:
				state.rightArm = ArmPose.SPYGLASS;
				state.activeHand = Hand.RIGHT;
				break;
			case TOOT_HORN_LEFT:
				state.leftArm = ArmPose.TOOT_HORN;
				state.activeHand = Hand.LEFT;
				break;
			case TOOT_HORN_RIGHT:
				state.rightArm = ArmPose.TOOT_HORN;
				state.activeHand = Hand.RIGHT;
				break;
			case TRIDENT_LEFT:
				state.leftArm = ArmPose.THROW_SPEAR;
				state.activeHand = Hand.LEFT;
				break;
			case TRIDENT_RIGHT:
				state.rightArm = ArmPose.THROW_SPEAR;
				state.activeHand = Hand.RIGHT;
				break;
			case VOICE_MUTED: state.voiceMuted = true; break;
			case VR_FIRST_PERSON: state.vrState = VRState.FIRST_PERSON; break;
			case VR_THIRD_PERSON_SITTING: state.vrState = VRState.THIRD_PERSON_SITTING; break;
			case VR_THIRD_PERSON_STANDING: state.vrState = VRState.THIRD_PERSON_STANDING; break;
			case WEARING_ELYTRA: state.wearingElytra = true; break;
			case WEARING_SKULL: state.hasSkullOnHead = true; break;
			case HEAD_ROTATION_PITCH:
				state.pitch = layers.getOrDefault(p, 0f);
				break;
			case HEAD_ROTATION_YAW:
				state.yaw = layers.getOrDefault(p, 0f);
				break;
			case HEALTH:
				state.syncState.health = layers.getOrDefault(p, 0f);
				break;
			case HUNGER:
				state.syncState.hunger = layers.getOrDefault(p, 0f);
				break;
			case AIR:
				state.syncState.air = layers.getOrDefault(p, 0f);
				break;
			case SPEAKING:
				state.speakLevel = layers.getOrDefault(p, 0f);
				break;
			case LIGHT:
				state.blockLight = (int) (layers.getOrDefault(p, 0f) * 15);
				break;
			default: break;
			}
		});
		for (var a : reg.getNamedActions()) {
			if (a.getType() == GestureButtonType.BOOL_PARAMETER_TOGGLE) {
				if (toggles.contains(a.getName())) {
					BoolParameterToggleButtonData d = (BoolParameterToggleButtonData) a;
					state.gestureData[d.parameter] = (byte) (state.gestureData[d.parameter] | d.mask);
				}
			} else if (a.getType() == GestureButtonType.VALUE_PARAMETER_SLIDER) {
				ValueParameterButtonData d = (ValueParameterButtonData) a;
				state.gestureData[d.parameter] = (byte) (values.getOrDefault(a.getName(), 0f) * 255f);
			} else if (a.getType() == GestureButtonType.DROPDOWN) {
				String v = groups.get(a.getName());
				if (v != null) {
					if (a instanceof LegacyDropdownButtonData d) {
						for (var e : d.parameters.entrySet()) {
							state.gestureData[e.getValue()] = (byte) (v.equals(e.getKey()) ? 1 : 0);
						}
					} else {
						DropdownButtonData d = (DropdownButtonData) a;
						if (v != null) {
							int i = d.opts.indexOf(v);
							state.gestureData[d.parameter] = (byte) i;
						}
					}
				}
			}
		}

		return state;
	}

	public void clear() {
		currentPose = VanillaPose.STANDING;
		gesture = null;
		left = null;
		right = null;
		layers.clear();
		effects.clear();
		slots.clear();
		values.clear();
		toggles.clear();
		groups.clear();
	}

	public VanillaPose getPose() {
		if (currentPose instanceof VanillaPose v)return v;
		return null;
	}
}
