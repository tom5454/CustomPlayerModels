package com.tom.cpm.client;

import net.minecraft.src.GameSettings;
import net.minecraft.src.KeyBinding;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

import cpw.mods.fml.client.FMLClientHandler;

public class CPMKeyBindings implements IKeybind {

	public static void init() {
		KeyBindings.register((name, code) -> {
			return new CPMKeyBindings(name, code);
		}, new LWJGLKeyCodes());

		GameSettings gs = FMLClientHandler.instance().getClient().gameSettings;
		gs.keyBindings = (KeyBinding[]) KeyBinding.keybindArray.toArray(gs.keyBindings);
	}

	private final KeyBinding kb;
	private final String name;

	private CPMKeyBindings(String name, int defaultKey) {
		this.kb = new KeyBinding("key.cpm." + name, defaultKey);
		this.name = name;
		KeyBinding.keybindArray.add(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.keyCode == evt.keyCode;
	}

	@Override
	public String getBoundKey() {
		return GameSettings.getKeyDisplayString(kb.keyCode);
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isPressed() {
		return kb.pressed;
	}

	@Override
	public boolean consumeClick() {
		return kb.isPressed();
	}
}
