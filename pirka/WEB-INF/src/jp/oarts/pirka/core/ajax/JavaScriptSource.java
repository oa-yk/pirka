package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * JavaScritソース
 * 
 * @author ito
 * 
 */
public class JavaScriptSource implements JavaScript, Serializable {

	/** ソース */
	private String source;

	/**
	 * コンストラクタ
	 * 
	 * @param source
	 *            JavaScriptソース
	 */
	public JavaScriptSource(String source) {
		this.source = source;
	}

	
	public String getScript() {
		return source;
	}

}
