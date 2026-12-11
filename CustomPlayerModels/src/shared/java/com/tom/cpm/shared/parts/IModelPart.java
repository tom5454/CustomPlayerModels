package com.tom.cpm.shared.parts;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.io.IOHelper;
import com.tom.cpm.shared.io.IOHelper.ObjectBlock;

public interface IModelPart extends ObjectBlock<ModelPartType> {
	CompletableFuture<IResolvedModelPart> resolve();

	@Override
	void write(IOHelper dout) throws IOException;
	@Override
	ModelPartType getType();

	@FunctionalInterface
	public static interface Factory {
		IModelPart create(IOHelper in, ModelDefinition def) throws IOException;
	}

	public static interface Resolved extends IModelPart, IResolvedModelPart {

		@Override
		default CompletableFuture<IResolvedModelPart> resolve() {
			return CompletableFuture.completedFuture(this);
		}
	}
}
