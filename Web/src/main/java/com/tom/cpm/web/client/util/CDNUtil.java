package com.tom.cpm.web.client.util;

import com.tom.cpm.web.client.java.Java;

import elemental2.dom.DomGlobal;
import elemental2.promise.Promise;

public class CDNUtil {

	public static Promise<String> fetchFromCDN(String id) {
		if (id.length() != 32) {
			int i = id.lastIndexOf('/');
			int j = id.lastIndexOf('.');
			id = id.substring(i + 1, j);
		}
		if (id.length() != 32 && id.matches("[a-fA-F0-9]*"))return Promise.reject("Invalid cdn file id");
		return DomGlobal.fetch(System.getProperty("cpm.cdnEndpoint") + "/" + id).
				then(r -> r.blob()).then(b -> Java.blobToBase64(b));
	}
}
