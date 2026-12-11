package com.tom.cpmcore;

import nilloader.api.ClassTransformer;

public class NilEntry implements Runnable {

	@Override
	public void run() {
		if (CPMLoadingPlugin.isLoaded)return;
		CPMTransformerService.LOG.info("CPM NilMod Starting");
		CPMLoadingPlugin.init();
		ClassTransformer.register(new ClassTransformer() {

			@Override
			public byte[] transform(String className, byte[] originalData) {
				if (className == null)return originalData;
				try {
					return CPMTransformerService.transform(className.replace('/', '.'), originalData);
				} catch (Throwable e) {
					CPMTransformerService.LOG.error("Transformer failed", e);
					return null;
				}
			}
		});
	}

}
