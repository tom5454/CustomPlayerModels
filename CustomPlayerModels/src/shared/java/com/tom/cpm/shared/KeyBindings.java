package com.tom.cpm.shared;

import java.util.ArrayList;
import java.util.List;

import com.tom.cpl.gui.IKeybind;
import com.tom.cpl.gui.KeyCodes;

public class KeyBindings {
	public static IKeybind gestureMenuBinding, renderToggleBinding;
	public static IKeybind[] quickAccess = new IKeybind[IKeybind.QUICK_ACCESS_KEYBINDS_COUNT];
	public static List<IKeybind> allKeybinds = new ArrayList<>();

	public static void register(KeybindRegisterEvent event, KeyCodes keyCodes) {
		gestureMenuBinding = event.register("gestureMenu", keyCodes.KEY_H);
		renderToggleBinding = event.register("renderToggle", 0);
		allKeybinds.add(gestureMenuBinding);
		allKeybinds.add(renderToggleBinding);

		for (int i = 1;i<=IKeybind.QUICK_ACCESS_KEYBINDS_COUNT;i++) {
			IKeybind qa = event.register("qa_" + i, 0);
			quickAccess[i - 1] = qa;
			allKeybinds.add(qa);
		}
	}

	public static interface KeybindRegisterEvent {
		IKeybind register(String name, int keycode);
	}
}
