package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * Ajax用のJavaScriptラッパーインターフェース
 * @author ito
 *
 */
public interface JavaScript extends Serializable {

	public String getScript();
}
