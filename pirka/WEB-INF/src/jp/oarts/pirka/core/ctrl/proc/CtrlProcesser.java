package jp.oarts.pirka.core.ctrl.proc;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * コントローラー処理抽象クラス
 * 
 * @author ito
 * 
 */
public abstract class CtrlProcesser implements Serializable {

	/**
	 * HTMLパーツリスト中の自タグ内の子パーツをこのタグが処理する時はtrueを返します。
	 * 
	 * @return true=子パーツをこのタグが処理
	 */
	public abstract boolean isUseChild();

	/**
	 * ループタグの時はtureを返します。
	 * 
	 * @return true=ループタグ
	 */
	public abstract boolean isLoop();

	/**
	 * スイッチタグの時はtureを返します。
	 * 
	 * @return true=スイッチタグ
	 */
	public abstract boolean isSwitch();

	/**
	 * ブラウザで入力を行なうタグのときはrtueを返します。
	 * 
	 * @return true=ブラウザで入力
	 */
	public abstract boolean isInputCtrl();

	/**
	 * ブラウザーからのアクションを処理するときはtureを返します。
	 * 
	 * @return true=アクションを処理する
	 */
	public abstract boolean isActionCtrl();

	/**
	 * グルーピングを行なうタグ（ラジオボタンなど）の各要素の時はtureを返します。
	 * 
	 * @return true=グルーピング要素
	 */
	public abstract boolean isGroupItem();

	/**
	 * チェックを行なうコントロールの時はtureを返します。
	 * 
	 * @return true=チェックを行なうコントロール
	 */
	public abstract boolean isCheckCtrl();

	/**
	 * フォーマットが可能なコントロールの時はtureを返します。
	 * 
	 * @return true=フォーマットが可能なコントロール
	 */
	public abstract boolean isFormatCtrl();

	/**
	 * データのセットを行ないます。
	 * 
	 * @param data
	 *            データ
	 * @param fieldItem
	 *            フィールドアイテム情報
	 */
	public abstract void setValue(Object data, FieldItem fieldItem);

	/**
	 * 初期値を解析します。
	 * 
	 * @param ctrl
	 *            コントロール
	 * @param list
	 *            このタグが内包するHTMLパーツのリスト
	 */
	public abstract void analyzeInitValue(HtmlCtrlParts ctrl, List<HtmlParts> list);

	/**
	 * タグを作成します。
	 * 
	 * @param ctrl
	 *            コントロールパーツ
	 * @param loopSuffix
	 *            ループサフィックス
	 * @param value
	 *            値
	 * @param checked
	 *            チェック値
	 * @param windowBaseData
	 *            共通データ
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @param errorFlag
	 *            エラーフラグ true=エラー
	 * @param workMap
	 *            作業用マップ
	 * 
	 * @return 作成されたタグ文字列
	 */
	public abstract String makeStartTag(HtmlCtrlParts ctrl, String loopSuffix, String value, boolean checked, WindowBaseData windowBaseData,//
			ErrorMessageManagerIF errorMessageManager, ErrorMessageStocker errorMessageStocker, boolean errorFlag, Map<String, Object> workMap);

