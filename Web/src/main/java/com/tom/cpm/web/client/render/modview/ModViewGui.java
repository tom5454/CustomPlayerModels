package com.tom.cpm.web.client.render.modview;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.tom.cpl.gui.Frame;
import com.tom.cpl.gui.IGui;
import com.tom.cpl.gui.MouseEvent;
import com.tom.cpl.gui.elements.Panel;
import com.tom.cpl.gui.elements.ScrollPanel;
import com.tom.cpl.gui.util.HorizontalLayout;
import com.tom.cpl.gui.util.TabbedPanelManager;
import com.tom.cpl.math.Box;
import com.tom.cpl.math.MatrixStack;
import com.tom.cpl.math.Vec3f;
import com.tom.cpl.util.Hand;
import com.tom.cpl.util.ItemSlot;
import com.tom.cpm.shared.MinecraftClientAccess;
import com.tom.cpm.shared.animation.VanillaPose;
import com.tom.cpm.shared.editor.DisplayItem;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData.Slot;
import com.tom.cpm.shared.gui.panel.ModelDisplayPanel;
import com.tom.cpm.shared.model.builtin.VanillaPlayerModel;
import com.tom.cpm.shared.model.render.PlayerModelSetup;
import com.tom.cpm.shared.model.render.PlayerModelSetup.ArmPose;
import com.tom.cpm.shared.util.PlayerModelLayer;
import com.tom.cpm.web.client.java.Java;
import com.tom.cpm.web.client.util.CDNUtil;

import elemental2.dom.DomGlobal;

public class ModViewGui extends Frame {
	private String error;
	private Viewer viewer;
	private AnimStatusPanel statusPanel;
	private TabbedPanelManager tabs;
	private HorizontalLayout topPanel;

	public ModViewGui(IGui gui) {
		super(gui);

		String type = Java.getQueryVariable("type");
		viewer = switch (type) {
		case "project" -> new ProjectViewer(gui);
		case "model" -> new ModelViewer();
		default -> throw new IllegalArgumentException("Unexpected viewer type: " + type);
		};

		String id = Java.getQueryVariable("file");
		CDNUtil.fetchFromCDN(id).then(d -> {
			return viewer.load(d);
		}).catch_(err -> {
			DomGlobal.console.log("Error loading model: " + id, err);
			error = String.valueOf(err);
			return null;
		});
	}

