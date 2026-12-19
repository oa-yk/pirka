package jp.oarts.pirka.core.ctrl.proc.def;

import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * INPUT#Checkboxタグプロセッサー
 * 
 * @author ito
 * 
 */
public class InputCheckboxProcesser extends CtrlProcesser {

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
		return true;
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
		// throw new RuntimeException("このメソッドは使用できません setCheckedメソッドを使用してください");
		if (data == null || !(data instanceof Boolean)) {
			throw new RuntimeException("指定された値はセットできません boolean値又はBoolenオブジェクトをセットしてください");
		}
		fieldItem.setChecked((Boolean) data);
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
	public String makeStartTag(HtmlCtrlParts ctrl, String loopSuffix, String value, boolean checked, WindowBaseData windowBaseData, //
			ErrorMessageManagerIF errorMessageManager, ErrorMessageStocker errorMessageStocker, boolean errorFlag, Map<String, Object> workMap) {

		Map<String, String> optionMap = ctrl.getOptionMap();
		if (errorFlag) {
			optionMap = changeStyle(errorMessageManager.getNgStyle(), optionMap);
		}

		StringBuilder sb = new StringBuilder();

		sb.append('<');
		sb.append(ctrl.getTagName());
		sb.append(createOptionStringChecked(ctrl.getTypeOption(), ctrl.getBaseName() + loopSuffix, loopSuffix, "on", ctrl.isSuffix(), optionMap, checked));
		sb.append(">");
		sb.append("<input type=\"hidden\" name=\"$$" + ctrl.getBaseName() + loopSuffix + "\" value=\"exists\">");
		return sb.toString();
	}

	/**
	 * リクエスト（入力結果）をフィールドにセットする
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
	@Override
	public void setReq(Map<String, String[]> reqMap, String fieldName, FieldItem fieldItem, String[] values) {

		if (reqMap.containsKey("$$" + fieldName)) {
			if (values != null && values.length > 0 && values[0] != null) {
				fieldItem.setChecked(true);
				fieldItem.setValue(true);
			} else {
				fieldItem.setChecked(false);
				fieldItem.setValue(false);
			}
		}
	}

}
