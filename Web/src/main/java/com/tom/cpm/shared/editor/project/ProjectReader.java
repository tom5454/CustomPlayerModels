package com.tom.cpm.shared.editor.project;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import elemental2.promise.Promise;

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

	public Promise<Void> loadPromise() {
		return new Promise<>((res, rej) -> {
			future.handle((r, x) -> {
				if (x != null)rej.onInvoke(x);
				else res.onInvoke(r);
				return null;
			});
		});
	}

	@Override
	public InputStream getAsStream(String path) throws IOException {
		byte[] dt = getEntry(path);
		if(dt == null)throw new FileNotFoundException();
		return new BAIS(dt);
	}

	public static class BAIS extends ByteArrayInputStream {

		public BAIS(byte[] buf) {
			super(buf);
		}

		public byte[] getBuf() {
			return buf;
		}
	}
}
