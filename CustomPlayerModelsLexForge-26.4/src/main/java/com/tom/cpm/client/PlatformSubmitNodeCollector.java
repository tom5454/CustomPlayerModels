package com.tom.cpm.client;

import net.minecraft.client.renderer.OrderedSubmitNodeCollector;

public abstract class PlatformSubmitNodeCollector implements OrderedSubmitNodeCollector {
	protected final OrderedSubmitNodeCollector collector;

	protected PlatformSubmitNodeCollector(OrderedSubmitNodeCollector collector) {
		this.collector = collector;
	}
}
