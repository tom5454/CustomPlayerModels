package com.tom.cpm.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.gui.options.components.OptionsCategory;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {
	private static List<KeyBinding> allBinds = new ArrayList<>();

	public static void preInit() {
		KeyBindings.register((name, code) -> {
			return new CPMKeyBindings(name, code);
		}, new LWJGLKeyCodes());
	}

	public static void init() {
		OptionsCategory cpmBinds = new OptionsCategory("key.cpm.category");
		allBinds.forEach(kb -> cpmBinds.withComponent(new KeyBindingComponent(kb)));
		OptionsPages.CONTROLS.withComponent(cpmBinds);
	}

	private final KeyBinding kb;
	private final String name;

	private CPMKeyBindings(String name, int defaultKey) {
		this.kb = new KeyBinding("key.cpm." + name);
		if (defaultKey != 0)
			kb.setDefault(InputDevice.keyboard, defaultKey);
		this.name = name;
		GameSettings.keys.add(kb);
		allBinds.add(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		return kb.getKeyCode() == evt.keyCode;
	}

	@Override
	public String getBoundKey() {
		return kb.getKeyName();
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isPressed() {
		return kb.isPressed();
	}

	@Override
	public boolean consumeClick() {
		return isPressed();
	}
}
