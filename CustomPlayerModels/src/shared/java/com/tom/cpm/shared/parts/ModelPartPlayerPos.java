package com.tom.cpm.shared.parts;

import java.io.IOException;

import com.tom.cpl.math.Rotation;
import com.tom.cpl.math.Vec3f;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.io.IOHelper;
import com.tom.cpm.shared.model.RenderedCube;
import com.tom.cpm.shared.model.RootModelElement;

@Deprecated
public class ModelPartPlayerPos implements IModelPart.Resolved {
	@Deprecated
	public int id;
	@Deprecated
	public Vec3f pos, rot;

	@Deprecated
	public ModelPartPlayerPos(IOHelper in, ModelDefinition def) throws IOException {
		id = in.readVarInt();
		pos = in.readVec6b();
		rot = in.readAngle();
	}

	@Deprecated
	public ModelPartPlayerPos(int id, Vec3f pos, Vec3f rot) {
		this.id = id;
		this.pos = pos;
		this.rot = rot;
	}

	@Deprecated
	@Override
	public void write(IOHelper dout) throws IOException {
		dout.writeVarInt(id);
		dout.writeVec6b(pos);
		dout.writeAngle(rot);
	}

	@Deprecated
	@Override
	public void apply(ModelDefinition def) {
		RenderedCube e = def.getElementById(id);
		if(e instanceof RootModelElement) {
			RootModelElement elem = (RootModelElement) e;
			elem.posN = pos;
			elem.rotN = new Rotation(rot, false);
		}
	}

	@Deprecated
	@Override
	public ModelPartType getType() {
		return ModelPartType.PLAYER_PARTPOS;
	}

	@Deprecated
	@Override
	public String toString() {
		return "Root Pos: " + id;
	}
}
