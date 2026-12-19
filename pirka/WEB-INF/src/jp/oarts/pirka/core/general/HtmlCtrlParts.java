package jp.oarts.pirka.core.general;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

import jp.oarts.pirka.core.ajax.AjaxScript;
import jp.oarts.pirka.core.ctrl.SelectList;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.kernel.PirkaImage;
import jp.oarts.pirka.core.util.format.FieldFormat;

/**
 * フィールドごとのコントロラー情報
 * 
 * @author ito
 * 
 */
public class HtmlCtrlParts  implements Serializable{

	/** 名前 */
	private String name;

	/** ベース名 */
	private String baseName;

	/** サフィックス名 */
	private String suffixName;

	/** タグ名 */
	private String tagName;

	/** タイプ属性◎ */
	private String typeOption;

	/** 初期値◎ */
	private Object defaultValue;

	/** 属性マップ ここにはタイプ(type)と名称(name)は格納しない */
	private Map<String, String> optionMap;

	/** 終了タグが必要かフラグ */
	private boolean endTagFlag;

	/** 一覧リスト */
	private SelectList selectList;

	/**	Ajaxスクリプト	*/
	private	AjaxScript ajaxScript;

	/** フォーマット */
	private FieldFormat format;

	/** WEB Safe モードフラグ */
	private boolean webSafe;

	/** グループレベル */
	private int groupLevel;

	/** サフィックス付加フラグ */
	private boolean suffix;

	/** イメージオブジェクト */
	private PirkaImage image;

	/** 自動チェック */
	private boolean autoCheck;

	/** 正式名称 */
	private String officialFieldName;

	/** タグの有効無効フラグ false=タグが展開されない */
	private boolean tagEffective;

	/** コントローラープロセッサー */
	private CtrlProcesser ctrlProcesser;

	/** サブミット指定 */
	private boolean submitFlag;

	/** サブミット時のFORM名 */
	private String formName;

	/**
	 * コンストラクタ
	 */
	public HtmlCtrlParts(String tagName, Map<String, String> optionMap, boolean endTagFlag) {
		this();

		this.tagName = tagName;
		this.optionMap = new TreeMap<String, String>();
		for (String optionName : optionMap.keySet()) {

			if (optionName.equalsIgnoreCase("name")) {
				name = optionMap.get(optionName);
				officialFieldName = name;
			} else if (optionName.equalsIgnoreCase("type")) {
				typeOption = optionMap.get(optionName);
			} else if (optionName.equalsIgnoreCase("value")) {
				defaultValue = optionMap.get(optionName);
			} else {
				this.optionMap.put(optionName, optionMap.get(optionName));
			}
		}
		this.endTagFlag = endTagFlag;

		int index = name.indexOf('$');
		if (index > 0) {
			baseName = name.substring(0, index);
			suffixName = name.substring(index);
		} else {
			baseName = name;
			suffixName = "";
		}

	}

	/**
	 * コンストラクタ
	 */
	private HtmlCtrlParts() {
		this.name = "";
		this.baseName = "";
		this.suffixName = "";
		this.tagName = "";
		this.typeOption = "";
		this.optionMap = new TreeMap<String, String>();
		this.defaultValue = null;
		this.endTagFlag = false;
		this.selectList = null;
		this.format = null;
		this.webSafe = true;
		this.groupLevel = 0;
		this.suffix = true;
		this.image = null;
		this.autoCheck = true;
		this.officialFieldName = "";
		this.tagEffective = true;
		this.ctrlProcesser = null;
		// this.innerBlockEffective = true;
		
		this.ajaxScript=null;
	}

	/**
	 * 機能名を戻します。
	 * 
	 * @return 機能名
	 */
	public String getProcesserNmae() {
		if (typeOption == null || typeOption.length() <= 0) {
			return tagName;
		}
		return tagName + "#" + typeOption.toLowerCase();
	}

	/**
	 * クローン
	 * 
	 * @return このオブジェクトのクローンを返す
	 */
	public Object clone() {

		HtmlCtrlParts object = new HtmlCtrlParts();

		object.name = name;
		object.baseName = baseName;
		object.suffixName = suffixName;
		object.tagName = tagName;
		object.typeOption = typeOption;
		object.optionMap = new TreeMap<String, String>();
		object.optionMap.putAll(optionMap);
		object.defaultValue = defaultValue;
		object.endTagFlag = endTagFlag;
		if (selectList != null) {
			object.selectList = (SelectList) selectList.clone();
		} else {
			object.selectList = null;
		}
		object.format = format;
		object.webSafe = webSafe;
		object.groupLevel = groupLevel;
		object.suffix = suffix;
		object.image = image;
		object.autoCheck = autoCheck;
		object.officialFieldName = officialFieldName;
		object.tagEffective = tagEffective;
		object.ctrlProcesser = ctrlProcesser;

		return object;
	}

	/**
	 * @return autoCheck を戻します。
	 */
	public boolean isAutoCheck() {
		return autoCheck;
	}

	/**
	 * @param autoCheck
	 *            設定する autoCheck。
	 */
	public void setAutoCheck(boolean autoCheck) {
		this.autoCheck = autoCheck;
	}

