package com.tom.cpm.client;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.network.chat.Component;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterPictureInPictureRendererEvent;
import net.minecraftforge.client.event.RenderAvatarEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.listener.ObjBooleanBiConsumer;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import com.tom.cpl.tag.AllTagManagers;
import com.tom.cpm.client.GuiGraphicsExtractorEx.RegistrationHandler;
import com.tom.cpm.common.Command;
import com.tom.cpm.shared.config.ConfigKeys;
import com.tom.cpm.shared.config.ModConfig;
import com.tom.cpm.shared.editor.gui.EditorGui;
import com.tom.cpm.shared.gui.SettingsGui;

public class CustomPlayerModelsClient extends ClientBase {
	public static final CustomPlayerModelsClient INSTANCE = new CustomPlayerModelsClient();

	public void preInit(FMLJavaModLoadingContext ctx) {
		init0();
		RegisterKeyMappingsEvent.BUS.addListener(CPMKeyBindings::init);
		RegisterClientReloadListenersEvent.BUS.addListener(INSTANCE::registerReloadListeners);
		RegisterPictureInPictureRendererEvent.BUS.addListener(INSTANCE::registerPip);
		ctx.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((mc, scr) -> new GuiImpl(SettingsGui::new, scr)));
	}

	public void init() {
		RenderAvatarEvent.Pre.BUS.addListener((Consumer<RenderAvatarEvent.Pre>) this::playerRenderPre);
		RenderAvatarEvent.Pre.BUS.addListener((ObjBooleanBiConsumer<RenderAvatarEvent.Pre>) this::playerRenderPreC);
		RenderAvatarEvent.Post.BUS.addListener(this::playerRenderPost);
		ScreenEvent.Init.Post.BUS.addListener(this::initGui);
		RenderTickEvent.Pre.BUS.addListener(this::renderTick);
		ClientTickEvent.Pre.BUS.addListener(this::clientTickPre);
		ClientTickEvent.Post.BUS.addListener(this::clientTickPost);
		ScreenEvent.Opening.BUS.addListener(this::openGui);
		ScreenEvent.Render.Pre.BUS.addListener(this::drawGuiPre);
		ScreenEvent.Render.Post.BUS.addListener(this::drawGuiPost);
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(this::onLogout);
		RegisterClientCommandsEvent.BUS.addListener(this::registerClientCommands);
		//FMLJavaModLoadingContext.get().getModEventBus().addListener(this::registerShaders0);
		init1();
	}

	private void playerRenderPre(RenderAvatarEvent.Pre event) {
		PlayerRenderStateAccess sa = (PlayerRenderStateAccess) event.getState();
		if (sa.cpm$getPlayer() != null) {
			playerRenderPre(sa, event.getRenderer().getModel(), event.getState());
		}
	}

	private void playerRenderPreC(RenderAvatarEvent.Pre event, boolean cancelled) {
		if(cancelled)playerRenderPost(event.getRenderer().getModel());
	}

	private void playerRenderPost(RenderAvatarEvent.Post event) {
		playerRenderPost(event.getRenderer().getModel());
	}

	private void initGui(ScreenEvent.Init.Post evt) {
		if((evt.getScreen() instanceof TitleScreen && ModConfig.getCommonConfig().getSetBoolean(ConfigKeys.TITLE_SCREEN_BUTTON, true)) ||
				evt.getScreen() instanceof SkinCustomizationScreen) {
			Screen screen = evt.getScreen();
			Button btn = Button.builder(Component.translatable("button.cpm.open_editor"),
					b -> Minecraft.getInstance().gui.setScreen(new GuiImpl(EditorGui::new, screen))
					).bounds(0, 0, 100, 20).build();
			evt.addListener(btn);
			((List) evt.getScreen().children()).add(btn);
		}
	}

	private void renderTick(RenderTickEvent.Pre evt) {
		mc.getPlayerRenderManager().getAnimationEngine().update(evt.timer().getGameTimeDeltaPartialTick(true));
	}

	private void clientTickPre(ClientTickEvent.Pre evt) {
		mc.preTick(Minecraft.getInstance().isPaused());
	}

	private void clientTickPost(ClientTickEvent.Post evt) {
		mc.postTick(Minecraft.getInstance().isPaused());
	}

	private void openGui(ScreenEvent.Opening openGui) {
		if(openGui.getScreen() instanceof TitleScreen && EditorGui.doOpenEditor()) {
			openGui.setNewScreen(new GuiImpl(EditorGui::new, openGui.getScreen()));
		}
	}

	private void drawGuiPre(ScreenEvent.Render.Pre evt) {
		PlayerProfile.inGui = true;
	}

	private void drawGuiPost(ScreenEvent.Render.Post evt) {
		PlayerProfile.inGui = false;
	}

	/*private void registerShaders0(RegisterShadersEvent evt) {
		registerShaders((a, b, c) -> registerShader(evt, a, b, c));
	}

	private void registerShader(RegisterShadersEvent evt, String name, VertexFormat vertexFormat, Consumer<ShaderInstance> finish) {
		try {
			evt.registerShader(new ShaderInstance(evt.getResourceProvider(), ResourceLocation.tryBuild("cpm", name), vertexFormat), finish);
		} catch (IOException e) {
			Log.error("Failed to load cpm '" + name + "' shader", e);
		}
	}*/

	private void onLogout(ClientPlayerNetworkEvent.LoggingOut evt) {
		mc.onLogOut();
	}

	private void registerClientCommands(RegisterClientCommandsEvent event) {
		new Command(event.getDispatcher(), true);
	}

	private void registerReloadListeners(RegisterClientReloadListenersEvent event) {
		mc.setTags(new AllTagManagers(event::registerReloadListener, CPMTagLoader::new));
	}

	private void registerPip(RegisterPictureInPictureRendererEvent event) {
		GuiGraphicsExtractorEx.registerPictureInPictureRenderers(new RegistrationHandler() {

			@Override
			public <T extends PictureInPictureRenderState> void register(Class<T> stateClass,
					Supplier<PictureInPictureRenderer<T>> factory) {
				event.register(factory.get());
			}
		});
	}
}