	/**
	 * 終了タグを作成します。
	 * 
	 * @param ctrl
	 *            コントロール
	 * @return 作成されたタグ文字列
	 */
	public String makeEndTag(HtmlCtrlParts ctrl) {
		if (!ctrl.isTagEffective() || !ctrl.isEndTagFlag()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		sb.append("</");
		sb.append(ctrl.getTagName());
		// sb.append(createOptionString(null, null, null, null, parts.getEndTagOption()));
		sb.append('>');

		return sb.toString();
	}

	/**
	 * リクエスト（入力結果）をフィールドにセットします。
	 * 
	 * @param reqMap
	 *            リクエストマップ
	 * @param fieldName
	 *            サフィックス付きフィールド名
	 * @param fieldItem
	 *            フィールド
	 * @param values
	 *            値
	 */
	public void setReq(Map<String, String[]> reqMap, String fieldName, FieldItem fieldItem, String[] values) {
		if (values != null && values.length > 0) {
			fieldItem.setValue(values[0]);
		}
	}

	/**
	 * 属性マップを文字列に変換します。
	 * 
	 * @param type
	 *            タイプ
	 * @param name
	 *            タグ名
	 * @param loopSuffix
	 *            ループサフィックス
	 * @param value
	 *            値（value属性）
	 * @param isSuffix
	 *            サッフィックスフラグ
	 * @param optionMap
	 *            属性マップ
	 * @return 変換された文字列
	 */
	protected String createOptionString(String type, String name, String loopSuffix, String value, boolean isSuffix, Map<String, String> optionMap) {
		StringBuilder sb = new StringBuilder();

		if (type != null && type.length() > 0) {
			sb.append(" type=\"");
			sb.append(type);
			sb.append("\"");
		}

		if (name != null && name.length() > 0) {
			sb.append(" name=\"");
			sb.append(name);
			sb.append("\"");
		}

		if (value != null) {
			sb.append(" value=\"");
			sb.append(HtmlTools.webString(value));
			sb.append("\"");
		}

		for (String key : optionMap.keySet()) {
			if (!key.equalsIgnoreCase("type") && !key.equalsIgnoreCase("name") && !key.equalsIgnoreCase("value")) {
				addOption(sb, optionMap, key, isSuffix, loopSuffix);
			}
		}

		return sb.toString();
	}

	/**
	 * 属性マップを文字列に変換します。
	 * 
	 * @param type
	 *            タイプ
	 * @param name
	 *            タグ名
	 * @param loopSuffix
	 *            ループサフィックス
	 * @param value
	 *            値（value属性）
	 * @param isSuffix
	 *            サッフィックスフラグ
	 * @param optionMap
	 *            属性マップ
	 * @param checked
	 *            チェックフラグ
	 * @return 変換された文字列
	 */
	protected String createOptionStringChecked(String type, String name, String loopSuffix, String value, boolean isSuffix, Map<String, String> optionMap, boolean checked) {
		StringBuilder sb = new StringBuilder();

		if (type != null && type.length() > 0) {
			sb.append(" type=\"");
			sb.append(type);
			sb.append("\"");
		}

		if (name != null && name.length() > 0) {
			sb.append(" name=\"");
			sb.append(name);
			sb.append("\"");
		}

		if (value != null) {
			sb.append(" value=\"");
			sb.append(HtmlTools.webString(value));
			sb.append("\"");
		}

		if (checked) {
			sb.append(" checked");
		}

		for (String key : optionMap.keySet()) {
			if (!key.equalsIgnoreCase("type") && !key.equalsIgnoreCase("name") && !key.equalsIgnoreCase("value") && !key.equalsIgnoreCase("checked")) {
				addOption(sb, optionMap, key, isSuffix, loopSuffix);
			}
		}

		return sb.toString();
	}

	/**
	 * 指定されたStringBuilderに指定された属性名を追加します。
	 * 
	 * @param sb
	 *            StringBuilderオブジェクト
	 * @param optionMap
	 *            属性マップ
	 * @param optionName
	 *            属性名
	 * @param isSuffix
	 *            サッフィックスフラグ
	 * @param loopSuffix
	 *            ループサフィックス
	 */
	protected void addOption(StringBuilder sb, Map<String, String> optionMap, String optionName, boolean isSuffix, String loopSuffix) {
		if (optionMap.containsKey(optionName)) {
			sb.append(' ');
			sb.append(optionName);
			String value = optionMap.get(optionName);
			if (value != null) {
				sb.append('=');
				sb.append('\"');
				sb.append(value);
				if (("id".equalsIgnoreCase(optionName) || "for".equalsIgnoreCase(optionName)) && isSuffix) {
					sb.append(loopSuffix);
				}
				sb.append('\"');
			}
		}
	}

	/**
	 * オプションマップのstyle属性をNGスタイルに変更します。
	 * 
	 * @param ngStyle
	 *            NGスタイル（エラー時のスタイル）
	 * @param optinMap
	 *            オプションマップ
	 * @return styleが変更されたオプションマップ
	 */
	protected Map<String, String> changeStyle(String ngStyle, Map<String, String> optinMap) {
		Map<String, String> newOptionMap = new HashMap<String, String>();

		newOptionMap.putAll(optinMap);
		String style = newOptionMap.get("style");
		if (style == null) {
			style = "";
		}

		HashMap<String, String> styleKeyMap = analyzeAllStyle(ngStyle);
		style = removeStyleItem(style, styleKeyMap);
		style = addStyle(style, ngStyle);
		newOptionMap.put("style", style);

		return newOptionMap;
	}

	/**
	 * エラー時のスタイルを解析しキーを洗い出しハッシュマップに格納します。
	 * 
	 * @param ngStyle
	 *            エラー時のスタイル
	 * @return スタイルキーが格納されたハッシュマップ
	 */
	private HashMap<String, String> analyzeAllStyle(String ngStyle) {

		HashMap<String, String> map = new HashMap<String, String>();
		analyzeAllStyle(map, ngStyle);

		return map;
	}

	/**
	 * スタイルを解析しキーを洗い出しハッシュマップに格納します。
	 * 
	 * @param map
	 *            スタイルキーを格納されたハッシュマップ
	 * @param style
	 *            スタイル
	 * @return スタイルキーが格納されたハッシュマップ
	 */
	private void analyzeAllStyle(HashMap<String, String> map, String style) {
		if (style == null || style.length() <= 0) {
			return;
		}

		String[] styleItems = style.split(";");
		for (String styleItem : styleItems) {

			String[] items = styleItem.split(":");
			if (items != null && items.length > 0) {

				String styleKey = items[0].trim();
				if (styleKey.length() > 0) {
					map.put(styleKey.toLowerCase(), styleKey);
				}
			}
		}

	}

	/**
	 * スタイルにスタイルを追加します。
	 * 
	 * @param style
	 *            スタイル
	 * @param addStyle
	 *            追加するスタイル
	 * @return 追加されたスタイル
	 */
	public String addStyle(String style, String addStyle) {

		if (style == null) {
			style = addStyle;
		}

		StringBuffer sb = new StringBuffer();
		style = style.trim();
		if (style.trim().length() > 0) {
			sb.append(style);
			sb.append(';');
		}
		sb.append(addStyle);
		return sb.toString();
	}

	/**
	 * スタイル属性からパラメータで指定された項目を削除します。
	 * 
	 * @param style
	 *            スタイル属性
	 * @param removeStyleMap
	 *            削除するスタイルのマップ
	 * @return 削除されたスタイル属性
	 */
	private String removeStyleItem(String style, HashMap<String, String> removeStyleMap) {

		if (style == null || style.trim().length() <= 0) {
			return "";
		}

		String[] items = style.split(";");
		if (items == null || items.length <= 0) {
			return "";
		}

		ArrayList<String> list = new ArrayList<String>();
		for (String item : items) {
			boolean removeFlag = false;
			String[] wk = item.split(":");
			if (wk == null || wk.length <= 0) {
				removeFlag = true;
			} else {
				if (removeStyleMap.get(wk[0].trim().toLowerCase()) != null) {
					removeFlag = true;
				}
			}

			if (!removeFlag) {
				list.add(item);
			}
		}

		if (list.size() <= 0) {
			return "";
		}

		StringBuilder sb = new StringBuilder();
		for (String item : list) {
			if (sb.length() > 0) {
				sb.append(";");
			}
			sb.append(item);
		}
		list = null;
		return sb.toString();
	}

}
