package jp.oarts.pirka.core.app;

import java.io.Serializable;
import java.util.Map;

import jp.oarts.pirka.core.win.DefaultWindow;
import jp.oarts.pirka.core.win.FatalErrorDefaultWindow;
import jp.oarts.pirka.core.win.PirkaWindow;

/**
 * デフォルトのエントリーポイント<BR>
 * 
 * 
 * @author ito
 * 
 */
public class StartApp extends EntryPoint implements Serializable {

	/**
	 * 初画面としてルートパッケージのIndexクラスが存在すればそのオブジェクトを返します。<BR>
	 * 存在しないときはpirkaのバージョン確認画面オブジェクトを戻します。
	 * 
	 * @param reqMap
	 *            パラメータマップ
	 */
	protected PirkaWindow getInitWindow(Map<String, String[]> reqMap) {

		Class indexWindowClass = null;
		try {
			indexWindowClass = Class.forName("Index");
		} catch (ClassNotFoundException e) {
			return new DefaultWindow();
		}

		try {
			Object indexWindowObject = indexWindowClass.newInstance();
			if (PirkaWindow.class.isInstance(indexWindowObject)) {
				return (PirkaWindow) indexWindowObject;
			}
		} catch (InstantiationException e) {
		} catch (IllegalAccessException e) {
		}

		return new FatalErrorDefaultWindow();
	}
}
