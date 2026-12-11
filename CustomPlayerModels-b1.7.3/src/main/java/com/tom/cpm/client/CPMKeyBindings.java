package com.tom.cpm.client;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.input.Keyboard;

import net.minecraft.client.option.KeyBinding;
import net.modificationstation.stationapi.api.client.event.option.KeyBindingRegisterEvent;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {

	public static void init(KeyBindingRegisterEvent evt) {
		KeyBindings.register((name, code) -> {
			return new CPMKeyBindings(evt, name, code);
		}, new LWJGLKeyCodes());
	}

	public static List<IKeybind> kbs = new ArrayList<>();
	private final KeyBinding kb;
	private final String name;

	private CPMKeyBindings(KeyBindingRegisterEvent evt, String name, int defaultKey) {
		this.kb = new KeyBinding("key.cpm." + name, defaultKey);
		this.name = name;
		evt.keyBindings.add(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.code == evt.keyCode;
	}

	@Override
	public String getBoundKey() {
		return Keyboard.getKeyName(kb.code);
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isPressed() {
		return kb.code != Keyboard.KEY_NONE && Keyboard.isKeyDown(kb.code);
	}

	@Override
	public boolean consumeClick() {
		return isPressed();
	}
}
