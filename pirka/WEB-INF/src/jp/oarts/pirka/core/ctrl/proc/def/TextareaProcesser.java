package jp.oarts.pirka.core.ctrl.proc.def;

import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * TEXTAREAタグプロセッサー
 * 
 * @author ito
 * 
 */
public class TextareaProcesser extends CtrlProcesser {

	/**
	 * HTMLパーツリスト中の自タグ内の子パーツをこのタグが処理する時はtrueを返す
	 * 
	 * @return true=子パーツをこのタグが処理
	 */
	@Override
	public boolean isUseChild() {
		return true;
	}

	/**
	 * ループタグの時はtureを返す
	 * 
	 * @return true=ループタグ
	 */
	@Override
	public boolean isLoop() {
		return false;
	}

	/**
	 * スイッチタグの時はtureを返す
	 * 
	 * @return true=スイッチタグ
	 */
	public boolean isSwitch() {
		return false;
	}

	/**
	 * ブラウザで入力を行なうタグのときはrtueを返す
	 * 
	 * @return true=ブラウザで入力
	 */
	@Override
	public boolean isInputCtrl() {
		return true;
	}

	/**
	 * ブラウザーからのアクションを処理するときはtureを返す
	 * 
	 * @return true=アクションを処理する
	 */
	@Override
	public boolean isActionCtrl() {
		return false;
	}

	/**
	 * グルーピングを行なうタグ（ラジオボタンなど）の各要素の時はtureを返す
	 * 
	 * @return true=グルーピング要素
	 */
	public boolean isGroupItem() {
		return false;
	}

	/**
	 * チェックを行なうコントロールの時はtureを返す
	 * 
	 * @return true=チェックを行なうコントロール
	 */
	public boolean isCheckCtrl() {
		return false;
	}

	/**
	 * フォーマットが可能なコントロールの時はtureを返す
	 * 
	 * @return true=フォーマットが可能なコントロール
	 */
	public boolean isFormatCtrl() {
		return true;
	}

	/**
	 * データのセットを行なう
	 * 
	 * @param data
	 */
	public void setValue(Object data, FieldItem fieldItem) {
		if (data == null || !(data instanceof String)) {
			throw new RuntimeException("指定された値はセットできません Stringオブジェクトをセットしてください");
		}

		fieldItem.setValue((String) data);
	}

	/**
	 * 初期値を解析する
	 * 
	 * @param ctrl
	 *            コントロール
	 * @param list
	 *            このタグが内包するHTMLパーツのリスト
	 */
	@Override
	public void analyzeInitValue(HtmlCtrlParts ctrl, List<HtmlParts> list) {
		// 初期値は空とする
		// ctrl.setDefaultValue(HtmlTools.toSimpleString(list)); // ☆☆特殊文字未対応

	}

	/**
	 * タグを作成する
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
	public String makeStartTag(HtmlCtrlParts ctrl, String loopSuffix, String value, boolean checked, WindowBaseData windowBaseData, //
			ErrorMessageManagerIF errorMessageManager, ErrorMessageStocker errorMessageStocker, boolean errorFlag, Map<String, Object> workMap) {

		Map<String, String> optionMap = ctrl.getOptionMap();
		if (errorFlag) {
			optionMap = changeStyle(errorMessageManager.getNgStyle(), optionMap);
		}
		StringBuilder sb = new StringBuilder();

		sb.append('<');
		sb.append(ctrl.getTagName());
		sb.append(createOptionString(ctrl.getTypeOption(), ctrl.getName() + loopSuffix, loopSuffix, value, ctrl.isSuffix(), optionMap));
		sb.append(">");
		sb.append(HtmlTools.webString(value));
		return sb.toString();
	}

	/**
	 * 属性マップを文字列に変換する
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

		for (String key : optionMap.keySet()) {
			if (!key.equalsIgnoreCase("type") && !key.equalsIgnoreCase("name") && !key.equalsIgnoreCase("value")) {
				addOption(sb, optionMap, key, isSuffix, loopSuffix);
			}
		}

		return sb.toString();
	}

}
