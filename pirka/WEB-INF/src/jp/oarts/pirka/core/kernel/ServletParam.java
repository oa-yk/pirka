package jp.oarts.pirka.core.kernel;

import java.io.Serializable;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ServletParam  implements Serializable{

	/** サーブレットリクエスト */
	private HttpServletRequest req;

	/** サーブレットレスポンス */
	private HttpServletResponse res;

	/** セッション */
	private HttpSession session;

	/**
	 * コンストラクタ
	 * 
	 * @param req
	 *            サーブレットリクエスト
	 * @param res
	 *            サーブレットレスポンス
	 */
	public ServletParam(HttpServletRequest req, HttpServletResponse res, HttpSession session) {
		this.req = req;
		this.res = res;
		this.session = session;
	}

	/**
	 * @return req を戻します。
	 */
	public HttpServletRequest getReq() {
		return req;
	}

	/**
	 * @param req
	 *            設定する req。
	 */
	public void setReq(HttpServletRequest req) {
		this.req = req;
	}

	/**
	 * @return res を戻します。
	 */
	public HttpServletResponse getRes() {
		return res;
	}

	/**
	 * @param res
	 *            設定する res。
	 */
	public void setRes(HttpServletResponse res) {
		this.res = res;
	}

	/**
	 * @return session を戻します。
	 */
	public HttpSession getSession() {
		return session;
	}

	/**
	 * @param session 設定する session。
	 */
	public void setSession(HttpSession session) {
		this.session = session;
	}

}
