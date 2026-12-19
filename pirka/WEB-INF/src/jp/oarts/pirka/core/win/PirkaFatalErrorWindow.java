package jp.oarts.pirka.core.win;

/**
 * フェータルエラーウィンドウインターフェース
 * @author ito
 *
 */
public interface PirkaFatalErrorWindow {
	
	/**
	 * 例外を設定します。
	 * @param e	例外
	 */
	public	void	setError(Throwable e);
}
