package com.tom.cpm.web.client.render.modview;

import com.tom.cpm.shared.gui.panel.ModelDisplayPanel.IModelDisplayPanel;

import elemental2.promise.Promise;

public interface Viewer extends IModelDisplayPanel {
	Promise<Void> load(String content);

	@Override
	default boolean doRender() {
		return true;
	}

	void setup(AnimStatusPanel statusPanel);
}