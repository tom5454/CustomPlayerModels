package com.tom.cpm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;

import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpm.shared.KeyBindings;

public class CPMKeyBindings implements IKeybind {
	private static KeyConflictCtx conflictCtx = new KeyConflictCtx();

	public static void init() {
		KeyBindings.register((name, code) -> {
			InputMappings.Input key = code != 0 ? InputMappings.Type.KEYSYM.getOrCreate(code) : InputMappings.UNKNOWN;
			return new CPMKeyBindings(name, conflictCtx, key);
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

	private final KeyBinding kb;
	private final String name;

	private CPMKeyBindings(String name, IKeyConflictContext ctx, InputMappings.Input defaultKey) {
		this.kb = new KeyBinding("key.cpm." + name, ctx, defaultKey, "key.cpm.category");
		this.name = name;
		ClientRegistry.registerKeyBinding(kb);
	}

	@Override
	public boolean isPressed(KeyboardEvent evt) {
		InputMappings.Input mouseKey = InputMappings.getKey(evt.keyCode, evt.scancode);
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
