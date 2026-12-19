package jp.oarts.pirka.core.res;

import java.io.IOException;
import java.io.OutputStream;

import javax.servlet.http.HttpServletResponse;

public class PirkaImageDownloader extends PirkaRespons {

	/** マイムタイプ */
	private String mimeType;

	/** イメージ */
	private byte[] image;

	/**
	 * コンストラクタ
	 * 
	 * @param mimeType
	 *            マイムタイプ
	 * @param image
	 *            イメージ
	 */
	public PirkaImageDownloader(String mimeType, byte[] image) {
		this.mimeType = mimeType;
		this.image = image;
	}

	/**
	 * HTTPレスポンスヘッダへの再作成
	 * 
	 * @param res
	 */
	public void remakeHeader(HttpServletResponse res) {
		res.setContentType(mimeType);
	}

	/**
	 * ブラウザーに送信するレスポンスデータをパラメータで指定されたアウトプットストリームに書き込む
	 * 
	 * @param os
	 *            アウトプットストリーム
	 */
	public void writeRespons(OutputStream os) throws IOException {
		os.write(image);
	}

}
