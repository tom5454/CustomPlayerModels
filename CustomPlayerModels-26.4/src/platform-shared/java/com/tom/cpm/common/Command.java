package com.tom.cpm.common;

import java.util.List;
import java.util.function.Function;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import com.tom.cpl.command.ArgType;
import com.tom.cpl.command.BrigadierCommandHandler;
import com.tom.cpl.command.CommandCtx;
import com.tom.cpl.command.LiteralCommandBuilder;
import com.tom.cpl.command.RequiredCommandBuilder;
import com.tom.cpl.text.IText;
import com.tom.cpl.util.Pair;

public class Command extends BrigadierCommandHandler<CommandSourceStack> {

	public Command(CommandDispatcher<CommandSourceStack> dispatcher, boolean client) {
		super(dispatcher, client);
	}

	@Override
	public String toStringPlayer(Object pl) {
		return ((Player)pl).getScoreboardName();
	}

	@Override
	protected boolean hasOPPermission(CommandSourceStack source) {
		return false;
	}

	@Override
	protected ArgumentType<?> player() {
		return EntityArgument.player();
	}

	@Override
	protected Object getPlayer(CommandContext<CommandSourceStack> ctx, String id) throws CommandSyntaxException {
		Object src = ctx.getSource();
		if (src instanceof CommandSourceStack) {
			return EntityArgument.getPlayer(ctx, id);
		} else if (src instanceof SuggestionContext sc && sc.entity() instanceof ServerPlayer sp) {
			return EntityArgument.getPlayer(ctx.copyFor(sp.createCommandSourceStack()), id);
		} else if (src instanceof SuggestionContext sc && sc.entity() == null) {
			return EntityArgument.getPlayer(ctx.copyFor(sc.server().createCommandSourceStack()), id);
		}
		return null;
	}

	@Override
	public void sendSuccess(CommandSourceStack sender, IText text) {
		sender.sendSuccess(() -> text.remap(), true);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T> ArgumentType<T> getType(ArgType type, Object settings) {
		switch (type) {
		case BOOLEAN:
			return (ArgumentType<T>) BooleanArgument.bool();
		case PLAYER:
			return (ArgumentType<T>) player();
		case INT:
			if(settings != null) {
				Pair<Integer, Integer> p = (Pair<Integer, Integer>) settings;
				return (ArgumentType<T>) IntegerArgument.integer(p.getKey(), p.getValue());
			}
			else return (ArgumentType<T>) IntegerArgument.integer();
		case STRING:
			if(settings == null || !((Boolean)settings))return (ArgumentType<T>) StringArgument.string();
			else return (ArgumentType<T>) StringArgument.greedyString();
		case FLOAT:
			if(settings != null) {
				Pair<Float, Float> p = (Pair<Float, Float>) settings;
				return (ArgumentType<T>) FloatArgument.floatArg(p.getKey(), p.getValue());
			}
			else return (ArgumentType<T>) FloatArgument.floatArg();
		default:
			return (ArgumentType<T>) StringArgument.word();
		}
	}

	@Override
	protected void applySuggestions(RequiredArgumentBuilder<CommandSourceStack, ?> n,
			Function<CommandCtx<?>, List<String>> s, List<RequiredCommandBuilder> args) {
		ServerOnlyCustomSuggestion sg = (_, ctx, builder) -> {
			return suggestMatching(s.apply(new WrappedCtx((CommandContext) ctx, args)), builder);
		};
		n.suggests(sg.toBrigadier());
	}

	@Override
	protected void applyPermissionChecks(LiteralCommandBuilder builder, LiteralArgumentBuilder<CommandSourceStack> cmd,
			boolean isOp) {
		if (isOp)
			cmd.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
	}
}
