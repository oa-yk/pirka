package jp.oarts.pirka.core.ctrl.proc.def;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.text.StringContent;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;
import jp.oarts.pirka.core.app.EntryPointIF;
import jp.oarts.pirka.core.ctrl.SelectList;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.kernel.PirkaThreadMap;
import jp.oarts.pirka.core.util.converter.StringConverter;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * SELECTタグプロセッサー
 * 
 * @author ito
 * 
 */
public class SelectProcesser extends CtrlProcesser {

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
		return false;
	}

	/**
	 * データのセットを行なう
	 * 
	 * @param data
	 */
	public void setValue(Object data, FieldItem fieldItem) {
		if (data == null || (!(data instanceof String[]) && !(data instanceof String))) {
			throw new RuntimeException("指定された値はセットできません Stringオブジェクト又はString[]オブジェクトをセットしてください");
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

		// List<String> selectedList=new ArrayList<String>();
		StringBuilder defaultValueSb = new StringBuilder();

		SelectList selectList = new SelectList();
		for (HtmlParts parts : list) {
			if (parts.getType() == HtmlPartsType.TAG) {
				if ("option".equalsIgnoreCase(parts.getTagName())) {
					String sendValue = parts.getOption().get("value");
					boolean selected = parts.getOption().containsKey("selected");
					String optionValue = "";
					if (parts.getChild() != null) {
						optionValue = HtmlTools.toSimpleString(parts.getChild()); // ☆☆特殊文字未対応
					}
					if (sendValue == null || sendValue.length() <= 0) {
						selectList.add(optionValue);
						if (selected) {
							if (defaultValueSb.length() > 0) {
								defaultValueSb.append('\t');
							}
							defaultValueSb.append(optionValue);
						}
					} else {
						selectList.add(optionValue, sendValue);
						if (selected) {
							if (defaultValueSb.length() > 0) {
								defaultValueSb.append('\t');
							}
							defaultValueSb.append(sendValue);
						}
					}
				}
			}
		}
		ctrl.setSelectList(selectList);
		ctrl.setDefaultValue(defaultValueSb.toString());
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
		Map<String, String> selectedMap = makeSelectedMap(value);
		StringBuilder sb = new StringBuilder();

		sb.append('<');
		sb.append(ctrl.getTagName());
		sb.append(createOptionString(ctrl.getTypeOption(), ctrl.getName() + loopSuffix, loopSuffix, value, ctrl.isSuffix(), optionMap));
		sb.append(">");

		StringConverter stringContent = PirkaThreadMap.getEntryPointObjct().getOutputStringConverter();
		SelectList selectList = ctrl.getSelectList();
		if (selectList != null) {
			for (int i = 0; i < selectList.size(); i++) {
				sb.append("<option value=\"");
				sb.append(stringContent.convert(selectList.getSendValue(i)));
				sb.append('\"');
				if (selectedMap.containsKey(stringContent.convert(selectList.getSendValue(i)))) {	
					sb.append(" selected");
				}
				sb.append('>');
				sb.append(HtmlTools.webString(stringContent.convert(selectList.getOptionValue(i))));
				sb.append("</option>");
				sb.append("\r\n");
			}

		}
		return sb.toString();
	}

	/**
	 * 選択マップを作成する
	 * 
	 * @param value
	 * @return 選択マップ
	 */
	private Map<String, String> makeSelectedMap(String value) {
		Map<String, String> rtnMap = new HashMap<String, String>();
		if (value != null) {
			String[] values = value.split("\\t");
			for (String selectValue : values) {
				rtnMap.put(selectValue, selectValue);
			}
		}
		return rtnMap;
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

		StringBuilder defaultValueSb = new StringBuilder();
		if (values != null) {
			for (String value : values) {
				if (defaultValueSb.length() > 0) {
					defaultValueSb.append('\t');
				}
				defaultValueSb.append(value);

			}
			fieldItem.setValue(defaultValueSb.toString());
		}
	}

}