	/**
	 * @return format を戻します。
	 */
	public FieldFormat getFormat() {
		return format;
	}

	/**
	 * @param format
	 *            設定する format。
	 */
	public void setFormat(FieldFormat format) {
		this.format = format;
	}

	/**
	 * @return groupLevel を戻します。
	 */
	public int getGroupLevel() {
		return groupLevel;
	}

	/**
	 * @param groupLevel
	 *            設定する groupLevel。
	 */
	public void setGroupLevel(int groupLevel) {
		this.groupLevel = groupLevel;
	}

	/**
	 * @return image を戻します。
	 */
	public PirkaImage getImage() {
		return image;
	}

	/**
	 * @param image
	 *            設定する image。
	 */
	public void setImage(PirkaImage image) {
		this.image = image;
	}

	/**
	 * @return officialFieldName を戻します。
	 */
	public String getOfficialFieldName() {
		return officialFieldName;
	}

	/**
	 * @param officialFieldName
	 *            設定する officialFieldName。
	 */
	public void setOfficialFieldName(String officialFieldName) {
		this.officialFieldName = officialFieldName;
	}

	/**
	 * @return optionMap を戻します。
	 */
	public Map<String, String> getOptionMap() {
		return optionMap;
	}

	/**
	 * @param optionMap
	 *            設定する optionMap。
	 */
	public void setOptionMap(Map<String, String> optionMap) {
		this.optionMap = optionMap;
	}

	/**
	 * @return selectList を戻します。
	 */
	public SelectList getSelectList() {
		return selectList;
	}

	/**
	 * @param selectList
	 *            設定する selectList。
	 */
	public void setSelectList(SelectList selectList) {
		this.selectList = selectList;
	}

	/**
	 * @return suffix を戻します。
	 */
	public boolean isSuffix() {
		return suffix;
	}

	/**
	 * @param suffix
	 *            設定する suffix。
	 */
	public void setSuffix(boolean suffix) {
		this.suffix = suffix;
	}

	/**
	 * @return webSafe を戻します。
	 */
	public boolean isWebSafe() {
		return webSafe;
	}

	/**
	 * @param webSafe
	 *            設定する webSafe。
	 */
	public void setWebSafe(boolean webSafe) {
		this.webSafe = webSafe;
	}

	/**
	 * @return name を戻します。
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return tagName を戻します。
	 */
	public String getTagName() {
		return tagName;
	}

	/**
	 * @return typeOption を戻します。
	 */
	public String getTypeOption() {
		return typeOption;
	}

	/**
	 * @return defaultValue を戻します。
	 */
	public Object getDefaultValue() {
		return defaultValue;
	}

	/**
	 * @param defaultValue
	 *            設定する defaultValue。
	 */
	public void setDefaultValue(Object defaultValue) {
		this.defaultValue = defaultValue;
	}

	// /**
	// * @return innerBlockEffective を戻します。
	// */
	// public boolean isInnerBlockEffective() {
	// return innerBlockEffective;
	// }
	//
	// /**
	// * @param innerBlockEffective
	// * 設定する innerBlockEffective。
	// */
	// public void setInnerBlockEffective(boolean innerBlockEffective) {
	// this.innerBlockEffective = innerBlockEffective;
	// }
	//
	/**
	 * @return tagEffective を戻します。
	 */
	public boolean isTagEffective() {
		return tagEffective;
	}

	/**
	 * @param tagEffective
	 *            設定する tagEffective。
	 */
	public void setTagEffective(boolean tagEffective) {
		this.tagEffective = tagEffective;
	}

	/**
	 * @return endTagFlag を戻します。
	 */
	public boolean isEndTagFlag() {
		return endTagFlag;
	}

	/**
	 * @return baseName を戻します。
	 */
	public String getBaseName() {
		return baseName;
	}

	/**
	 * @return ajaxScript を戻します。
	 */
	public AjaxScript getAjaxScript() {
		return ajaxScript;
	}

	/**
	 * @param ajaxScript 設定する ajaxScript。
	 */
	public void setAjaxScript(AjaxScript ajaxScript) {
		this.ajaxScript = ajaxScript;
	}

	/**
	 * @return suffixName を戻します。
	 */
	public String getSuffixName() {
		return suffixName;
	}

	/**
	 * @return ctrlProcesser を戻します。
	 */
	public CtrlProcesser getCtrlProcesser() {
		return ctrlProcesser;
	}

	/**
	 * @param ctrlProcesser
	 *            設定する ctrlProcesser。
	 */
	public void setCtrlProcesser(CtrlProcesser ctrlProcesser) {
		this.ctrlProcesser = ctrlProcesser;
	}

	/**
	 * @return formName を戻します。
	 */
	public String getFormName() {
		return formName;
	}

	/**
	 * @param formName 設定する formName。
	 */
	public void setFormName(String formName) {
		this.formName = formName;
	}

	/**
	 * @return submitFlag を戻します。
	 */
	public boolean isSubmitFlag() {
		return submitFlag;
	}

	/**
	 * @param submitFlag 設定する submitFlag。
	 */
	public void setSubmitFlag(boolean submitFlag) {
		this.submitFlag = submitFlag;
	}

}
