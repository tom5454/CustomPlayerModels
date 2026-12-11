package com.tom.cpm.shared.parts;

import java.io.IOException;

import com.tom.cpm.shared.definition.Link;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.io.IOHelper;

@Deprecated
public class ModelPartSkinLink extends ModelPartLink {

	@Deprecated
	public ModelPartSkinLink(IOHelper in, ModelDefinition def) throws IOException {
		super(in, def);
	}

	@Deprecated
	public ModelPartSkinLink(Link link) {
		super(link);
	}

	@Deprecated
	@Override
	public ModelPartType getType() {
		return ModelPartType.SKIN_LINK;
	}

	@Deprecated
	@Override
	protected IModelPart load(IOHelper din, ModelDefinition def) throws IOException {
		return new ModelPartSkin(din, def);
	}

}
