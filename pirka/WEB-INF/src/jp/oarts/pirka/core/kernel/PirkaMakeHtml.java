package jp.oarts.pirka.core.kernel;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.app.DefaultStringConverter;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.util.converter.StringConverter;
import jp.oarts.pirka.core.util.field.FieldItem;
import jp.oarts.pirka.core.win.PirkaWindow;

/**
 * Pirkaカーネル
 * 
 * @author ito
 * 
 */
public class PirkaMakeHtml implements Serializable {

	/**
	 * ウインドウオブジェクトよりHTMLファイルイメージの文字列を作成する
	 * 
	 * @param window
	 *            ウインドウ
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @return HTMLファイルイメージの文字列
	 * @throws IOException
	 */
	public static String makeHtml(PirkaWindow window, ErrorMessageManagerIF errorMessageManager, ErrorMessageStocker errorMessageStocker) throws IOException {
		List<HtmlParts> list = PirkaInfoPool.getHtmlPartsList(window.getHtmlFileName());
		if (list == null) {
			throw new RuntimeException("エラー");
		}

		StringConverter stringConverter = PirkaThreadMap.getEntryPointObjct().getOutputStringConverter();
		StringBuilder sb = new StringBuilder();
		Map<String, Object> workMap = new HashMap<String, Object>();
		makeHtmlMain(sb, list, window.getFieldMap(), "", window.getWindowBaseData(), errorMessageManager, errorMessageStocker, workMap, stringConverter);

		return sb.toString();
	}

