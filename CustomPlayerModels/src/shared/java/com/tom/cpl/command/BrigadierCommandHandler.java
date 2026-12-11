package com.tom.cpl.command;

import java.util.Collections;
import java.util.Locale;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

public abstract class BrigadierCommandHandler<S> extends BrigadierCommandHandlerBase<S> {
	private final CommandDispatcher<S> dispatcher;

	@Deprecated
	public BrigadierCommandHandler(CommandDispatcher<S> dispatcher, boolean client) {
		this(dispatcher);
		register(client);
	}

	public BrigadierCommandHandler(CommandDispatcher<S> dispatcher) {
		this.dispatcher = dispatcher;
	}

	public void register(boolean client) {
		if (client)registerClient();
		else registerCommon();
	}

	@Override
	public void register(LiteralCommandBuilder builder, boolean isOp) {
		LiteralArgumentBuilder<S> cmd = literal(builder.getName());
		applyPermissionChecks(builder, cmd, isOp);
		build(cmd, builder, Collections.emptyList(), cmd.getLiteral().toLowerCase(Locale.ROOT));
		dispatcher.register(cmd);
	}

	protected abstract boolean hasOPPermission(S source);

	protected void applyPermissionChecks(LiteralCommandBuilder builder, LiteralArgumentBuilder<S> cmd, boolean isOp) {
		if (isOp)cmd.requires(this::hasOPPermission);
	}
}
