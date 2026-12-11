package com.tom.cpm.client;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

import cpw.mods.fml.client.registry.ClientRegistry;

public class CPMKeyBindings implements IKeybind {

	public static void init() {
		KeyBindings.register((name, code) -> {
			return new CPMKeyBindings(name, code);
		}, new LWJGLKeyCodes());
	}

	private final KeyBinding kb;
	private final String name;

	private CPMKeyBindings(String name, int defaultKey) {
		this.kb = new KeyBinding("key.cpm." + name, defaultKey, "key.cpm.category");
		this.name = name;
		ClientRegistry.registerKeyBinding(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.getKeyCode() == evt.keyCode;
	}

	@Override
	public String getBoundKey() {
		return GameSettings.getKeyDisplayString(kb.getKeyCode());
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isPressed() {
		return kb.getIsKeyPressed();
	}

	@Override
	public boolean consumeClick() {
		return kb.isPressed();
	}
}