	/**
	 * HTMLファイルイメージ作成メイン処理
	 * 
	 * @param sb
	 *            出力するStringBuilderオブジェクト
	 * @param htmlPartsLis
	 *            HTMLパーツリスト
	 * @param map
	 *            現在のループ中のフィールドマップ
	 * @param suffix
	 *            サフィックス（ループ）
	 * @param windowBaseData
	 *            ウィンドウ基本データ
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @param workMap
	 *            作業用マップ
	 * @param stringConverter
	 *            文字列変換
	 * 
	 * @throws IOException
	 */
	private static void makeHtmlMain(StringBuilder sb, List<HtmlParts> htmlPartsLis, FieldMap map, //
			String suffix, WindowBaseData windowBaseData, ErrorMessageManagerIF errorMessageManager, //
			ErrorMessageStocker errorMessageStocker, Map<String, Object> workMap, StringConverter stringConverter) throws IOException {

		for (HtmlParts parts : htmlPartsLis) {

			if (parts.getType() != HtmlPartsType.TAG) {

				// タグ以外はそのまま出力
				sb.append(parts.getOrgString());

			} else {

				// タグ出力
				String name = parts.getName(); // 名前を取得する
				if (name == null || name.length() <= 0) {

					// 名前が無い時
					sb.append(parts.getOrgString());
					if (parts.getChild() != null) {
						// makeHtmlMain(sb, parts.getChild(), map, suffix, entryPoint, windowBaseData);
						makeHtmlMain(sb, parts.getChild(), map, suffix, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
						sb.append(parts.getEndTag());
					}

				} else {

					// 名前があるとき
					FieldItem fieldItem = map.getFieldItem(name);

					HtmlCtrlParts ctrl = fieldItem.getCtrl();
					// HtmlCtrlParts ctrl = getHtmlCtrlParts(map, name, suffix);
					if (ctrl == null) {
						throw new RuntimeException("HTMLとコントロールマップが一致しません　" + name);
					}

					// CtrlProcesser ctrlProcesser = CtrlProcesserManager.getCtrlProseccer(ctrl.getProcesserNmae(), entryPoint.getCtrlProcesserMap());
					if (ctrl.getCtrlProcesser().isLoop()) {
						// ループ
						makeHtmlLoop(sb, parts, fieldItem, map, suffix, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
					} else if (ctrl.getCtrlProcesser().isSwitch()) {
						// スイッチ
						makeHtmlSwitch(sb, parts, fieldItem, map, suffix, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
					} else {
						// 通常
						makeHtmlTag(sb, parts, fieldItem, map, suffix, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
					}
				}
			}
		}
	}

	/**
	 * 通常タグHTML出力処理
	 * 
	 * @param sb
	 *            出力するStringBuilderオブジェクト
	 * @param parts
	 *            HTMLパーツ
	 * @param ctrl
	 *            THMLコントロールパーツ
	 * @param ctrlProcesser
	 *            コントロールプロセッサ
	 * @param rootMap
	 *            ルートのフィールドマップ
	 * @param map
	 *            現在のループ中のフィールドマップ
	 * @param suffix
	 *            サフィックス（ループ）
	 * @param entryPoint
	 *            エントリーポイント
	 * @param windowBaseData
	 *            ウィンドウ基本データ
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @param workMap
	 *            作業用マップ
	 * @param stringConverter
	 *            文字列変換
	 * 
	 * @throws IOException
	 */
	private static void makeHtmlTag(StringBuilder sb, HtmlParts parts, FieldItem fieldItem, //
			FieldMap map, String suffix, WindowBaseData windowBaseData, ErrorMessageManagerIF errorMessageManager, //
			ErrorMessageStocker errorMessageStocker, Map<String, Object> workMap, StringConverter stringConverter) throws IOException {

		HtmlCtrlParts ctrl = fieldItem.getCtrl();
		String value = null;
		Object obj = getValue(map, ctrl.getName());
		if (obj != null) {
			value = obj.toString();
		}
		if (value != null) {
			value = stringConverter.convert(value);
		}

		// format
		if (ctrl.getCtrlProcesser().isFormatCtrl() && ctrl.getFormat() != null) {
			String formatedValue = ctrl.getFormat().format(value);
			if (formatedValue != null) {
				sb.append(ctrl.getCtrlProcesser().makeStartTag(ctrl, suffix, formatedValue, fieldItem.isChecked(), windowBaseData, errorMessageManager, errorMessageStocker, fieldItem.isErrorFlag(),
						workMap));
			} else {
				sb.append(ctrl.getCtrlProcesser().makeStartTag(ctrl, suffix, value, fieldItem.isChecked(), windowBaseData, errorMessageManager, errorMessageStocker, fieldItem.isErrorFlag(), workMap));
			}
		} else {
			sb.append(ctrl.getCtrlProcesser().makeStartTag(ctrl, suffix, value, fieldItem.isChecked(), windowBaseData, errorMessageManager, errorMessageStocker, fieldItem.isErrorFlag(), workMap));
		}

		if (!ctrl.getCtrlProcesser().isUseChild() && parts.getChild() != null) {
			makeHtmlMain(sb, parts.getChild(), map, suffix, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
		}

		if (parts.getChild() != null) {
			sb.append(ctrl.getCtrlProcesser().makeEndTag(ctrl));
		}
	}

	/**
	 * ループタグHTML出力処理
	 * 
	 * @param sb
	 *            出力するStringBuilderオブジェクト
	 * @param parts
	 *            HTMLパーツ
	 * @param ctrl
	 *            THMLコントロールパーツ
	 * @param ctrlProcesser
	 *            コントロールプロセッサ
	 * @param rootMap
	 *            ルートのフィールドマップ
	 * @param map
	 *            現在のループ中のフィールドマップ
	 * @param suffix
	 *            サフィックス（ループ）
	 * @param entryPoint
	 *            エントリーポイント
	 * @param windowBaseData
	 *            ウィンドウ基本データ
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @param workMap
	 *            作業用マップ
	 * @param stringConverter
	 *            文字列変換
	 * 
	 * @throws IOException
	 */
	private static void makeHtmlLoop(StringBuilder sb, HtmlParts parts, FieldItem fieldItem, //
			FieldMap map, String suffix, WindowBaseData windowBaseData, ErrorMessageManagerIF errorMessageManager, //
			ErrorMessageStocker errorMessageStocker, Map<String, Object> workMap, StringConverter stringConverter) throws IOException {

		HtmlCtrlParts ctrl = fieldItem.getCtrl();
		sb.append(ctrl.getCtrlProcesser().makeStartTag(ctrl, suffix, "", false, windowBaseData, errorMessageManager, errorMessageStocker, fieldItem.isErrorFlag(), workMap));

		if (!ctrl.getCtrlProcesser().isUseChild() && parts.getChild() != null) {
			Object loopObject = getValue(map, ctrl.getName());

			if (loopObject != null) {
				if (loopObject instanceof List) {
					List<FieldMap> valueList = (List<FieldMap>) loopObject;
					for (int i = 0; i < valueList.size(); i++) {
						makeHtmlMain(sb, parts.getChild(), valueList.get(i), suffix + '$' + i, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
					}
				} else if (loopObject instanceof Integer) {
					int loopCount = (Integer) loopObject;
					for (int i = 0; i < loopCount; i++) {
						makeHtmlMain(sb, parts.getChild(), map, suffix + '$' + i, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
					}
				}
			}
		}
		if (parts.getChild() != null) {
			sb.append(ctrl.getCtrlProcesser().makeEndTag(ctrl));
		}

	}

	/**
	 * スイッチタグHTML出力処理
	 * 
	 * @param sb
	 *            出力するStringBuilderオブジェクト
	 * @param parts
	 *            HTMLパーツ
	 * @param ctrl
	 *            THMLコントロールパーツ
	 * @param ctrlProcesser
	 *            コントロールプロセッサ
	 * @param rootMap
	 *            ルートのフィールドマップ
	 * @param map
	 *            現在のループ中のフィールドマップ
	 * @param suffix
	 *            サフィックス（ループ）
	 * @param entryPoint
	 *            エントリーポイント
	 * @param windowBaseData
	 *            ウィンドウ基本データ
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @param workMap
	 *            作業用マップ
	 * @param stringConverter
	 *            文字列変換
	 * 
	 * @throws IOException
	 */
	private static void makeHtmlSwitch(StringBuilder sb, HtmlParts parts, FieldItem fieldItem, //
			FieldMap map, String suffix, WindowBaseData windowBaseData, ErrorMessageManagerIF errorMessageManager, //
			ErrorMessageStocker errorMessageStocker, Map<String, Object> workMap, StringConverter stringConverter) throws IOException {

		HtmlCtrlParts ctrl = fieldItem.getCtrl();
		sb.append(ctrl.getCtrlProcesser().makeStartTag(ctrl, suffix, "", false, windowBaseData, errorMessageManager, errorMessageStocker, fieldItem.isErrorFlag(), workMap));

		if (!ctrl.getCtrlProcesser().isUseChild() && parts.getChild() != null) {

			boolean switchFlag = false;
			Object object = getValue(map, ctrl.getName());
			if (object instanceof Boolean) {
				switchFlag = ((Boolean) object).booleanValue();
			}
			if (switchFlag) {
				makeHtmlMain(sb, parts.getChild(), map, suffix, windowBaseData, errorMessageManager, errorMessageStocker, workMap, stringConverter);
			}

		}
		if (parts.getChild() != null) {
			sb.append(ctrl.getCtrlProcesser().makeEndTag(ctrl));
		}
	}

	/**
	 * コントロールパーツを取得する
	 * 
	 * @param map
	 * @param name
	 * @return
	 */
	private static Object getValue(FieldMap map, String name) {

		FieldItem fieldItem = null;

		fieldItem = map.getFieldItem(name);
		if (fieldItem == null) {
			return null;
		}
		return fieldItem.getValue();

	}

	// /**
	// * コントロールパーツを取得する
	// *
	// * @param map
	// * @param name
	// * @param suffix
	// * @return
	// */
	// private static FieldItem getHtmlCtrlParts(FieldMap map, String name, String loopSuffix) {
	//
	// FieldItem fieldItem = null;
	//
	// fieldItem = map.getFieldItem(name + suffix);
	// if (fieldItem != null && fieldItem.getCtrl() != null) {
	// return fieldItem.getCtrl();
	// }
	//
	// fieldItem = map.getFieldItem(name);
	// if (fieldItem == null) {
	// return null;
	// }
	// return fieldItem.getCtrl();
	//
	// }

}
