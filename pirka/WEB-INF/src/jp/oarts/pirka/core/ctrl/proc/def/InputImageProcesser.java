package jp.oarts.pirka.core.ctrl.proc.def;

import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;
import jp.oarts.pirka.core.app.EntryPoint;
import jp.oarts.pirka.core.app.EntryPointIF;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.kernel.PirkaThreadMap;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * INPUT#IMAGEタグプロセッサー
 * 
 * @author ito
 * 
 */
public class InputImageProcesser extends CtrlProcesser {

	/**
	 * HTMLパーツリスト中の自タグ内の子パーツをこのタグが処理する時はtrueを返す
	 * 
	 * @return true=子パーツをこのタグが処理
	 */
	@Override
	public boolean isUseChild() {
		return false;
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
		return false;
	}

	/**
	 * ブラウザーからのアクションを処理するときはtureを返す
	 * 
	 * @return true=アクションを処理する
	 */
	@Override
	public boolean isActionCtrl() {
		return true;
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
		return false;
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
	public String makeStartTag(HtmlCtrlParts ctrl, String loopSuffix, String value, boolean checked, WindowBaseData windowBaseData,//
			ErrorMessageManagerIF errorMessageManager, ErrorMessageStocker errorMessageStocker, boolean errorFlag, Map<String, Object> workMap) {

		StringBuilder sb = new StringBuilder();

		if (ctrl.getImage() == null) {
			sb.append('<');
			sb.append(ctrl.getTagName());
			sb.append(createOptionString(ctrl.getTypeOption(), ctrl.getName() + loopSuffix, loopSuffix, ctrl.getOptionMap(), ctrl.isSuffix()));
			sb.append(">");
		} else {
			sb.append('<');
			sb.append(ctrl.getTagName());
			sb.append(createOptionString(ctrl.getTypeOption(), ctrl.getName() + loopSuffix, loopSuffix, ctrl.getOptionMap(), windowBaseData, ctrl.isSuffix()));
			sb.append(">");
		}

		return sb.toString();

	}

	/**
	 * 属性マップを文字列に変換する
	 * 
	 * @param optionMap
	 *            属性マップ
	 * @return 変換された文字列
	 */
	protected String createOptionString(String type, String name, String loopSuffix, Map<String, String> optionMap, boolean isSuffix) {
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
			if (!key.equalsIgnoreCase("type") && !key.equalsIgnoreCase("name")) {
				addOption(sb, optionMap, key, isSuffix, loopSuffix);
			}
		}

		return sb.toString();
	}

	/**
	 * 属性マップを文字列に変換する
	 * 
	 * @param optionMap
	 *            属性マップ
	 * @return 変換された文字列
	 */
	protected String createOptionString(String type, String name, String loopSuffix, Map<String, String> optionMap, WindowBaseData windowBaseData, boolean isSuffix) {
		EntryPointIF entryPoint = PirkaThreadMap.getEntryPointObjct();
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

		sb.append(" src=\"");
		sb.append(entryPoint.getUrlAlias());
		sb.append('?');
		sb.append(EntryPoint.REQ_IMAGE);
		sb.append('=');
		sb.append(name);
		sb.append('&');
		sb.append(EntryPoint.REQ_INSTANCE);
		sb.append('=');
		sb.append(windowBaseData.getInstanceNo());
		sb.append('&');
		sb.append(EntryPoint.REQ_SERIALNO);
		sb.append('=');
		sb.append(windowBaseData.getSerialNo());
		sb.append("\"");

		for (String key : optionMap.keySet()) {
			if (!key.equalsIgnoreCase("type") && !key.equalsIgnoreCase("name") && !key.equalsIgnoreCase("src")) {
				addOption(sb, optionMap, key, isSuffix, loopSuffix);
			}
		}

		return sb.toString();
	}

}
