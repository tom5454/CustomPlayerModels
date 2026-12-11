package com.tom.cpm.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

import com.mojang.blaze3d.platform.InputConstants;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {
	private static KeyConflictCtx conflictCtx = new KeyConflictCtx();

	public static void init(RegisterKeyMappingsEvent evt) {
		KeyBindings.register((name, code) -> {
			InputConstants.Key key = code != 0 ? InputConstants.Type.KEYSYM.getOrCreate(code) : InputConstants.UNKNOWN;
			return new CPMKeyBindings(name, conflictCtx, key, evt);
		}, new GLFWKeyCodes());
	}

	private static class KeyConflictCtx implements IKeyConflictContext {

		@Override
		public boolean isActive() {
			Minecraft mc = Minecraft.getInstance();
			return mc.screen instanceof GuiImpl || (!KeyConflictContext.GUI.isActive() && mc.player != null);
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			return other == this || other == KeyConflictContext.IN_GAME;
		}
	}
	private final KeyMapping kb;
	private final String name;

	private CPMKeyBindings(String name, IKeyConflictContext ctx, InputConstants.Key defaultKey, RegisterKeyMappingsEvent evt) {
		this.kb = new KeyMapping("key.cpm." + name, ctx, defaultKey, "key.cpm.category");
		this.name = name;
		evt.register(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		InputConstants.Key mouseKey = InputConstants.getKey(evt.keyCode, evt.scancode);
		return kb.isActiveAndMatches(mouseKey);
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
