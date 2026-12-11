package com.tom.cpm.web.client.render.modview;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.google.common.base.Predicates;

import com.tom.cpl.gui.elements.Checkbox;
import com.tom.cpl.gui.elements.DropDownBox;
import com.tom.cpl.gui.elements.Label;
import com.tom.cpl.gui.elements.Panel;
import com.tom.cpl.gui.elements.Slider;
import com.tom.cpl.gui.util.FlowLayout;
import com.tom.cpl.math.Box;
import com.tom.cpl.util.NamedElement;
import com.tom.cpl.util.Pair;
import com.tom.cpm.shared.animation.IPose;
import com.tom.cpm.shared.animation.VanillaPose;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData.Slot;
import com.tom.cpm.shared.editor.anim.AnimationDisplayData.Type;

public class AnimStatusPanel extends Panel {
	private final PreviewAnimationState state = new PreviewAnimationState();
	private ModViewGui frm;
	private DropDownPanel<IPose> poseSel;
	private DropDownPanel<String> gestureSel;
	private Map<Slot, DropDownPanel<VanillaPose>> poseBoxes;
	private DropDownPanel<VanillaPose> handLeft;
	private DropDownPanel<VanillaPose> handRight;
	private DropDownPanel<VanillaPose> effects;
	private DropDownPanel<VanillaPose> layer;
	private Slider progressSlider;
	private FlowLayout layout, layersLayout;
	private Panel layers;
	private Map<String, Checkbox> toggleLayers = new HashMap<>();
	private Map<String, Slider> valueLayers = new HashMap<>();
	private Map<String, Pair<List<NamedElement<String>>, DropDownPanel<String>>> groupLayers = new HashMap<>();
	private List<FilterList<VanillaPose>> poseLists = new ArrayList<>();
	public TextureListPanel textureList;

	public final List<NamedElement<IPose>> poses;
	public final List<NamedElement<String>> gestures;
	public Predicate<VanillaPose> hasPose = Predicates.alwaysTrue();

