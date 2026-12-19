package jp.oarts.pirka.iop.tool.web.tools;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.TreeMap;

import jp.oarts.pirka.core.ctrl.SelectList;
import jp.oarts.pirka.iop.tool.core.business.AttributeItem;
import jp.oarts.pirka.iop.tool.core.business.FileCreatorSampleModelerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.InterfaceProject;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
import jp.oarts.pirka.iop.tool.core.general.constants.DbType;
import jp.oarts.pirka.iop.tool.core.general.vo.AttributeData;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
import jp.oarts.pirka.iop.tool.core.general.vo.Selecter;

public class IopUtil {

	/**
	 * ファイル名をプロジェクト用ファイル名に変更する
	 *
	 * @param fileName
	 *            ファイル名
	 * @return プロジェクト用ファイル名
	 */
	public static String remakeProjectFileName(String fileName) {

		return addFileEx(fileName, ".xml");
	}

	/**
	 * ファイル名に指定された拡張子が無ければ付加する
	 *
	 * @param fileName
	 *            ファイル名
	 * @param ex
	 *            拡張子
	 * @return 拡張子付ファイル名
	 */
	public static String addFileEx(String fileName, String ex) {

		int length = fileName.length();
		if (length < ex.length() || !fileName.substring(length - ex.length()).equalsIgnoreCase(ex)) {
			fileName = fileName + ex;
		}

		return fileName;
	}

	/**
	 * プロジェクト内のインターフェース名のセレクトリストを作成する
	 *
	 * @param interfaceProject
	 * @return セレクトリスト
	 */
	public static SelectList getInterfaceDataSelecter(InterfaceProject interfaceProject) {
		return getInterfaceDataSelecter(interfaceProject, true);
	}

