package com.tom.cpm.shared.parts;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.io.IOHelper;

public class ModelPartEnd implements IModelPart {
	public static final ModelPartEnd END = new ModelPartEnd();

	public ModelPartEnd(IOHelper in, ModelDefinition def) throws IOException {}

	private ModelPartEnd() {}

	@Override
	public CompletableFuture<IResolvedModelPart> resolve() {
		return null;
	}

	@Override
	public void write(IOHelper dout) throws IOException {}

	@Override
	public ModelPartType getType() {
		return ModelPartType.END;
	}
}
