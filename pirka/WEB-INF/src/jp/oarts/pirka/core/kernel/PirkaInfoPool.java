package jp.oarts.pirka.core.kernel;

import java.io.IOException;
import java.io.Serializable;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.analyzer.cls.ClassAnalyzer;
import jp.oarts.pirka.core.analyzer.html.HtmlFieldMapAnalyzer;
import jp.oarts.pirka.core.analyzer.html.HtmlIncludeAnalyzer;
import jp.oarts.pirka.core.analyzer.html.HtmlMockupAnalyzer;
import jp.oarts.pirka.core.analyzer.html.HtmlSplitAnalyzer;
import jp.oarts.pirka.core.app.EntryPointIF;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.HtmlParts;

/**
 * 情報プール
 * 
 * @author ito
 * 
 */
public class PirkaInfoPool  implements Serializable{

	/** HTMLパーツリストマップ */
	private static final HashMap<String, List<HtmlParts>> htmlPool = new HashMap<String, List<HtmlParts>>();

	/** フィールドマップ */
	private static final HashMap<String, Map<String, FieldMap>> fieldPool = new HashMap<String, Map<String, FieldMap>>();

	/** メソッドマップ */
	private static final HashMap<String, Map<String, Method>> methodMap = new HashMap<String, Map<String, Method>>();

	/**
	 * HTMLファイル名に対応するHTMLパーツリストをプールより取得する<BR>
	 * プールにない場合はHTMLファイル名で示されるHTMLファイルイメージを解析しプールへ格納する
	 * 
	 * @param htmlFileName
	 *            HTMLファイル名
	 * @return HTMLパーツリスト
	 */
	public static synchronized List<HtmlParts> getHtmlPartsList(String htmlFileName) {

		List<HtmlParts> htmlPartsList = null;

		if (!htmlPool.containsKey(htmlFileName)) {
			// 解析して 格納
			StringReader sr = null;
			try {
				String html = HtmlIncludeAnalyzer.include(htmlFileName);
				sr = new StringReader(html);
				htmlPartsList = HtmlSplitAnalyzer.getHtmlParts(sr);
				htmlPartsList = HtmlMockupAnalyzer.cutMockup(htmlPartsList);
			} catch (IOException e) {
				// 何もしない
			} finally {
				if (sr != null) {
					sr.close();
				}
			}

			htmlPool.put(htmlFileName, htmlPartsList);
		} else {

			htmlPartsList = htmlPool.get(htmlFileName);
		}
		return htmlPartsList;

	}


	/**
	 * HTMLファイル名に対応する初期値のフィールドマップをプールより取得する<BR>
	 * プールにない場合は解析しプールへ格納する
	 * 
	 * @param htmlFileName
	 *            HTMLファイル名
	 * @param entryPoint
	 *            エントリーポイントオブジェクト
	 * @return 初期値のフィールドマップ
	 */
	public static synchronized FieldMap getFieldMap(String htmlFileName) {

		EntryPointIF entryPoint = PirkaThreadMap.getEntryPointObjct();
		String entryPointClassName = entryPoint.getClass().getName();

		// クラス毎のコントロールマップを取り出す
		Map<String, FieldMap> entryPointClassMap = fieldPool.get(entryPointClassName);
		if (entryPointClassMap == null) { // 無ければ新規に作成
			entryPointClassMap = new HashMap<String, FieldMap>();
			fieldPool.put(entryPointClassName, entryPointClassMap);
		}

		FieldMap fieldMap = null;
		if (!entryPointClassMap.containsKey(htmlFileName)) {
			// 解析して 格納
			List<HtmlParts> htmlPartsList = getHtmlPartsList(htmlFileName);
			fieldMap = HtmlFieldMapAnalyzer.getFieldMap(htmlPartsList, entryPoint.getCtrlProcesserMap());
			entryPointClassMap.put(htmlFileName, fieldMap);
		} else {
			fieldMap = entryPointClassMap.get(htmlFileName);
		}
		return fieldMap;

	}
	
	
	/**
	 * パラメータで指定されたオブジェクトとアクション名よりアクションメソッドをプールより取得する<BR>
	 * プールにない場合は解析しプールへ格納する
	 * 
	 * @param object
	 *            オブジェクト
	 * @param name
	 *            アクション名
	 * @return アクションメソッド
	 */
	public static synchronized Method getMethod(Object object, String name) {
		return getMethodMap(object).get(name);
	}

	/**
	 * パラメータで指定されたオブジェクトよりアクションメソッドマップをプールより取得する<BR>
	 * プールにない場合は解析しプールへ格納する
	 * 
	 * @param object
	 *            オブジェクト
	 * @return アクションメソッド
	 */
	private static Map<String, Method> getMethodMap(Object object) {

		Map<String, Method> rtnMap = null;
		String className = object.getClass().getName();

		if (!methodMap.containsKey(className)) {
			rtnMap = ClassAnalyzer.getMethodMap(object);
			methodMap.put(className, rtnMap);
		} else {
			rtnMap = methodMap.get(className);
		}

		return rtnMap;
	}

}