	/**
	 * プロジェクト内のインターフェース名のセレクトリストを作成する
	 *
	 * @param interfaceProject
	 * @param useSpaceRow
	 * @return セレクトリスト
	 */
	public static SelectList getInterfaceDataSelecter(InterfaceProject interfaceProject, boolean useSpaceRow) {
		try {
			SelectList list = new SelectList();
			DecimalFormat fmt = new DecimalFormat("0000");

			if (useSpaceRow) {
				list.add("", "");
			}
			InterfaceDataManager interfaceDataManager = interfaceProject.getInterfaceDataManager();
			for (Integer dataId : interfaceDataManager.getInterfaceDataIdListOrderByName()) {
				InterfaceData interfaceData = interfaceDataManager.getInterfaceData(dataId);
				String value = interfaceData.getName() + " ( " + fmt.format(interfaceData.getDataId()) + " : "
						+ interfaceData.getNameJp() + " )";
				list.add(value, "" + interfaceData.getDataId());
			}

			return list;
		} catch (InterfaceException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * DBのセレクトリストを作成する
	 *
	 * @return セレクトリスト
	 */
	public static SelectList getDbSelecter() {
		return getDbSelecter(true);
	}

	/**
	 * DBのセレクトリストを作成する
	 *
	 * @param useSpaceRow
	 * @return セレクトリスト
	 */
	public static SelectList getDbSelecter(boolean useSpaceRow) {

		SelectList list = new SelectList();

		if (useSpaceRow) {
			list.add("", "");
		}
		for (DbType type : DbType.values()) {
			list.add(type.getName(), type.toString());
		}

		return list;
	}

	/**
	 * 属性セレクターをセレクトリストに変換する
	 *
	 * @param selecters
	 * @return セレクトリスト
	 */
	public static SelectList convartSelectList(Selecter[] selecters) {

		SelectList list = new SelectList();

		for (Selecter selecter : selecters) {
			list.add(selecter.getText(), selecter.getValue());
		}

		return list;
	}

	/**
	 * インターフェースタイトル名を取得する
	 *
	 * @param interfaceProject
	 * @param interfaceDataId
	 * @return インターフェースタイトル名
	 */
	public static String getInterfaceTitle(InterfaceProject interfaceProject, String interfaceDataId) {
		try {
			if (interfaceDataId == null) {
				return "";
			}

			int dataId;

			try {
				dataId = Integer.valueOf(interfaceDataId);
			} catch (NumberFormatException e) {
				return "";
			}

			DecimalFormat fmt = new DecimalFormat("0000");

			InterfaceDataManager interfaceDataManager = interfaceProject.getInterfaceDataManager();
			InterfaceData interfaceData = interfaceDataManager.getInterfaceData(dataId);
			String value = interfaceData.getName() + " ( " + fmt.format(interfaceData.getDataId()) + " : "
					+ interfaceData.getNameJp() + " )";

			return value;
		} catch (InterfaceException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * セレクトリストより指定されたキーに対応するテキストを取得する
	 *
	 * @param selecters
	 * @param key
	 * @return テキスト
	 */
	public static String searchTextFromSelectList(Selecter[] selecters, String key) {
		String value = null;

		for (Selecter selecter : selecters) {
			if (selecter.getValue().equals(key)) {
				value = selecter.getText();
			}
		}

		if (value == null) {
			return "";
		}

		return value;

	}

	/**
	 * 文字列からSQL文字列を削除する
	 *
	 * @param str
	 * @return
	 */
	public static String cutSqlString(String str) {
		StringBuilder sb = new StringBuilder();

		char startChar = 0;
		boolean strFlag = false;

		for (char c : str.toCharArray()) {
			if (!strFlag) {
				if (c == '\'' || c == '\"') {
					strFlag = true;
					startChar = c;
				}
				sb.append(c);
			} else {
				if (c == startChar) {
					strFlag = false;
					sb.append(c);
				}
			}
		}

		return sb.toString();
	}

	/**
	 * 文字列から文字列記号内で挟まれた部分以外に存在する空白を削除する
	 *
	 * @param str
	 * @return
	 */
	public static String cutSqlSpace(String str) {
		StringBuilder sb = new StringBuilder();

		char startChar = 0;
		boolean strFlag = false;

		for (char c : str.toCharArray()) {
			if (!strFlag) {
				if (c == '\'' || c == '\"') {
					strFlag = true;
					startChar = c;
					sb.append(c);
				} else if (c != ' ' && c != '\t' && c != '\r' && c != '\f') {
					sb.append(c);
				}
			} else {
				if (c == startChar) {
					strFlag = false;
					sb.append(c);
				} else {
					sb.append(c);
				}
			}
		}

		return sb.toString();
	}

	/**
	 * SQL（create table）のデフォルト指定にnextvalが設定されていたらシーケンス名を 返す。もし、無ければnullが返る。
	 *
	 * @param defaultString
	 * @return シーケンス名
	 */
	public static String getSequenceNameFromNextval(String defaultString) {

		if (defaultString == null) {
			return null;
		}

		defaultString = cutSqlSpace(defaultString);

		String nextval = "nextval('";

		if (defaultString.length() <= nextval.length()) {
			return null;
		}

		if (!defaultString.substring(0, nextval.length()).equalsIgnoreCase(nextval)) {
			return null;
		}

		int index = defaultString.indexOf('\'', nextval.length());
		if (index < 1) {
			return null;
		}

		return defaultString.substring(nextval.length(), index);
	}

	/**
	 * インターフェースにアッタチされているデータの整合性チェックを行う
	 *
	 * @param dataId
	 *            チェック対象のインターフェースID
	 * @param interfaceProject
	 *            プロジェクト
	 * @param pluginName
	 *            チェック対象のプラグイン名
	 * @throws InterfaceException
	 */
	public static void checkAttach(int dataId, InterfaceProject interfaceProject) throws InterfaceException {

		try {

			HashMap<String, TreeMap<Integer, HashMap<String, AttributeData>>> dataMap = new HashMap<String, TreeMap<Integer, HashMap<String, AttributeData>>>();

			InterfaceData ifData = interfaceProject.getInterfaceDataManager().getInterfaceData(dataId);

			for (Integer itemId : ifData.getAllItemIdList()) {

				InterfaceDataItem item = ifData.getItem(itemId);

				for (String attachName : ifData.getAttachList()) {

					TreeMap<Integer, HashMap<String, AttributeData>> aDataMap = null;
					if (dataMap.containsKey(attachName)) {
						aDataMap = dataMap.get(attachName);
					} else {
						aDataMap = new TreeMap<Integer, HashMap<String, AttributeData>>();
						dataMap.put(attachName, aDataMap);
					}

					HashMap<String, AttributeData> itemDataMap = new HashMap<String, AttributeData>();
					aDataMap.put(itemId, itemDataMap);
					FileCreatorSampleModelerPlugin plugin = PluginManager.getInstance().getAttachPlugin(attachName);

					if (plugin.useDisableItemsAttribute() || item.isEnable()) {
						for (AttributeItem aItem : plugin.getAttributeItems()) {
							AttributeData attributeData = ifData.getAttribute(itemId, attachName, aItem.getName());
							if (attributeData == null) {
								itemDataMap.put(aItem.getName(), aItem.getDefaultValue());
							} else {
								itemDataMap.put(aItem.getName(), attributeData);
							}
							aItem.check(attributeData.getValue(), item);
						}

						plugin.checkAttribute(dataId, itemId, itemDataMap, interfaceProject);
					}
				}
			}

			for (String attachName : ifData.getAttachList()) {
				FileCreatorSampleModelerPlugin plugin = PluginManager.getInstance().getAttachPlugin(attachName);
				plugin.checkAttribute(dataId, dataMap, interfaceProject);
			}

		} catch (InterfaceException e) {
			throw new InterfaceException("アッタチされている属性に誤りがあります " + e.getMessage());
		}
	}

	public static void main(String[] args) {
		String s = "";

		s = "nextval('sssss')";
		System.out.println(s + " -> " + cutSqlString(s));

		s = "nextval(\"sssss\")";
		System.out.println(s + " -> " + cutSqlString(s));

		s = "\"nextval('sssss')\"";
		System.out.println(s + " -> " + cutSqlString(s));

		s = "'nextval(\"sssss\")'";
		System.out.println(s + " -> " + cutSqlString(s));
	}

}
