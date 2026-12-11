package com.tom.cpm.shared.parts;

import java.io.IOException;

import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.io.IOHelper;
import com.tom.cpm.shared.model.PlayerModelParts;
import com.tom.cpm.shared.model.RenderedCube;
import com.tom.cpm.shared.model.RootModelElement;
import com.tom.cpm.shared.model.RootModelType;

@Deprecated
public class ModelPartRoot implements IModelPart.Resolved {
	private int id;
	private RootModelType type;
	@Deprecated
	public ModelPartRoot(IOHelper din, ModelDefinition def) throws IOException {
		id = din.readVarInt();
		type = din.readEnum(RootModelType.VALUES);
	}

	@Deprecated
	public ModelPartRoot(int id, RootModelType type) {
		this.id = id;
		this.type = type;
	}

	@Deprecated
	@Override
	public void write(IOHelper dout) throws IOException {
		dout.writeVarInt(id);
		dout.writeEnum(type);
	}

	@Deprecated
	@Override
	public ModelPartType getType() {
		return ModelPartType.MODEL_ROOT;
	}

	@Deprecated
	@Override
	public void apply(ModelDefinition def) {
		RootModelElement elem = def.getModelElementFor(PlayerModelParts.CUSTOM_PART).get();
		for(RenderedCube rc : elem.children) {
			if(rc.getId() == id) {
				elem.children.remove(rc);
				RootModelElement e = def.addRoot(id, type);
				e.posN = rc.pos;
				e.rotN = rc.rotation;
				e.setHidden(rc.isHidden());
				if(rc.children != null) {
					e.children.addAll(rc.children);
					rc.children.forEach(p -> p.setParent(e));
				}
				break;
			}
		}
	}

	@Deprecated
	@Override
	public String toString() {
		return "Root: " + type + " " + id;
	}
}
