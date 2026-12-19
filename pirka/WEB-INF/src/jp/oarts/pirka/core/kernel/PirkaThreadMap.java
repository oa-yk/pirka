package jp.oarts.pirka.core.kernel;

import java.io.Serializable;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jp.oarts.pirka.core.app.EntryPointIF;
import jp.oarts.pirka.core.app.OfflineEntryPoint;

/**
 * Pirkaカーネル
 * 
 * @author ito
 * 
 */
public class PirkaThreadMap implements Serializable {

	/** エントリーポイントオブジェクトマップ */
	private static final HashMap<Long, EntryPointIF> entryPointObjectMap = new HashMap<Long, EntryPointIF>();

	/** サーブレットパラメータマップオブジェクトマップ */
	private static final HashMap<Long, ServletParam> servletParamMap = new HashMap<Long, ServletParam>();

	/**
	 * エントリーポイントオブジェクトマップへ現在のスレッドにエントリーポイントオブジェクトを設定する
	 * 
	 * @param entryPoint
	 *            エントリーポイントオブジェクト
	 */
	public static synchronized void setEntryPointObject(EntryPointIF entryPoint) {
		entryPointObjectMap.put(Thread.currentThread().getId(), entryPoint);
	}

	/**
	 * 現在のスレッドに対応するエントリーポイントオブジェクトをエントリーポイントオブジェクトマップより削除する
	 */
	public static synchronized void removeEntryPointObject() {
		entryPointObjectMap.remove(Thread.currentThread().getId());
	}

	/**
	 * 現在のスレッドに対応するエントリーポイントオブジェクトをエントリーポイントオブジェクトマップより取得する
	 * 
	 * @param エントリーポイントオブジェク
	 *            無い時はオフラインエントリーポイントオブジェクト
	 */
	public static synchronized EntryPointIF getEntryPointObjct() {
		EntryPointIF entryPoint = entryPointObjectMap.get(Thread.currentThread().getId());
		if (entryPoint == null) {
			return OfflineEntryPoint.getInstance();
		}
		return entryPoint;
	}

	// /////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * サーブレットパラメータマップへ現在のサーブレットパラメータを設定する
	 * 
	 * @param req
	 *            サーブレットリクエスト
	 * @param res
	 *            サーブレットレスポンス
	 * @param session
	 *            セッション
	 */
	public static synchronized void setServletPartam(HttpServletRequest req, HttpServletResponse res, HttpSession session) {
		servletParamMap.put(Thread.currentThread().getId(), new ServletParam(req, res, session));
	}

	/**
	 * サーブレットパラメータマップへセッションを設定する
	 * 
	 * @param session
	 *            セッション
	 */
	public static synchronized void setSession(HttpSession session) {
		ServletParam servletParam = servletParamMap.get(Thread.currentThread().getId());
		if (servletParam == null) {
			return;
		}
		servletParam.setSession(session);
	}

	/**
	 * 現在のスレッドに対応するサーブレットパラメータをサーブレットパラメータマップより削除する
	 */
	public static synchronized void removeServletParam() {
		servletParamMap.remove(Thread.currentThread().getId());
	}

	/**
	 * 現在のスレッドに対応するサーブレットパラメータのリクエストをサーブレットパラメータマップより取得する
	 * 
	 * @param リクエスト
	 * 
	 */
	public static synchronized HttpServletRequest getServletReq() {
		ServletParam servletParam = servletParamMap.get(Thread.currentThread().getId());
		if (servletParam == null) {
			return null;
		}
		return servletParam.getReq();
	}

	/**
	 * 現在のスレッドに対応するサーブレットパラメータのレスポンスをサーブレットパラメータマップより取得する
	 * 
	 * @param レスポン
	 * 
	 */
	public static synchronized HttpServletResponse getServletRes() {
		ServletParam servletParam = servletParamMap.get(Thread.currentThread().getId());
		if (servletParam == null) {
			return null;
		}
		return servletParam.getRes();
	}

	/**
	 * 現在のスレッドに対応するセションをサーブレットパラメータマップより取得する
	 * 
	 * @param セション
	 * 
	 */
	public static synchronized HttpSession getSession() {
		ServletParam servletParam = servletParamMap.get(Thread.currentThread().getId());
		if (servletParam == null) {
			return null;
		}
		return servletParam.getSession();
	}

}