	public AnimStatusPanel(ModViewGui frm, int w) {
		super(frm.getGui());
		this.frm = frm;

		setBounds(new Box(0, 0, w, 80));
		layout = new FlowLayout(this, 5, 1);
		layers = new Panel(gui);
		layers.setBounds(new Box(0, 0, w, 80));
		layersLayout = new FlowLayout(layers, 5, 1);

		poses = new ArrayList<>();
		poses.add(new NamedElement<>(VanillaPose.STANDING, this::poseToString));
		gestures = new ArrayList<>();
		gestures.add(new NamedElement<>(null, k -> gui.i18nFormat("label.cpm.no_gesture")));

		poseSel = createDropDown("label.cpm.pose", poses);

		gestureSel = createDropDown("label.cpm.gesture", gestures);

		Map<Slot, List<NamedElement<VanillaPose>>> slots = new TreeMap<>();
		for (VanillaPose p : VanillaPose.VALUES) {
			AnimationDisplayData d = AnimationDisplayData.getFor(p);
			if(d == null || d.layerSlot == null)continue;
			slots.computeIfAbsent(d.layerSlot, __ -> {
				List<NamedElement<VanillaPose>> l = new ArrayList<>();
				l.add(new NamedElement<>(null, ___ -> gui.i18nFormat("label.cpm.no_elements")));
				return l;
			}).add(new NamedElement<>(p, this::poseToString));
		}

		poseBoxes = new HashMap<>();

		progressSlider = new Slider(gui, gui.i18nFormat("label.cpm.animProgress", 0));
		progressSlider.setVisible(false);
		progressSlider.setBounds(new Box(5, 0, 160, 20));
		progressSlider.setValue(0f);
		progressSlider.setAction(() -> {
			progressSlider.setText(gui.i18nFormat("label.cpm.animProgress", (int) (progressSlider.getValue() * 100)));
		});

		FilterList<VanillaPose> handItemsOtherLeft = new FilterList<>(slots.get(Slot.LEFT_HAND).stream().
				filter(i -> i.getElem() != null).
				collect(Collectors.toList()));
		handItemsOtherLeft.elements.add(0, new NamedElement<>(null, ___ -> gui.i18nFormat("label.cpm.no_elements")));
		handItemsOtherLeft.elements.add(1, new NamedElement<>(VanillaPose.PUNCH_LEFT, this::poseToString));
		FilterList<VanillaPose> handItemsOtherRight = new FilterList<>(slots.get(Slot.RIGHT_HAND).stream().
				filter(i -> i.getElem() != null).
				collect(Collectors.toList()));
		handItemsOtherRight.elements.add(0, new NamedElement<>(null, ___ -> gui.i18nFormat("label.cpm.no_elements")));
		handItemsOtherRight.elements.add(1, new NamedElement<>(VanillaPose.PUNCH_RIGHT, this::poseToString));
		poseLists.add(handItemsOtherLeft);
		poseLists.add(handItemsOtherRight);

		List<NamedElement<VanillaPose>> layerItems = new ArrayList<>();
		layerItems.add(new NamedElement<>(null, ___ -> gui.i18nFormat("label.cpm.no_elements")));
		for (VanillaPose p : VanillaPose.VALUES) {
			AnimationDisplayData d = AnimationDisplayData.getFor(p);
			if(d == null || d.type != Type.PROGRESS)continue;
			layerItems.add(new NamedElement<>(p, this::poseToString));
		}
		var layerFilter = new FilterList<>(layerItems);
		poseLists.add(layerFilter);

		handLeft = createDropDown("label.cpm.animSlot.left_hand", handItemsOtherLeft);
		handRight = createDropDown("label.cpm.animSlot.right_hand", handItemsOtherRight);
		layer = createDropDown("web-label.modview.layer", layerFilter);
		handInterlock(handLeft, handRight, handItemsOtherRight);
		handInterlock(handRight, handLeft, handItemsOtherLeft);
		layer.dropDown.setAction(() -> {
			if (layer.getSelected().getElem() != null) {
				handItemsOtherLeft.filter("layer", e -> {
					return !e.hasStateGetter();
				});
				handItemsOtherRight.filter("layer", e -> {
					return !e.hasStateGetter();
				});
				progressSlider.setVisible(true);
			} else {
				handItemsOtherLeft.filter("layer", Predicates.alwaysTrue());
				handItemsOtherRight.filter("layer", Predicates.alwaysTrue());
				progressSlider.setVisible(false);
			}
			layout.reflow();
		});
		addElement(progressSlider);

		slots.remove(Slot.LEFT_HAND);
		slots.remove(Slot.RIGHT_HAND);
		slots.remove(Slot.PARROTS);

		for (Entry<Slot, List<NamedElement<VanillaPose>>> entry : slots.entrySet()) {
			Slot key = entry.getKey();
			FilterList<VanillaPose> val = new FilterList<>(entry.getValue());
			poseLists.add(val);

			DropDownPanel<VanillaPose> dropDown = createDropDown("label.cpm.animSlot." + key.name().toLowerCase(Locale.ROOT), val);
			poseBoxes.put(entry.getKey(), dropDown);
		}

		List<NamedElement<VanillaPose>> val = new ArrayList<>();
		val.add(new NamedElement<>(null, k -> gui.i18nFormat("label.cpm.animSlot.noEffect")));
		for (VanillaPose p : VanillaPose.VALUES) {
			AnimationDisplayData d = AnimationDisplayData.getFor(p);
			if(d == null || d.layerSlot != null || d.type != Type.LAYERS || p.hasStateGetter())continue;
			val.add(new NamedElement<>(p, this::poseToString));
		}
		var effectsFilter = new FilterList<>(val);
		poseLists.add(effectsFilter);
		effects = createDropDown("label.cpm.animSlot.effects", effectsFilter);

		addElement(layers);

		layout.reflow();
	}

	private void handInterlock(DropDownPanel<VanillaPose> self, DropDownPanel<VanillaPose> other, FilterList<VanillaPose> otherList) {
		self.dropDown.setAction(() -> {
			VanillaPose p = self.getSelected().getElem();
			if (p == null) {
				other.dropDown.setEnabled(true);
				otherList.filter("hand", Predicates.alwaysTrue());
			} else {
				AnimationDisplayData d = AnimationDisplayData.getFor(p);
				if (d.item != null && d.item.pose.isTwoHanded()) {
					other.dropDown.setEnabled(false);
				} else {
					other.dropDown.setEnabled(true);
					otherList.filter("hand", e -> {
						AnimationDisplayData dt = AnimationDisplayData.getFor(e);
						return dt.item == null || !dt.item.pose.isTwoHanded();
					});
				}
			}
			VanillaPose o = self.getSelected().getElem();
			if ((p != null && p.hasStateGetter()) || (o != null && o.hasStateGetter())) {
				progressSlider.setVisible(true);
				layer.dropDown.setEnabled(false);
			} else {
				progressSlider.setVisible(false);
				layer.dropDown.setEnabled(true);
			}
			layout.reflow();
		});
	}

	private class DropDownPanel<T> extends Panel {
		private DropDownBox<NamedElement<T>> dropDown;

