package jp.oarts.pirka.core.ctrl.proc.def;

import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;
import jp.oarts.pirka.core.app.EntryPoint;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.kernel.PirkaThreadMap;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * FORMタグプロセッサー
 * 
 * @author ito
 * 
 */
public class FormProcesser extends CtrlProcesser {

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
		if (searchInputFileTag(list)) {
			ctrl.getOptionMap().put("method", "POST");
			ctrl.getOptionMap().put("enctype", "multipart/form-data");
		}
	}

	/**
	 * インプット・ファイルタグが存在するか検索する
	 * 
	 * @param list
	 *            HTMLパーツ
	 * @return true=存在する
	 */
	private boolean searchInputFileTag(List<HtmlParts> list) {
		if (list != null) {
			for (HtmlParts parts : list) {
				if (parts.getType() == HtmlPartsType.TAG) {
					if (parts.getTagName().equalsIgnoreCase("input")) {
						if (parts.getOption().containsKey("type")) {
							if ("file".equalsIgnoreCase(parts.getOption().get("type")))
								return true;
						}
					}
					if (parts.getChild() != null) {
						if (searchInputFileTag(parts.getChild())) {
							return true;
						}
					}
				}
			}
		}
		return false;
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

		StringBuilder sb = new StringBuilder();

		sb.append('<');
		sb.append(ctrl.getTagName());
		sb.append(createFormOptionString(ctrl.getName() + loopSuffix, loopSuffix, ctrl.getOptionMap(), ctrl.isSuffix()));
		sb.append(">");

		// ピリカマーク
		sb.append("<input type=\"hidden\" name=\"" + EntryPoint.REQ_PIRKA_MARK + "\" value=\"" + EntryPoint.REQ_FORM + "\">");
		// インスタンス番号
		sb.append("<input type=\"hidden\" name=\"" + EntryPoint.REQ_INSTANCE + "\" value=\"" + windowBaseData.getInstanceNo() + "\">");
		// シリアル番号
		sb.append("<input type=\"hidden\" name=\"" + EntryPoint.REQ_SERIALNO + "\" value=\"" + windowBaseData.getSerialNo() + "\">");
		// Aタグのサブミット名
		sb.append("<input type=\"hidden\" name=\"" + EntryPoint.REQ_A_SUBMIT + "\" value=\"\">");

		return sb.toString();
	}

	/**
	 * 属性マップを文字列に変換する
	 * 
	 * @param optionMap
	 *            属性マップ
	 * @return 変換された文字列
	 */
	protected String createFormOptionString(String name, String loopSuffix, Map<String, String> optionMap, boolean isSuffix) {
		StringBuilder sb = new StringBuilder();

		if (name != null && name.length() > 0) {
			sb.append(" name=\"");
			sb.append(name);
			sb.append("\"");
		}

		sb.append(" action=\"");
		String action = optionMap.get("action");
		if (action == null || action.length() <= 0) {
			sb.append(PirkaThreadMap.getEntryPointObjct().getUrlAlias());
		} else {
			sb.append(action);
		}
		sb.append("\"");

		for (String key : optionMap.keySet()) {
			if (!key.equalsIgnoreCase("name") && !key.equalsIgnoreCase("action")) {
				addOption(sb, optionMap, key, isSuffix, loopSuffix);
			}
		}

		return sb.toString();
	}
}
