package com.tom.cpm.shared.parts;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.tom.cpm.shared.config.ConfigKeys;
import com.tom.cpm.shared.definition.ModelDefinition;
import com.tom.cpm.shared.definition.SafetyException.BlockReason;
import com.tom.cpm.shared.io.IOHelper;
import com.tom.cpm.shared.model.Cube;
import com.tom.cpm.shared.model.RenderedCube;

public class ModelPartCubes implements IModelPart, IResolvedModelPart {
	private List<Cube> cubes;
	private List<RenderedCube> rc;

	public ModelPartCubes(IOHelper is, ModelDefinition def) throws IOException {
		int count = is.readVarInt();
		def.check(ConfigKeys.MAX_CUBE_COUNT, count, BlockReason.TOO_MANY_CUBES);
		cubes = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			Cube c = Cube.loadDefinitionCubeV2(is);
			c.id = i+10;
			cubes.add(c);
		}
	}

	public ModelPartCubes(List<Cube> cubes) {
		this.cubes = cubes;
	}

	@Override
	public CompletableFuture<IResolvedModelPart> resolve() {
		rc = Cube.resolveCubesV2(cubes);
		return CompletableFuture.completedFuture(this);
	}

	@Override
	public void preApply(ModelDefinition def) {
		def.addCubes(rc);
	}

	@Override
	public void write(IOHelper dout) throws IOException {
		dout.writeVarInt(cubes.size());
		List<Cube> lst = new ArrayList<>(cubes);
		lst.sort((a, b) -> Integer.compare(a.id, b.id));
		for (Cube cube : lst) {
			Cube.saveDefinitionCubeV2(dout, cube);
		}
	}

	@Override
	public ModelPartType getType() {
		return ModelPartType.CUBES;
	}

}