	@Override
	public void initFrame(int width, int height) {
		tabs = new TabbedPanelManager(gui);
		tabs.setBounds(new Box(0, 20, width, height - 20));
		addElement(tabs);

		Panel topPanel = new Panel(gui);
		topPanel.setBounds(new Box(0, 0, width, 20));
		topPanel.setBackgroundColor(gui.getColors().menu_bar_background);
		addElement(topPanel);
		this.topPanel = new HorizontalLayout(topPanel);

		Panel mainPanel = new Panel(gui);
		mainPanel.setBounds(new Box(0, 0, width, height - 20));
		this.topPanel.add(tabs.createTab(gui.i18nFormat("tab.cpm.model"), mainPanel));

		ModelDisplayPanel modelPanel = new ModelDisplayPanel(this, viewer) {

			@Override
			public void draw(MouseEvent event, float partialTicks) {
				if (error != null) {
					setLoadingText(gui.i18nFormat("label.cpm.errorLoadingModel", error));
				}
				super.draw(event, partialTicks);
			}

			@Override
			public DisplayItem getHeldItem(ItemSlot hand) {
				var sl = statusPanel.getState().slots;
				VanillaPose pose = sl.get(Slot.get(hand));
				if (pose != null) {
					var d = AnimationDisplayData.getFor(pose);
					if (d.item != null)
						return d.item;
				}
				return DisplayItem.NONE;
			}

			@Override
			protected int getItemState(ItemSlot slot, int maxStates) {
				var sl = statusPanel.getState().slots;
				float progress = 0;
				AnimationDisplayData data = null;
				VanillaPose pose = sl.get(Slot.get(slot));
				if (pose != null) {
					data = AnimationDisplayData.getFor(pose);
					progress = statusPanel.getState().layers.getOrDefault(pose, 0f);
				}

				DisplayItem i = getHeldItem(slot);
				if(i == DisplayItem.CROSSBOW) {
					if(data == AnimationDisplayData.CROSSBOW_CH_LEFT || data == AnimationDisplayData.CROSSBOW_CH_RIGHT)
						return (int) Math.min(progress * 3 + 1, maxStates - 1);
				} else if(i == DisplayItem.BOW) {
					return (int) Math.min(progress * 3, maxStates - 1);
				}
				return 0;
			}

			protected Hand poseModel0(VanillaPlayerModel p) {
				var sl = statusPanel.getState().slots;
				float progress = 0;
				AnimationDisplayData data = null;
				VanillaPose pose = sl.get(Slot.LEFT_HAND);
				if (pose != null) {
					data = AnimationDisplayData.getFor(pose);
					progress = statusPanel.getState().layers.getOrDefault(pose, 0f);
				} else {
					pose = sl.get(Slot.RIGHT_HAND);
					if (pose != null) {
						data = AnimationDisplayData.getFor(pose);
						progress = statusPanel.getState().layers.getOrDefault(pose, 0f);
					}
				}
				if(data == AnimationDisplayData.CROSSBOW_CH_LEFT || data == AnimationDisplayData.CROSSBOW_CH_RIGHT) {
					p.useAmount = progress;
					if(p.leftArmPose == ArmPose.CROSSBOW_HOLD)p.leftArmPose = ArmPose.CROSSBOW_CHARGE;
					if(p.rightArmPose == ArmPose.CROSSBOW_HOLD)p.rightArmPose = ArmPose.CROSSBOW_CHARGE;
				} else if(data == AnimationDisplayData.BOW_LEFT || data == AnimationDisplayData.BOW_RIGHT)
					p.useAmount = progress;
				else if(data == AnimationDisplayData.PUNCH_LEFT) {
					p.attackTime = progress;
					return Hand.LEFT;
				} else if(data == AnimationDisplayData.PUNCH_RIGHT)
					p.attackTime = progress;
				return Hand.RIGHT;
			}

			@Override
			protected Set<PlayerModelLayer> getArmorLayers() {
				var sl = statusPanel.getState().slots;
				Set<PlayerModelLayer> set = new HashSet<>();
				handleLayer(sl, set, Slot.HEAD, VanillaPose.ARMOR_HEAD, PlayerModelLayer.HELMET);
				handleLayer(sl, set, Slot.BODY, VanillaPose.ARMOR_BODY, PlayerModelLayer.BODY);
				handleLayer(sl, set, Slot.LEGS, VanillaPose.ARMOR_LEGS, PlayerModelLayer.LEGS);
				handleLayer(sl, set, Slot.BOOTS, VanillaPose.ARMOR_BOOTS, PlayerModelLayer.BOOTS);
				return set;
			}

			private void handleLayer(Map<Slot, VanillaPose> slots, Set<PlayerModelLayer> set, Slot key, VanillaPose pose, PlayerModelLayer layer) {
				if (slots.get(key) == pose) {
					set.add(layer);
				}
			}

			@Override
			protected void poseModel(VanillaPlayerModel p, MatrixStack stack, float partialTicks) {
				p.reset();
				p.setAllVisible(true);
				p.rightArmPose = getHeldItem(ItemSlot.RIGHT_HAND).pose;
				p.leftArmPose = getHeldItem(ItemSlot.LEFT_HAND).pose;
				Hand hand = poseModel0(p);
				PlayerModelSetup.setRotationAngles(p, 0, 0, hand, false);
				var sl = statusPanel.getState().layers;

				float lsa = 0.75f;
				float pt = MinecraftClientAccess.get().getPlayerRenderManager().getAnimationEngine().getTicks() + partialTicks;
				float ls = pt * 0.2f - 1.5f;
				VanillaPose pose = statusPanel.getState().getPose();
				if (pose != null) {
					switch (pose) {
					case SLEEPING:
						stack.translate(0.0D, 1.501F, 0.0D);
						stack.rotate(Vec3f.POSITIVE_Z.getDegreesQuaternion(-90));
						stack.rotate(Vec3f.POSITIVE_Y.getDegreesQuaternion(270.0F));
						break;

					case SNEAKING:
						p.crouching = true;
						PlayerModelSetup.setRotationAngles(p, 0, 0, hand, false);
						break;

					case SNEAK_WALK:
						p.crouching = true;
						PlayerModelSetup.setRotationAngles(p, ls, lsa, hand, false);
						break;

					case RIDING:
						p.riding = true;
						PlayerModelSetup.setRotationAngles(p, 0, 0, hand, false);
						break;

					case FLYING:
					case TRIDENT_SPIN:
						stack.translate(0.0D, 1.0D, -0.5d);
						stack.rotate(Vec3f.POSITIVE_X.getDegreesQuaternion(90));
						p.head.xRot = -(float)Math.PI / 4F;
						break;

					case RUNNING:
						PlayerModelSetup.setRotationAngles(p, ls, 1, hand, false);
						break;

					case SWIMMING:
					case CRAWLING:
						PlayerModelSetup.setRotationAngles(p, ls, lsa, hand, true);
						stack.translate(0.0D, 1.0D, -0.5d);
						stack.rotate(Vec3f.POSITIVE_X.getDegreesQuaternion(90));
						break;

					case WALKING:
						PlayerModelSetup.setRotationAngles(p, ls, lsa, hand, false);
						break;

					case SKULL_RENDER:
						p.setAllVisible(false);
						p.head.visible = true;
						stack.translate(0.0D, 1.501F, 0.0D);
						break;

					case HEAD_ROTATION_YAW:
						p.head.yRot = (float) Math.toRadians((sl.getOrDefault(VanillaPose.HEAD_ROTATION_YAW, 0f)) * 180 - 90);
						break;

					case HEAD_ROTATION_PITCH:
						p.head.xRot = (float) -Math.toRadians((1f - sl.getOrDefault(VanillaPose.HEAD_ROTATION_PITCH, 0f)) * 180 - 90);
						break;

					default:
						break;
					}
				}
			}
		};
		modelPanel.setLoadingText(gui.i18nFormat("label.cpm.loading"));
		modelPanel.setBackgroundColor(gui.getColors().panel_background);
		modelPanel.setBounds(new Box(0, 0, width * 2 / 3, height - 20));
		mainPanel.addElement(modelPanel);

		ScrollPanel scp = new ScrollPanel(gui);
		statusPanel = new AnimStatusPanel(this, width / 3);
		scp.setDisplay(statusPanel);
		scp.setBounds(new Box(width * 2 / 3, 0, width / 3, height - 20));
		mainPanel.addElement(scp);

		Panel texturePanel = new Panel(gui);
		texturePanel.setBounds(new Box(0, 0, width, height - 20));
		this.topPanel.add(tabs.createTab(gui.i18nFormat("tab.cpm.texture"), texturePanel));

		TextureViewPanel texture = new TextureViewPanel(gui);
		texture.setBounds(new Box(0, 0, width * 2 / 3, height - 20));
		texturePanel.addElement(texture);

		TextureListPanel textureList = new TextureListPanel(gui, texture);
		textureList.setBounds(new Box(width * 2 / 3, 0, width / 3, height - 20));
		texturePanel.addElement(textureList);
		statusPanel.textureList = textureList;

		viewer.setup(statusPanel);
	}
}
