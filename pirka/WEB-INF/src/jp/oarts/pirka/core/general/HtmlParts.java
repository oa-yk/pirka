package jp.oarts.pirka.core.general;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;


/**
 * HTMLパーツ
 * 
 * @author ito
 * 
 */
public class HtmlParts  implements Serializable{

	/** HTMLパーツの種類 */
	private HtmlPartsType type;

	/** タグ階層の深さ root=0 */
	private int deep;

	/** HTMLファイル内でのオリジナルの文字列 */
	private String orgString;

	/** タグ名 */
	private String tagName;

	/** 名前 */
	private String name;

	/** 終了タグのオリジナル文字列 */
	private String endTagOrgString;

	/** 属性マップ */
	private TreeMap<String, String> option;

//	/** 終了タグの属性マップ */
//	private TreeMap<String, String> endTagOption;

	/** タグ内の（開始タグから終了タグに挟まれた）HTML部品 */
	private List<HtmlParts> child;

	/*
	 * (非 Javadoc)
	 * 
	 * @see java.lang.Object#clone()
	 */
	@Override
	public Object clone() {
		HtmlParts cloneObject = new HtmlParts();
		cloneObject.type = type;
		cloneObject.deep = deep;
		cloneObject.orgString = orgString;
		cloneObject.tagName = tagName;
		cloneObject.name = name;
		cloneObject.endTagOrgString = endTagOrgString;

		if (option != null) {
			cloneObject.option = new TreeMap<String, String>();
			cloneObject.option.putAll(option);
		} else {
			cloneObject.option = null;

		}

//		if (endTagOption != null) {
//			cloneObject.endTagOption = new TreeMap<String, String>();
//			cloneObject.endTagOption.putAll(endTagOption);
//		} else {
//			cloneObject.endTagOption = null;
//		}

		if (child == null) {
			cloneObject.child = null;
		} else {
			cloneObject.child = new ArrayList<HtmlParts>();
			for (HtmlParts parts : child) {
				cloneObject.child.add((HtmlParts) parts.clone());
			}
		}

		return cloneObject;
	}

	/**
	 * @return deep を戻します。
	 */
	public int getDeep() {
		return deep;
	}

	/**
	 * @param deep
	 *            設定する deep。
	 */
	public void setDeep(int deep) {
		this.deep = deep;
	}

	/**
	 * @return endTag を戻します。
	 */
	public String getEndTag() {
		return endTagOrgString;
	}

	/**
	 * @param endTag
	 *            設定する endTag。
	 */
	public void setEndTag(String endTag) {
		this.endTagOrgString = endTag;
	}

	/**
	 * @return name を戻します。
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param name
	 *            設定する name。
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return option を戻します。
	 */
	public TreeMap<String, String> getOption() {
		return option;
	}

	/**
	 * @param option
	 *            設定する option。
	 */
	public void setOption(TreeMap<String, String> option) {
		this.option = option;
	}

	/**
	 * @return orgString を戻します。
	 */
	public String getOrgString() {
		return orgString;
	}

	/**
	 * @param orgString
	 *            設定する orgString。
	 */
	public void setOrgString(String orgString) {
		this.orgString = orgString;
	}

	/**
	 * @return tagName を戻します。
	 */
	public String getTagName() {
		return tagName;
	}

	/**
	 * @param tagName
	 *            設定する tagName。
	 */
	public void setTagName(String tagName) {
		this.tagName = tagName;
	}

	/**
	 * @return type を戻します。
	 */
	public HtmlPartsType getType() {
		return type;
	}

	/**
	 * @param type
	 *            設定する type。
	 */
	public void setType(HtmlPartsType type) {
		this.type = type;
	}

	public String toString() {
		return toString("");
	}

	public String toString(String leftMrg) {

		StringBuilder sb = new StringBuilder();

		sb.append(leftMrg);

		sb.append("type=" + type.toString());
		sb.append(", ");

		sb.append("deep=" + deep);
		sb.append(", ");

		sb.append("tagName=" + tagName);
		sb.append(", ");

		sb.append("name=" + name);
		sb.append(", ");

		sb.append("endTag=" + endTagOrgString);
		sb.append(", ");

		sb.append("option:");
		if (option == null) {
			sb.append("null");
		} else {
			boolean first = true;
			for (String key : option.keySet()) {
				if (!first) {
					sb.append(", ");
				}
				first = false;
				String value = option.get(key);
				if (value.length() <= 0) {
					sb.append(key);
				} else {
					sb.append(key);
					sb.append("=");
					sb.append(value);
				}
			}
		}
		sb.append(", ");

		sb.append("orgString=" + orgString.replace('\n', '.').replace('\r', '.'));

		if (child != null) {
			sb.append("\n");
			leftMrg = leftMrg + "  ";
			for (HtmlParts part : child) {
				sb.append(part.toString(leftMrg));
				sb.append("\n");
			}
		}
		return sb.toString();
	}

	/**
	 * @return child を戻します。
	 */
	public List<HtmlParts> getChild() {
		return child;
	}

	/**
	 * @param child
	 *            設定する child。
	 */
	public void setChild(List<HtmlParts> child) {
		this.child = child;
	}

//	/**
//	 * @return endTagOption を戻します。
//	 */
//	public TreeMap<String, String> getEndTagOption() {
//		return endTagOption;
//	}
//
//	/**
//	 * @param endTagOption
//	 *            設定する endTagOption。
//	 */
//	public void setEndTagOption(TreeMap<String, String> endTagOption) {
//		this.endTagOption = endTagOption;
//	}
}
