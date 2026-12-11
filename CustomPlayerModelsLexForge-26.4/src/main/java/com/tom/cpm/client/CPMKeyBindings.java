package com.tom.cpm.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;

import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;

import com.mojang.blaze3d.platform.InputConstants;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {
	public static KeyMapping.Category category;
	private static KeyConflictCtx conflictCtx = new KeyConflictCtx();
	private static int KEY_ORDER = 0;

	public static void init(RegisterKeyMappingsEvent evt) {
		category = KeyMapping.Category.register(Identifier.tryBuild("cpm", "keys"));
		KeyBindings.register((name, code) -> {
			InputConstants.Key key = code != 0 ? InputConstants.Type.KEYBOARD.getOrCreate(code) : InputConstants.UNKNOWN;
			return new CPMKeyBindings(name, conflictCtx, key, evt);
		}, new SDLKeyCodes());
	}

	private static class KeyConflictCtx implements IKeyConflictContext {

		@Override
		public boolean isActive() {
			Minecraft mc = Minecraft.getInstance();
			return mc.gui.screen() instanceof GuiImpl || (!KeyConflictContext.GUI.isActive() && mc.player != null);
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			return other == this || other == KeyConflictContext.IN_GAME;
		}
	}

	private final KeyMapping kb;
	private final String name;

	private CPMKeyBindings(String name, IKeyConflictContext ctx, InputConstants.Key defaultKey, RegisterKeyMappingsEvent evt) {
		this.kb = new KeyMapping("key.cpm." + name, ctx, defaultKey, category, 0);
		this.name = name;
		evt.register(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		InputConstants.Key mouseKey = InputConstants.getKey(new KeyEvent(evt.keyCode, evt.scancode, KEY_ORDER++, false));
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
