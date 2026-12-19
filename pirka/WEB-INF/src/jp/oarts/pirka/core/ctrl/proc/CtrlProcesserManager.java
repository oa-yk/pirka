package jp.oarts.pirka.core.ctrl.proc;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import jp.oarts.pirka.core.ctrl.proc.def.AProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.ButtonSubmitProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.DivLoopProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.DivSwitchProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.FormProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.ImageProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.ImgProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputCheckboxProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputFileProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputHiddenProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputImageProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputPasswordProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputRadioProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputSubmitProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.InputTextProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.LabelProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.ScriptProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.SelectProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.SpanProcesser;
import jp.oarts.pirka.core.ctrl.proc.def.TextareaProcesser;

/**
 * コントローラー処理オブジェクトの管理クラス
 * 
 * @author ito
 * 
 */
public class CtrlProcesserManager  implements Serializable{

	/** デフォルトのコントローラー処理クラスマップ */
	private static Map<String, CtrlProcesser> defaultCtrlProcesserMap;

	/** 未知のプロセッサー */
	private static CtrlProcesser unknownProcesser;

	static {
		synchronized (CtrlProcesserManager.class) { // 用心のための同期化

			// デフォルトコントローラーのマップ作成
			defaultCtrlProcesserMap = new HashMap<String, CtrlProcesser>();

			defaultCtrlProcesserMap.put("a", new AProcesser());
			defaultCtrlProcesserMap.put("button#submit", new ButtonSubmitProcesser());
			defaultCtrlProcesserMap.put("div#loop", new DivLoopProcesser());
			defaultCtrlProcesserMap.put("div#switch", new DivSwitchProcesser());
			defaultCtrlProcesserMap.put("form", new FormProcesser());
			defaultCtrlProcesserMap.put("img", new ImgProcesser());
			defaultCtrlProcesserMap.put("image", new ImageProcesser());
			defaultCtrlProcesserMap.put("input#checkbox", new InputCheckboxProcesser());
			defaultCtrlProcesserMap.put("input#file", new InputFileProcesser());
			defaultCtrlProcesserMap.put("input#hidden", new InputHiddenProcesser());
			defaultCtrlProcesserMap.put("input#image", new InputImageProcesser());
			defaultCtrlProcesserMap.put("input#password", new InputPasswordProcesser());
			defaultCtrlProcesserMap.put("input#radio", new InputRadioProcesser());
			defaultCtrlProcesserMap.put("input#submit", new InputSubmitProcesser());
			defaultCtrlProcesserMap.put("input#text", new InputTextProcesser());
			defaultCtrlProcesserMap.put("label", new LabelProcesser());
			defaultCtrlProcesserMap.put("script", new ScriptProcesser());
			defaultCtrlProcesserMap.put("select", new SelectProcesser());
			defaultCtrlProcesserMap.put("span", new SpanProcesser());
			defaultCtrlProcesserMap.put("textarea", new TextareaProcesser());

			// 未知の（未定義時の）プロセッサー格納
			unknownProcesser = new UnknownProcesser();

		}
	}

	/**
	 * プロセッサー名称に対応するデフォルトのプロセッサーを取得する
	 * 
	 * @param name
	 *            プロセッサー名称
	 * @return デフォルトのプロセッサー もし、デフォルトプロセッサーに存在しないときはnullを返す
	 */
	public static CtrlProcesser getDefaultCtrlProcesser(String name) {
		return defaultCtrlProcesserMap.get(name);
	}

	/**
	 * 未知の（未定義時の）プロセッサーを取得する
	 * 
	 * @return 未知の（未定義時の）プロセッサー
	 */
	public static CtrlProcesser getUnknownProcesser() {
		return unknownProcesser;
	}

	/**
	 * プロセッサー名称に対応するプロセッサーを取得する<BR>
	 * 独自のプロセッサーマップ、デフォルトのプロセッサーマップの順に検索する<BR>
	 * どちらのマップにも見つけられなければ未知の（未定義時の）プロセッサーを戻す
	 * 
	 * @param processerName
	 *            プロセッサー名
	 * @param ctrlProcesserMap
	 *            独自のプロセッサーマップ
	 * @return プロセッサー
	 */
	public static CtrlProcesser getCtrlProseccer(String processerName, Map<String, CtrlProcesser> ctrlProcesserMap) {

		CtrlProcesser ctrlProcesser = null;
		String processerTagName = null;

		if (ctrlProcesserMap != null) {
			ctrlProcesser = ctrlProcesserMap.get(processerName);
			if (ctrlProcesser != null) {
				return ctrlProcesser;
			}

			processerTagName = getProcesserTagName(processerName);

			if (processerTagName != null && processerTagName.length() > 0) {
				ctrlProcesser = ctrlProcesserMap.get(processerTagName);
				if (ctrlProcesser != null) {
					return ctrlProcesser;
				}
			}
		}

		ctrlProcesser = CtrlProcesserManager.getDefaultCtrlProcesser(processerName);
		if (ctrlProcesser != null) {
			return ctrlProcesser;
		}

		if (processerTagName == null) {
			processerTagName = getProcesserTagName(processerName);
		}
		if (processerTagName != null && processerTagName.length() > 0) {
			ctrlProcesser = CtrlProcesserManager.getDefaultCtrlProcesser(processerTagName);
			if (ctrlProcesser != null) {
				return ctrlProcesser;
			}
		}

		return CtrlProcesserManager.getUnknownProcesser();
	}

	/**
	 * プロセッサー名からtypeを除いたタグ名を抽出する。<BR>
	 * ただし、type部が無い時(#が無い時)は空文字を返す。
	 * 
	 * @param processerName
	 *            プロセッサー名
	 * @return タグ名
	 */
	private static String getProcesserTagName(String processerName) {
		int index = processerName.indexOf('#');
		if (index <= 0) {
			return "";
		}
		return processerName.substring(0, index);
	}

}