		public DropDownPanel(String name, List<NamedElement<T>> val) {
			super(AnimStatusPanel.this.getGui());
			setBounds(new Box(0, 0, 170, 30));
			addElement(new Label(gui, name).setBounds(new Box(5, 2, 160, 10)));

			dropDown = new DropDownBox<>(frm, val);
			dropDown.setBounds(new Box(5, 10, 160, 20));
			addElement(dropDown);
		}

		public NamedElement<T> getSelected() {
			return dropDown.getSelected();
		}
	}

	private <T> DropDownPanel<T> createDropDown(String name, FilterList<T> val) {
		DropDownPanel<T> panel = createDropDown(name, val.getVisible());
		val.setBox(panel.dropDown);
		return panel;
	}

	private <T> DropDownPanel<T> createDropDown(String name, List<NamedElement<T>> val) {
		DropDownPanel<T> panel = new DropDownPanel<>(gui.i18nFormat(name), val);
		addElement(panel);
		return panel;
	}

	private String poseToString(IPose p) {
		return p.getName(gui, null);
	}

	public PreviewAnimationState collectState() {
		state.clear();
		NamedElement<IPose> pose = poseSel.getSelected();
		if(pose != null) {
			state.currentPose = pose.getElem();
		}
		NamedElement<String> gesture = gestureSel.getSelected();
		if(gesture != null && gesture.getElem() != null) {
			state.gesture = gesture.getElem();
		}
		for (var e : poseBoxes.entrySet()) {
			if (e.getValue().getSelected() != null)
				state.slots.put(e.getKey(), e.getValue().getSelected().getElem());
		}
		var left = handLeft.getSelected();
		var right = handRight.getSelected();
		var vlayer = layer.getSelected();
		if (left != null) {
			state.slots.put(Slot.LEFT_HAND, left.getElem());
			state.layers.put(left.getElem(), progressSlider.getValue());
		}
		if (right != null) {
			state.slots.put(Slot.RIGHT_HAND, right.getElem());
			state.layers.put(right.getElem(), progressSlider.getValue());
		}
		if (vlayer != null) {
			state.layers.put(vlayer.getElem(), progressSlider.getValue());
		}
		if (effects.getSelected() != null)
			state.effects.add(effects.getSelected().getElem());
		for (var e : toggleLayers.entrySet()) {
			if (e.getValue().isSelected())state.toggles.add(e.getKey());
		}
		for (var e : valueLayers.entrySet()) {
			state.values.put(e.getKey(), e.getValue().getValue());
		}
		for (var e : groupLayers.entrySet()) {
			var sel = e.getValue().getValue().getSelected();
			if (sel != null)
				state.groups.put(e.getKey(), sel.getElem());
		}
		return state;
	}

	public void clear() {
		poses.clear();
		gestures.clear();
		gestures.add(new NamedElement<>(null, k -> gui.i18nFormat("label.cpm.no_gesture")));
		layers.getElements().clear();
		groupLayers.clear();
	}

	public void addPose(IPose p) {
		poses.add(new NamedElement<>(p, this::poseToString));
	}

	public PreviewAnimationState getState() {
		return state;
	}

	public void gestureFinished() {
		gestureSel.dropDown.setSelected(null);
	}

	public void finish() {
		layersLayout.reflow();
		layout.reflow();
	}

	public void addLayer(String name, boolean def) {
		Checkbox box = new Checkbox(gui, name);
		box.setSelected(def);
		box.setBounds(new Box(5, 0, 80, 20));
		box.setAction(() -> {
			box.setSelected(!box.isSelected());
		});
		toggleLayers.put(name, box);
		layers.addElement(box);
	}

	public void addValueLayer(String name, float def) {
		Slider progressSlider = new Slider(gui, name + ": " + ((int) (def * 100)));
		progressSlider.setBounds(new Box(5, 0, 160, 20));
		progressSlider.setValue(def);
		progressSlider.setAction(() -> {
			progressSlider.setText(name + ": " + ((int) (progressSlider.getValue() * 100)));
		});
		valueLayers.put(name, progressSlider);
		layers.addElement(progressSlider);
	}

	public void addGroupLayer(String group, String name, boolean def) {
		var gr = groupLayers.computeIfAbsent(group, __ -> {
			List<NamedElement<String>> val = new ArrayList<>();
			DropDownPanel<String> panel = new DropDownPanel<>(group, val);
			layers.addElement(panel);
			return Pair.of(val, panel);
		});
		var el = new NamedElement<>(name, Function.identity());
		gr.getKey().add(el);
		if (def)gr.getValue().dropDown.setSelected(el);
	}

	public void setPoseFilter(Predicate<VanillaPose> pose) {
		poseLists.forEach(l -> l.filter("pose", pose));
	}
}
