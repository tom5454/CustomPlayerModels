package com.tom.cpm.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.platform.InputConstants;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {
	public static KeyMapping.Category category;

	public static void init() {
		category = KeyMapping.Category.register(ResourceLocation.tryBuild("cpm", "keys"));

		KeyBindings.register((name, code) -> {
			int key = code != 0 ? code : InputConstants.UNKNOWN.getValue();
			return new CPMKeyBindings(name, key);
		}, new GLFWKeyCodes());
	}

	private final KeyMapping kb;
	private final String name;

	private CPMKeyBindings(String name, int defaultKey) {
		this.kb = new KeyMapping("key.cpm." + name, defaultKey, category);
		this.name = name;
		KeyBindingHelper.registerKeyBinding(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.matches(new KeyEvent(evt.keyCode, evt.scancode, 0));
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
