package com.tom.cpm.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {

	public static void init() {
		KeyBindings.register((name, code) -> {
			int key = code != 0 ? code : InputMappings.UNKNOWN.getValue();
			return new CPMKeyBindings(name, key);
		}, new GLFWKeyCodes());
	}

	private final KeyBinding kb;
	private final String name;

	private CPMKeyBindings(String name, int defaultKey) {
		this.kb = new KeyBinding("key.cpm." + name, defaultKey, "key.cpm.category");
		this.name = name;
		KeyBindingHelper.registerKeyBinding(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.matches(evt.keyCode, evt.scancode);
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
