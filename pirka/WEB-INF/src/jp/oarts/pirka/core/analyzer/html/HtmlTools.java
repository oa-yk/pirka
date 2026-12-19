package jp.oarts.pirka.core.analyzer.html;

import java.io.IOException;
import java.io.Reader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;

/**
 * HTML解析用のツール群
 * 
 * @author ito
 * 
 */
public class HtmlTools  implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8207798152943945086L;

	/** タグ構成文字 */
	private static final String TAG_HAR = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789$_";

	/** タグ内セパレータ文字 */
	private static final String TAG_IN_SEPARATOR = " \t\r\n";

	/**
	 * タグ内の属性間のセパレータを構成している文字であるかの検証
	 * 
	 * @param c
	 *            文字
	 * @return true=タグ内セパレータ文字
	 */
	static boolean isTagInSeparator(char c) {
		return TAG_IN_SEPARATOR.indexOf(c) >= 0;
	}

	/**
	 * タグを構成している文字であるかの検証（<>は除く）
	 * 
	 * @param c
	 *            文字
	 * @return true=タグ構成文字
	 */
	static boolean isTagChar(char c) {
		return TAG_HAR.indexOf(c) >= 0;
	}

	/**
	 * HTMLパーツリストよりHTML文字列を作成します。
	 * 
	 * @param partsList
	 *            パーツリスト
	 * @return 文字列
	 */
	static String makeHtmlString(List<HtmlParts> partsList) {
		StringBuilder sb = new StringBuilder();

		for (HtmlParts parts : partsList) {
			sb.append(parts.getOrgString());
			if (parts.getChild() != null) {

				sb.append(makeHtmlString(parts.getChild()));
				sb.append(parts.getEndTag());
			}
		}

		return sb.toString();
	}

		/**
	 * タグ文字列から属性を抜き出しマップを作成する
	 * 
	 * @param tagString
	 *            タグ文字列
	 * @return 属性マップ
	 */
	static TreeMap<String, String> getOptionMap(String tagString) {

		String[] strList = HtmlTools.tagSplit(tagString);

		TreeMap<String, String> map = new TreeMap<String, String>();
		for (int i = 1; i < strList.length; i++) {
			char c = strList[i].charAt(0);
			if (c == '\'' || c == '\"' || c == '=') {
				// error
			} else {
				if (i < strList.length - 1) {
					if (strList[i + 1].charAt(0) == '=') {
						if (i < strList.length - 2) {
							map.put(strList[i].toLowerCase(), HtmlTools.cutQuotation(strList[i + 2]));
							i = i + 2;
						} else {
							map.put(strList[i].toLowerCase(), "");
							i = i + 1;
						}
					} else {
						map.put(strList[i].toLowerCase(), null);
					}

				} else {
					map.put(strList[i].toLowerCase(), null);
				}
			}
		}

		return map;
	}

	/**
	 * タグまたはコメントを分解する
	 * 
	 * @param tagString
	 *            タグ又はコメント文字列
	 * @return 分解されたリスト
	 */
	static String[] tagSplit(String tagString) {

		ArrayList<String> list = new ArrayList<String>();

		char q = 0;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < tagString.length() - 1; i++) {
			char c = tagString.charAt(i);
			if (q != 0) {
				sb.append(c);
				if (q == c) {
					list.add(sb.toString());
					sb.setLength(0);
					q = 0;
				}
			} else if (c == '\'' || c == '\"') {
				if (sb.length() > 0) {
					list.add(sb.toString());
					sb.setLength(0);
				}
				sb.append(c);
				q = c;
			} else if (c == '=') {
				if (sb.length() > 0) {
					list.add(sb.toString());
					sb.setLength(0);
				}
				list.add("=");
			} else {
				if (sb.length() <= 0) {
					if (!HtmlTools.isTagInSeparator(c)) {
						sb.append(c);
					}
				} else {
					if (HtmlTools.isTagInSeparator(c)) {
						list.add(sb.toString());
						sb.setLength(0);
					} else {
						sb.append(c);
					}
				}
			}
		}
		if (sb.length() > 0) {
			list.add(sb.toString());
		}
		return list.toArray(new String[0]);
	}

	/**
	 * 文字列がシングルコーテーション、ダブルコーテーションの何れかに囲まれていたらそれを削除した文字列を返す。
	 * 
	 * @param str
	 *            文字列
	 * @return シングルコーテーション、ダブルコーテーションが外された文字列
	 */
	static String cutQuotation(String str) {
		if (str == null || str.length() < 1) {
			return str;
		}

		char c = str.charAt(0);
		if (c != '\'' && c != '\"') {
			return str;
		}

		char ec = str.charAt(str.length() - 1);
		if (c == ec) {
			if (str.length() > 2) {
				return str.substring(1, str.length() - 1);
			} else {
				return "";
			}
		}
		return str.substring(1);
	}

	/**
	 * リーダーより文字列の終端までを取り出しストリングビルダーオブジェクトへ格納する。（終端文字は格納しない）
	 * 
	 * @param sb
	 *            取り出した文字列を格納するストリングビルダーオブジェクト
	 * @param r
	 *            リーダー
	 * @param s
	 *            終端文字
	 * @throws IOException
	 */
	static void stringStart(StringBuilder sb, Reader r, char s) throws IOException {

		while (true) {
			int cint = r.read();
			if (cint < 0) {
				break;
			}
			char c = (char) cint;

			sb.append(c);
			if (c == s) {
				return;
			}
		}

	}

	/**
	 * HTMLパーツリストのクローンを作成する
	 * 
	 * @param list
	 *            HTMLパーツリスト
	 * @return 複製されたHTMLパーツリスト
	 */
	public static List<HtmlParts> cloneHtmlPartsList(List<HtmlParts> list) {

		List<HtmlParts> cloneList = new ArrayList<HtmlParts>();

		for (HtmlParts parts : list) {
			cloneList.add((HtmlParts) parts.clone());
		}

		return cloneList;
	}

	/**
	 * HTML展開時の名前を作成する
	 * 
	 * @param baseName
	 *            ベース名
	 * @param loopSufix
	 *            ループサフィックス名
	 * @return HTML展開時の名前
	 */
	public static String makeName(String baseName, String loopSufix) {
		if (loopSufix == null || loopSufix.length() <= 0) {
			return baseName;
		}
		return baseName + loopSufix;
	}

	/**
	 * HTML展開時の名前を作成する
	 * 
	 * @param loopSufix
	 *            ループサフィックス名
	 * @param groupLoopLevel
	 *            グループループレベル（0が一番内側）
	 * @return HTML展開時の名前
	 */
	public static String changeSuffix( String loopSufix, int groupLoopLevel) {
		if (groupLoopLevel <= 0) {
			return loopSufix;
		}
		String[] loopStrs = loopSufix.split("\\$");
		int count = loopStrs.length-1 - groupLoopLevel;
		if (count <= 0) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 1; i <= count; i++) {
			sb.append('$');
			sb.append(loopStrs[i]);
		}
		return sb.toString();
	}

	/**
	 * HTMLパーツリストより文字列に簡易変換する
	 * 
	 * @param list
	 *            HTMLパーツリスト
	 * @return HTMLイメージ
	 */
	public static String toSimpleString(List<HtmlParts> list) {

		StringBuilder sb = new StringBuilder();
		if (list != null) {
			for (HtmlParts parts : list) {
				if (parts.getType() == HtmlPartsType.TAG) {

					sb.append('<');
					sb.append(parts.getTagName());
					sb.append(changeHtmlOption2String(parts.getOption()));
					sb.append('>');

					if (parts.getChild() != null) { // シングルタグ
						sb.append(toSimpleString(parts.getChild()));
						sb.append("</");
						sb.append(parts.getTagName());
						// sb.append(changeHtmlOption2String(parts.getEndTagOption()));
						sb.append('>');
					}
				} else {
					sb.append(parts.getOrgString());
				}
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
	private static String changeHtmlOption2String(Map<String, String> optionMap) {
		StringBuilder sb = new StringBuilder();

		// タイプ
		addOption(sb, optionMap, "type");

		// ネーム
		addOption(sb, optionMap, "name");

		for (String key : optionMap.keySet()) {

			if (!key.equalsIgnoreCase("type") && !key.equalsIgnoreCase("name")) {
				addOption(sb, optionMap, key);
			}
		}

		return sb.toString();
	}

	private static boolean addOption(StringBuilder sb, Map<String, String> optionMap, String optionName) {
		if (optionMap.containsKey(optionName)) {
			sb.append(' ');
			sb.append(optionName);
			String value = optionMap.get(optionName);
			if (value != null) {
				sb.append('=');
				sb.append('\"');
				sb.append(value);
				sb.append('\"');
			}
			return true;
		}
		return false;
	}

	/**
	 * 文字列をWEBセーフな文字列に変換する。
	 * 
	 * @param str
	 *            文字列
	 * @return WEBセーフな文字列
	 */
	static public String webString(String str) {
		if (str == null) {
			return "";
		}

		StringBuffer sb = new StringBuffer();
		char c;

		for (int i = 0; i < str.length(); i++) {
			c = str.charAt(i);
			switch (c) {
			case '<':
				sb.append("&lt;");
				break;
			case '>':
				sb.append("&gt;");
				break;
			case '\"':
				sb.append("&quot;");
				break;
			case '&':
				sb.append("&amp;");
				break;
			// 削除 2006/11/21 By S.Ito テキストボックスで不具合が発生するため
			// case ' ' : // 2006/11/21 追加 By S.Ito
			// sb.append("&nbsp;");
			// break;
			default:
				sb.append(c);
				break;
			}
		}
		return sb.toString();
	}

	// 2006/11/21 追加 By S.Ito /////////////////////////////////////
	/**
	 * 文字列をWEBセーフな文字列に変換する。スペースも変換する。
	 * 
	 * @param str
	 *            文字列
	 * @return WEBセーフな文字列
	 */
	static public String webStringWithSpace(String str) {
		if (str == null) {
			return "";
		}

		StringBuffer sb = new StringBuffer();
		char c;

		for (int i = 0; i < str.length(); i++) {
			c = str.charAt(i);
			switch (c) {
			case '<':
				sb.append("&lt;");
				break;
			case '>':
				sb.append("&gt;");
				break;
			case '\"':
				sb.append("&quot;");
				break;
			case '&':
				sb.append("&amp;");
				break;
			case ' ':
				sb.append("&nbsp;");
				break;
			default:
				sb.append(c);
				break;
			}
		}
		return sb.toString();
	}
	// //////////////////////////////////////////////////////////////////////

	/**
	 * JavaScriptの文字列を安全な形式に変換する
	 * 
	 * @param	str	文字列
	 * @return	変換された文字列
	 */
	public static String javaScriptString(String str){
		if (str == null) {
			return "";
		}

		StringBuffer sb = new StringBuffer();
		char c;

		for (int i = 0; i < str.length(); i++) {
			c = str.charAt(i);
			switch (c) {
			case '\\':
				sb.append("\\\\");
				break;
			case '\"':
				sb.append("\\\"");
				break;
			case '\'':
				sb.append("\\'");
				break;
			case '\t':
				sb.append("\\t");
				break;
			case '\n':
				sb.append("\\n");
				break;
			case '\f':
				sb.append("\\f");
				break;
			case '\b':
				sb.append("\\b");
				break;
			case '\r':
				sb.append("\\r");
				break;
			default:
				sb.append(c);
				break;
			}
		}
		return sb.toString();
	}

}
