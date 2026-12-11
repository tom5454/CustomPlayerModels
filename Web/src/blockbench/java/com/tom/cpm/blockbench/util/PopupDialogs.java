package com.tom.cpm.blockbench.util;

import java.util.List;
import java.util.function.Function;

import com.tom.cpm.blockbench.convert.WarnEntry;
import com.tom.cpm.blockbench.convert.WarnEntry.WarnDataObject;
import com.tom.cpm.blockbench.proxy.Dialog;
import com.tom.cpm.blockbench.proxy.VueComponent;
import com.tom.cpm.web.client.WebMC;
import com.tom.cpm.web.client.util.Clipboard;
import com.tom.cpm.web.client.util.I18n;
import com.tom.ugwt.client.ExceptionUtil;

import elemental2.core.JsError;
import elemental2.dom.DomGlobal;
import elemental2.promise.Promise;
import elemental2.promise.Promise.PromiseExecutorCallbackFn.ResolveCallbackFn;
import jsinterop.annotations.JsFunction;
import jsinterop.base.Js;

public class PopupDialogs {

	public static void displayError(String msg, Object err) {
		if(err instanceof PopupDialogs.CancelException)return;
		if(err instanceof UserException) {
			UserException ex = (UserException) err;

			Dialog.DialogProperties dctr = new Dialog.DialogProperties();
			dctr.id = "cpm_error";
			dctr.title = I18n.get("bb-label.error.title");
			dctr.component = new VueComponent();
			dctr.component.template = "<p>" + msg + "<br>" + ex.getMessage() + "</p>";
			dctr.singleButton = true;
			Dialog errorDialog = new Dialog(dctr);
			errorDialog.show();
			return;
		}
		String errorMsg;
		if(err instanceof Throwable) {
			String st = ExceptionUtil.getStackTrace((Throwable) err);
			errorMsg = msg + "\n" + st;
			DomGlobal.console.error(st);
		} else if(err instanceof JsError) {
			String st = ExceptionUtil.getStackTrace((JsError) err);
			errorMsg = msg + "\n" + st;
			DomGlobal.console.error(st);
		} else {
			DomGlobal.console.log(err);
			errorMsg = msg + "\n" + err;
		}
		errorMsg += "\nPlatform: " + WebMC.platform;
		Dialog.DialogProperties dctr = new Dialog.DialogProperties();
		dctr.id = "cpm_error";
		dctr.title = I18n.get("bb-label.error.title");
		VueComponent cm = VueComponent.create("error_detailed");
		final String fErrorMsg = errorMsg;
		cm.setMethod("copyError", () -> {
			Clipboard.writeText(fErrorMsg);
		});
		cm.data.set("message", msg);
		cm.data.set("error", err.toString());
		dctr.component = cm;
		dctr.singleButton = true;
		Dialog errorDialog = new Dialog(dctr);
		errorDialog.show();
	}

	public static void displayMessage(String msg) {
		var dctr = new Dialog.DialogProperties();
		dctr.id = "cpm_info";
		dctr.title = I18n.get("label.cpm.info");
		dctr.component = new VueComponent();
		dctr.component.template = "<p>" + msg + "</p>";
		var infoDialog = new Dialog(dctr);
		infoDialog.show();
	}

	public static class CancelException extends Exception {
		private static final long serialVersionUID = 1794220451146046383L;
	}

	public static class UserException extends Exception {
		private static final long serialVersionUID = -2523123843887951175L;

		public UserException(String message) {
			super(message);
		}
	}

	@JsFunction
	public interface QuickFixCallback {
		void run(int id);
	}

	@JsFunction
	public interface CopyErrorCallback {
		void run(String b64);
	}

	public interface WarnCallback {
		Promise<Void> updateState(Function<List<WarnEntry>, Promise<Void>> openWarn);
	}

	private static class WarnDialogHandler {
		private WarnCallback cb;
		private List<WarnEntry> ent;
		private boolean quickFixed;
		private ResolveCallbackFn<Void> res;
		private Dialog dialog;

		public WarnDialogHandler(List<WarnEntry> ent, WarnCallback cb) {
			this.ent = ent;
			this.cb = cb;

			var dctr = new Dialog.DialogProperties();
			dctr.id = "cpm_warn";
			dctr.title = I18n.get("label.cpm.warning");
			dialog = new Dialog(dctr);
		}

		public Promise<Void> display() {
			return new Promise<>((res, rej) -> {
				this.res = res;
				dialog.onCancel = () -> {
					rej.onInvoke(new CancelException());
					return true;
				};
				dialog.onConfirm = dr -> {
					if(quickFixed) {
						res.onInvoke(cb.updateState(w -> Promise.resolve((Void) null)));
					} else {
						res.onInvoke((Void) null);
					}
					return true;
				};
				fillWarnDialog();
			});
		}

		private void applyQuickFix(int id) {
			ent.get(id).runQuickFix().then(f -> {
				if(f) {
					cb.updateState(w -> {
						this.ent = w;
						fillWarnDialog();
						return Promise.reject(null);
					}).then(__ -> {
						dialog.hide();
						res.onInvoke((Void) null);
						return null;
					}).catch_(e -> null);
				}
				return null;
			});
			quickFixed = true;
		}

		private void fillWarnDialog() {
			dialog.hide();
			dialog.object = null;
			var c = VueComponent.create("convert_warnings");
			var data = ent.stream().filter(w -> !w.isFixed()).sorted().map(WarnEntry::toDTO).toArray(WarnDataObject[]::new);
			c.methods.set("quickFix", warnObj -> {
				int ind = Js.asInt(warnObj);
				applyQuickFix(ind);
				return null;
			});
			c.data.set("warnings", data);
			dialog.component = c;
			dialog.show();
		}
	}

	public static Promise<Void> runTaskWithWarning(WarnCallback cb) {
		return cb.updateState(w -> displayWarning(cb, w));
	}

	public static Promise<Void> runTaskWithWarning(WarnCallback cb, Runnable onWarn) {
		return cb.updateState(w -> {
			onWarn.run();
			return displayWarning(cb, w);
		});
	}

	public static Promise<Void> displayWarning(WarnCallback cb, List<WarnEntry> ent) {
		return new WarnDialogHandler(ent, cb).display();
	}
}
