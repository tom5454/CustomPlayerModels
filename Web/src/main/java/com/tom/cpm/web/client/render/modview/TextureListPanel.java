package com.tom.cpm.web.client.render.modview;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.tom.cpl.gui.IGui;
import com.tom.cpl.gui.elements.DropDownBox;
import com.tom.cpl.gui.elements.Label;
import com.tom.cpl.gui.elements.Panel;
import com.tom.cpl.math.Box;
import com.tom.cpl.util.NamedElement;
import com.tom.cpm.shared.model.TextureSheetType;
import com.tom.cpm.shared.skin.TextureProvider;

public class TextureListPanel extends Panel {
	private Map<TextureSheetType, TextureProvider> textures = new HashMap<>();
	private DropDownBox<NamedElement<TextureSheetType>> selected;
	private FilterList<TextureSheetType> sheets;
	private TextureViewPanel view;

	public TextureListPanel(IGui gui, TextureViewPanel view) {
		super(gui);
		this.view = view;
		List<NamedElement<TextureSheetType>> sheetTypes = Arrays.stream(TextureSheetType.VALUES).map(e -> new NamedElement<>(e, t -> gui.i18nFormat("label.cpm.texture." + t.name().toLowerCase(Locale.ROOT)))).collect(Collectors.toList());
		sheets = new FilterList<>(sheetTypes);
		this.selected = new DropDownBox<>(gui.getFrame(), sheets.getVisible());
		sheets.setBox(selected);

		addElement(new Label(gui, gui.i18nFormat("web-label.modview.texture")).setBounds(new Box(5, 5, 10, 10)));
		addElement(selected.setBounds(new Box(5, 20, 160, 20)));

		selected.setAction(this::updateTexture);
	}

	public void setter(Function<TextureSheetType, TextureProvider> getter) {
		textures.clear();
		for (TextureSheetType t : TextureSheetType.VALUES) {
			if (t.editable) {
				var sheet = getter.apply(t);
				if (sheet != null) {
					textures.put(t, sheet);
				}
			}
		}
		sheets.filter("list", textures::containsKey);
		updateTexture();
	}

	private void updateTexture() {
		if (selected.getSelected() != null) {
			TextureSheetType sheet = selected.getSelected().getElem();
			view.setTexture(textures.get(sheet));
		}
	}
}
