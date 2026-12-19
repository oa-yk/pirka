package jp.oarts.pirka.core.ctrl.proc.def;

import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.ajax.AjaxScript;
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
 * SCRIPTタグプロセッサー
 * 
 * @author ito
 * 
 */
public class ScriptProcesser extends CtrlProcesser {

	private static final String COMMON_AJAX_SCRIPT_KEY = "COMMON_AJAX_SCRIPT_KEY";

	private String commonAjaxScript //
	= "\tfunction createHttpRequest(){\n" //
			+ "\t\tif(window.ActiveXObject){\n" //
			+ "\t\t\ttry{\n" //
			+ "\t\t\t\treturn new ActiveXObject(\"Msxml2.XNLHTTP\")\n"//
			+ "\t\t\t}catch(e){\n" //
			+ "\t\t\t\ttry{\n" //
			+ "\t\t\t\t\treturn new ActiveXObject(\"Microsoft.XMLHTTP\")\n"//
			+ "\t\t\t\t}catch(e2){\n" //
			+ "\t\t\t\t\treturn null\n" //
			+ "\t\t\t\t}\n" //
			+ "\t\t\t}\n" //
			+ "\t\t}else if(window.XMLHttpRequest){\n" //
			+ "\t\t\treturn new XMLHttpRequest()\n" //
			+ "\t\t}else{\n" //
			+ "\t\t\treturn null;\n" //
			+ "\t\t}\n" //	
			+ "\t}\n" //
			+ "\n" //
			+ "\tfunction escapeUnicode(str) {\n" //
			+ "\t\treturn str.replace(/[^ -~]|[\\s@?/&%+\\\\]/g, function(m) {\n" //
			+ "\t\t\tvar cd = m.charCodeAt(0);\n" //
			+ "\t\t\t\treturn '\\\\u' + ((cd < 0x10)? '000' :\n" // 
			+ "\t\t\t\t\t\t\t\t(cd < 0x100)? '00' :\n" //
			+ "\t\t\t\t\t\t\t\t(cd < 0x1000)? '0' : '') + cd.toString(16);\n" //
			+ "\t\t});\n" //
			+ "\t}\n\n";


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
		ctrl.setDefaultValue(HtmlTools.toSimpleString(list));
		ctrl.setWebSafe(false);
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

		EntryPointIF entryPoint = PirkaThreadMap.getEntryPointObjct();
		StringBuilder sb = new StringBuilder();

		sb.append('<');
		sb.append(ctrl.getTagName());
		sb.append(createOptionString(ctrl.getTypeOption(), ctrl.getName() + loopSuffix, loopSuffix, null, ctrl.isSuffix(), ctrl.getOptionMap()));
		sb.append(">");

		if (ctrl.getAjaxScript() == null) {
			sb.append(value);
		} else {
			AjaxScript ajaxScript = ctrl.getAjaxScript();
			sb.append("\n\t<!--\n");
			if (!workMap.containsKey(COMMON_AJAX_SCRIPT_KEY)) {
				workMap.put(COMMON_AJAX_SCRIPT_KEY, COMMON_AJAX_SCRIPT_KEY);
				sb.append(commonAjaxScript);
			}
			sb.append("\tfunction ");
			sb.append(ctrl.getName());
			sb.append("(asyncFlag, data){\n");

			sb.append(ajaxScript.getPreScript());

			sb.append("\t\tvar sendData=\"");
			sb.append(EntryPoint.REQ_PIRKA_MARK);
			sb.append('=');
			sb.append(EntryPoint.REQ_AJAX);
			sb.append('&');
			sb.append(EntryPoint.REQ_AJAX);
			sb.append('=');
			sb.append(ctrl.getName());
			sb.append('&');
			sb.append(EntryPoint.REQ_INSTANCE);
			sb.append('=');
			sb.append(windowBaseData.getInstanceNo());
			sb.append('&');
			sb.append(EntryPoint.REQ_SERIALNO);
			sb.append('=');
			sb.append("\"+");
			
			sb.append("escapeUnicode(\"");
			sb.append(windowBaseData.getSerialNo());
			sb.append("\");\n");

			sb.append("\t\tfor(var key in data){\n");
			sb.append("\t\t\tsendData = sendData + \"&\" + escapeUnicode(key) + \"=\" + escapeUnicode(data[key]);\n");
			sb.append("\t\t}\n");

			sb.append("\t\tvar httpobj= createHttpRequest();\n");

			

			sb.append("\t\thttpobj.open(\"POST\", \"");
			sb.append(entryPoint.getUrlAlias());
			sb.append("\", ");
			//sb.append(ajaxScript.isAsync());
			sb.append("asyncFlag");
			sb.append(");\n");
			sb.append("\t\thttpobj.setRequestHeader(\"Content-Type\" , \"application/x-www-form-urlencoded\");\n");
			sb.append("\t\thttpobj.onreadystatechange=function(){\n");

			//sb.append("alert('res='+httpobj.responseText);\n");			
			
			sb.append("\t\t\tif(httpobj.readyState==4){\n");
			sb.append("\t\t\t\tif(httpobj.status == 200 && httpobj.responseText!=''){\n");
			sb.append("\t\t\tvar response = eval('(' + httpobj.responseText + ')');\n");
			sb.append(ajaxScript.getResScript());
			sb.append("\t\t\t\t}else{\n");
			sb.append(ajaxScript.getErrScript());
			sb.append("\t\t\t}\n");
			sb.append("\t\t\t}\n");
			sb.append("\t\t};\n");

			sb.append("\t\thttpobj.send(sendData);\n");
			sb.append("\t}\n");

			sb.append("\t// -->\n");
		}
		return sb.toString();
	}

}
