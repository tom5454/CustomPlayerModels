package com.tom.cpm.shared.editor.project;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public class ProjectReader implements IProject {
	private final ProjectFile project;
	private final Executor applyExec;
	private CompletableFuture<Void> future = CompletableFuture.completedFuture(null);

	public ProjectReader(ProjectFile project, Executor applyExec) {
		this.project = project;
		this.applyExec = applyExec;
	}

	@Override
	public byte[] getEntry(String path) {
		return project.getEntry(path);
	}

	@Override
	public List<String> listEntires(String path) {
		return project.listEntires(path);
	}

	@Override
	public <T> void future(CompletableFuture<T> cf, Consumer<T> apply) {
		CompletableFuture<Void> tf = cf.thenAcceptAsync(apply, applyExec);
		future = future.thenCompose(__ -> tf);
	}

	public CompletableFuture<Void> loadFuture() {
		return future;
	}
}
