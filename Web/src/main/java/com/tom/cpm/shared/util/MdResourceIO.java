package com.tom.cpm.shared.util;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import com.tom.cpl.util.Image;
import com.tom.cpm.web.client.java.Java;
import com.tom.cpm.web.client.util.ImageIO;

import elemental2.dom.DomGlobal;
import elemental2.promise.Promise;

public class MdResourceIO {

	public static CompletableFuture<Image> loadImage0(String url, boolean offline) {
		return MdResourceLoader.fetch(url, offline, true).thenCompose(ImageIO::loadImage);
	}

	public static CompletableFuture<byte[]> fetch0(String url) {
		if(url.startsWith(MdResourceLoader.RAW_IMG_ROOT)) {
			String f = url.substring(MdResourceLoader.RAW_IMG_ROOT.length());
			return fetch("wiki/images/" + f);
		} else if(url.startsWith(MdResourceLoader.RAW_WIKI_ROOT)) {
			String f = url.substring(MdResourceLoader.RAW_WIKI_ROOT.length());
			return fetch("wiki/" + f);
		} else if(url.startsWith("changelog")) {
			return fetch("version-check-web.json");
		}
		CompletableFuture<byte[]> cf = new CompletableFuture<>();
		cf.completeExceptionally(new IOException("Web editor cannot load websites"));
		return cf;
	}

	private static CompletableFuture<byte[]> fetch(String path) {
		CompletableFuture<byte[]> cf = new CompletableFuture<>();
		Java.promiseToCf(DomGlobal.fetch("https://cpmweb.tom5454.com/" + path).then(b -> {
			if (b.status != 200)return Promise.reject(b.statusText);
			return b.blob();
		}).then(blob -> Java.blobToBytes(blob)), cf);
		return cf;
	}
}
