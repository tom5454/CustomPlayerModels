package com.tom.cpm.web.client.render.modview;

import com.tom.cpl.gui.IGui;
import com.tom.cpl.gui.KeyboardEvent;
import com.tom.cpl.gui.MouseEvent;
import com.tom.cpl.gui.elements.GuiElement;
import com.tom.cpl.math.MathHelper;
import com.tom.cpl.math.Vec2i;
import com.tom.cpl.util.Image;
import com.tom.cpm.shared.skin.TextureProvider;

public class TextureViewPanel extends GuiElement {
	private int lastMx, lastMy;
	private boolean dragging;
	private float zoom;
	private int offX, offY;
	private Vec2i mouseCursorPos = new Vec2i();
	private static TextureProvider bg = new TextureProvider(new Image(2, 2), new Vec2i(2, 2));
	private TextureProvider texture;

	public TextureViewPanel(IGui gui) {
		super(gui);

		this.zoom = 0;
		int dark = gui.getColors().button_border;
		int light = gui.getColors().button_disabled;
		bg.getImage().setRGB(0, 0, dark);
		bg.getImage().setRGB(1, 0, light);
		bg.getImage().setRGB(0, 1, light);
		bg.getImage().setRGB(1, 1, dark);
		bg.texture.markDirty();
	}

	@Override
	public void draw(MouseEvent event, float partialTicks) {
		mouseCursorPos.x = event.x;
		mouseCursorPos.y = event.y;

		gui.pushMatrix();
		gui.setPosOffset(bounds);
		gui.setupCut();

		gui.drawBox(0, 0, bounds.w, bounds.h, gui.getColors().button_fill);

		if(texture != null) {
			if(zoom == 0) {
				zoom = bounds.h / (float) texture.getImage().getWidth();
			}
			int rw = (int) (zoom * texture.getImage().getWidth());
			int rh = (int) (zoom * texture.getImage().getHeight());

			bg.bind();
			gui.drawTexture(offX, offY, rw, rh, 0, 0, rw / 8f, rh / 8f);

			texture.bind();
			gui.drawTexture(offX, offY, rw, rh, 0, 0, 1, 1);
		}

		gui.popMatrix();
	}

	@Override
	public boolean mouseWheel(int x, int y, int dir) {
		if(bounds.isInBounds(x, y)) {
			zoom(x, y, dir);
			return true;
		}
		return false;
	}

	@Override
	public void mouseClick(MouseEvent event) {
		if(event.isHovered(bounds)) {
			lastMx = event.x;
			lastMy = event.y;
			dragging = true;
			event.consume();
		}
	}

	@Override
	public boolean mouseDrag(int x, int y, int btn) {
		if(bounds.isInBounds(x, y)) {
			if(dragging) {
				int dx = x - lastMx;
				int dy = y - lastMy;

				if (btn == 0 && texture != null) {
					offX += dx;
					offY += dy;
					offX = MathHelper.clamp(offX, (int) (-texture.getImage().getWidth() * zoom + 10), bounds.w - 10);
					offY = MathHelper.clamp(offY, (int) (-texture.getImage().getWidth() * zoom + 10), bounds.h - 10);
				}

				lastMx = x;
				lastMy = y;
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseRelease(int x, int y, int btn) {
		if(bounds.isInBounds(x, y) || dragging) {
			dragging = false;
			return true;
		}
		return false;
	}

	private void zoom(int x, int y, int dir) {
		if (texture == null)return;
		float zv = (dir * (zoom / 8f));
		float iw = texture.getImage().getWidth() * zoom;
		float ih = texture.getImage().getHeight() * zoom;
		zoom += zv;
		float niw = texture.getImage().getWidth() * zoom;
		float nih = texture.getImage().getHeight() * zoom;
		offX -= ((niw - iw) / 2) * MathHelper.clamp(Math.abs(1-(offX / (bounds.w / 2))), 0, 1);
		offY -= ((nih - ih) / 2) * MathHelper.clamp(Math.abs(1-(offY / (bounds.h / 2))), 0, 1);
		offX = MathHelper.clamp(offX, (int) (-texture.getImage().getWidth() * zoom + 10), bounds.w - 10);
		offY = MathHelper.clamp(offY, (int) (-texture.getImage().getWidth() * zoom + 10), bounds.h - 10);
	}

	@Override
	public void keyPressed(KeyboardEvent event) {
		if(!event.isConsumed() && bounds.isInBounds(mouseCursorPos)) {
			if(event.matches("+")) {
				zoom(mouseCursorPos.x, mouseCursorPos.y, 1);
			} else if(event.matches("-")) {
				zoom(mouseCursorPos.x, mouseCursorPos.y, -1);
			}
		}
	}

	public void setTexture(TextureProvider texture) {
		this.texture = texture;
		this.zoom = 0;
		this.offX = 0;
		this.offY = 0;
	}
}
