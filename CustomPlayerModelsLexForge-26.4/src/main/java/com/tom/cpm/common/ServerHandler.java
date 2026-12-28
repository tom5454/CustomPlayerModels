package com.tom.cpm.common;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import com.mojang.brigadier.CommandDispatcher;

import com.tom.cpm.shared.network.NetH;
import com.tom.cpm.shared.network.NetHandler;

public class ServerHandler extends ServerHandlerBase {
	public static NetHandler<CustomPacketPayload.Type<ByteArrayPayload>, ServerPlayer, ServerGamePacketListenerImpl> netHandler;

	static {
		netHandler = init();
		netHandler.setGetOnlinePlayers(() -> ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers());
		netHandler.setExecutor(ServerLifecycleHooks::getCurrentServer);
	}

	private void onPlayerJoin(PlayerLoggedInEvent evt) {
		netHandler.onJoin((ServerPlayer) evt.getEntity());
	}

	private void onTrackingStart(PlayerEvent.StartTracking evt) {
		ServerGamePacketListenerImpl handler = ((ServerPlayer)evt.getEntity()).connection;
		NetH h = (NetH) handler;
		if(h.cpm$hasMod()) {
			if(evt.getTarget() instanceof Player) {
				netHandler.sendPlayerData((ServerPlayer) evt.getTarget(), (ServerPlayer) evt.getEntity());
			}
		}
	}

	private void registerCommands(RegisterCommandsEvent evt) {
		CommandDispatcher<CommandSourceStack> d = evt.getDispatcher();
		new Command(d, false);
	}

	private void onRespawn(PlayerRespawnEvent evt) {
		if(!evt.isEndConquered()) {
			netHandler.onRespawn((ServerPlayer) evt.getEntity());
		}
	}

	private void onTick(ServerTickEvent.Post evt) {
		netHandler.tick();
	}

	private void onJump(LivingJumpEvent evt) {
		if(evt.getEntity() instanceof ServerPlayer) {
			netHandler.onJump((ServerPlayer) evt.getEntity());
		}
	}

	public void register() {
		PlayerLoggedInEvent.BUS.addListener(this::onPlayerJoin);
		PlayerEvent.StartTracking.BUS.addListener(this::onTrackingStart);
		RegisterCommandsEvent.BUS.addListener(this::registerCommands);
		PlayerRespawnEvent.BUS.addListener(this::onRespawn);
		ServerTickEvent.Post.BUS.addListener(this::onTick);
		LivingJumpEvent.BUS.addListener(this::onJump);
	}
}
