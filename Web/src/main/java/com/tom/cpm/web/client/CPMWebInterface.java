package com.tom.cpm.web.client;

import com.google.gwt.core.client.GWT;

import com.tom.cpl.config.ModConfigFile;
import com.tom.cpl.gui.Frame;
import com.tom.cpm.web.client.render.GuiImpl;
import com.tom.cpm.web.client.render.RenderSystem;
import com.tom.cpm.web.client.util.LoggingPrintStream;

import elemental2.dom.DomGlobal;
import elemental2.dom.HTMLElement;
import jsinterop.base.Js;

/**
 * Entry point classes define <code>onModuleLoad()</code>.
 */
public class CPMWebInterface {
	private static WebEntry entry;

	private static void start() {
		DomGlobal.console.log("CPM web starting");
		System.setOut(new LoggingPrintStream("STDOUT", s -> DomGlobal.console.info(s)));
		System.setErr(new LoggingPrintStream("STDERR", s -> DomGlobal.console.error(s)));
		GWT.setUncaughtExceptionHandler(e -> {
			GWT.log("Uncaught exception", e);
		});
		RenderSystem.preloaded(() -> {
			entry.createInstance();
			RenderSystem.init(DomGlobal.window, CPMWebInterface::init);
		});
	}

	private static EventHandler init() {
		HTMLElement el = Js.uncheckedCast(RenderSystem.getDocument().getElementById("loadingBar"));
		el.style.display = "none";
		GuiImpl gui = new GuiImpl();
		try {
			entry.doLaunch(gui);
		} catch (Throwable e) {
			gui.setGui(new Frame(gui) {
				@Override public void initFrame(int width, int height) {}
			});
			gui.onGuiException("Error creating gui", e, true);
		}
		WebMC.getInstance().setGui(gui);
		return gui;
	}

	public static interface WebEntry {
		void doLaunch(GuiImpl gui);

		default WebMC createInstance() {
			return new WebMC(new ModConfigFile(DomGlobal.window, FS.hasImpl()), false, false);
		}
	}

	public static void init(WebEntry e) {
		entry = e;
		start();
	}
}
