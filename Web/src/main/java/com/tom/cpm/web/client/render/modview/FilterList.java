package com.tom.cpm.web.client.render.modview;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.tom.cpl.gui.elements.DropDownBox;
import com.tom.cpl.util.NamedElement;

public class FilterList<T> {
	public List<NamedElement<T>> elements;
	private List<NamedElement<T>> visible;
	private Map<String, Predicate<T>> filters = new HashMap<>();
	private DropDownBox<NamedElement<T>> box;

	public FilterList(List<NamedElement<T>> elements) {
		this.elements = elements;
	}

	public void filter(String name, Predicate<T> f) {
		var prevSel = box.getSelected();
		visible.clear();
		filters.put(name, f);
		elements.stream().filter(e -> {
			if (e.getElem() == null)return true;
			for (var p : filters.values()) {
				if (!p.test(e.getElem()))
					return false;
			}
			return true;
		}).forEach(visible::add);
		if (!visible.contains(prevSel)) {
			box.setSelected(visible.get(0));
		}
	}

	public void setBox(DropDownBox<NamedElement<T>> box) {
		this.box = box;
	}

	public List<NamedElement<T>> getVisible() {
		if (visible == null)
			this.visible = new ArrayList<>(elements);
		return visible;
	}
}
