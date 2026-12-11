package com.tom.cpm.shared;

import java.io.File;
import java.net.Proxy;
import java.util.List;
import java.util.function.Function;

import com.tom.cpl.block.BiomeHandler;
import com.tom.cpl.gui.Frame;
import com.tom.cpl.gui.IGui;
import com.tom.cpl.gui.elements.Panel;
import com.tom.cpl.render.RenderTypeBuilder;
import com.tom.cpl.tag.AllTagManagers;
import com.tom.cpl.util.DynamicTexture.ITexture;
import com.tom.cpl.util.ImageIO.IImageIO;
import com.tom.cpm.shared.config.Player;
import com.tom.cpm.shared.definition.ModelDefinitionLoader;
import com.tom.cpm.shared.gui.GestureGui;
import com.tom.cpm.shared.model.ScaleData;
import com.tom.cpm.shared.model.SkinType;
import com.tom.cpm.shared.network.ModelEventType;
import com.tom.cpm.shared.network.NetHandler;
import com.tom.cpm.shared.util.MojangAPI;

public interface MinecraftClientAccess {
	IPlayerRenderManager getPlayerRenderManager();
	ModelDefinitionLoader getDefinitionLoader();
	ITexture createTexture();
	void executeOnGameThread(Runnable r);

	default void executeNextFrame(Runnable r) {
		getDefinitionLoader().execute(() -> executeOnGameThread(r));//Create one frame delay
	}

	public static MinecraftClientAccess get() {
		return MinecraftObjectHolder.clientObject;
	}

	default Player<?> getClientPlayer() {
		return getDefinitionLoader().loadPlayer(getPlayerIDObject(), ModelDefinitionLoader.PLAYER_UNIQUE);
	}

	default Player<?> getCurrentClientPlayer() {
		Object v = getCurrentPlayerIDObject();
		if(v == null)return getClientPlayer();
		return getDefinitionLoader().loadPlayer(v, ModelDefinitionLoader.PLAYER_UNIQUE);
	}

	Object getPlayerIDObject();
	Object getCurrentPlayerIDObject();

	SkinType getSkinType();
	int getEncodedGesture();
	void setEncodedGesture(int value);
	boolean isInGame();
	File getGameDir();
	NetHandler<?, ?, ?> getNetHandler();
	void openGui(Function<IGui, Frame> creator);
	IImageIO getImageIO();
	MojangAPI getMojangAPI();
	void clearSkinCache();
	String getConnectedServer();
	List<Object> getPlayers();
	Proxy getProxy();
	RenderTypeBuilder<?, ?> getRenderBuilder();

	default Runnable openSingleplayer() {
		throw new UnsupportedOperationException();
	}

	public static enum ServerStatus {
		OFFLINE,
		UNAVAILABLE,
		SKIN_LAYERS_ONLY,
		INSTALLED
	}

	default void sendSkinUpdate() {
		getNetHandler().sendSkinData();
	}

	default void setModelScale(ScaleData scl) {
		getNetHandler().setScale(scl);
	}

	default ServerStatus getServerSideStatus() {
		return isInGame() ? getNetHandler().hasModClient() ? ServerStatus.INSTALLED : ServerStatus.SKIN_LAYERS_ONLY : ServerStatus.OFFLINE;
	}

	default void onLogOut() {
		getDefinitionLoader().clearServerData();
		getNetHandler().onLogOut();
	}

	default void populatePlatformSettings(String group, Panel panel) {
	}

	AllTagManagers getBuiltinTags();
	BiomeHandler<?> getBiomeHandler();

	@Deprecated
	default void executeLater(Runnable r) {
		executeOnGameThread(r);
	}

	default boolean requiresSelfEventForAnimation(ModelEventType type) {
		return false;
	}

	default void preTick(boolean paused) {
		if (!paused) {
			getPlayerRenderManager().getAnimationEngine().tick();
		}
	}

	default void postTick(boolean paused) {
		if (!isInGame()) {
			return;
		}

		if(KeyBindings.gestureMenuBinding.consumeClick()) {
			openGui(GestureGui::new);
		}

		if(KeyBindings.renderToggleBinding.consumeClick()) {
			Player.setEnableRendering(!Player.isEnableRendering());
		}

		getPlayerRenderManager().getAnimationEngine().updateKeys(KeyBindings.quickAccess);

		MinecraftCommonAccess.get().getApi().clientApi().tickListeners(paused);
	}
}
