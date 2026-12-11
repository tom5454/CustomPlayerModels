package com.tom.cpm.client;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.platform.InputConstants;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {
	public static KeyMapping.Category category;

	public static void init() {
		category = KeyMapping.Category.register(Identifier.tryBuild("cpm", "keys"));

		KeyBindings.register((name, code) -> {
			int key = code != 0 ? code : InputConstants.UNKNOWN.getValue();
			return new CPMKeyBindings(name, key);
		}, new SDLKeyCodes());
	}

	private final KeyMapping kb;
	private final String name;

	private CPMKeyBindings(String name, int defaultKey) {
		this.kb = new KeyMapping("key.cpm." + name, defaultKey, category);
		this.name = name;
		KeyMappingHelper.registerKeyMapping(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.matches(new KeyEvent(evt.keyCode, evt.scancode, 0, false));
	}

	@Override
	public String getBoundKey() {
		return kb.getTranslatedKeyMessage().getString();
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isPressed() {
		return kb.isDown();
	}

	@Override
	public boolean consumeClick() {
		return kb.consumeClick();
	}
}
