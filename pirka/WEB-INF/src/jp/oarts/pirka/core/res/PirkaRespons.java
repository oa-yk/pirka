package jp.oarts.pirka.core.res;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;

import javax.servlet.http.HttpServletResponse;

/**
 * ブラウザーへのレスポンスクラス
 * 
 * @author ito
 *
 */
public abstract class PirkaRespons implements Serializable {
	
	/**
	 * HTTPレスポンスヘッダへの再作成
	 * @param res	レスポンス
	 */
	public void remakeHeader(HttpServletResponse res){
		//	デフォルトでは何もしない
	}

	/**
	 * ブラウザーに送信するレスポンスデータをパラメータで指定されたアウトプットストリームに書き込む
	 * 
	 * @param	os	アウトプットストリーム
	 */
	public abstract void writeRespons(OutputStream os) throws IOException;
	

}
