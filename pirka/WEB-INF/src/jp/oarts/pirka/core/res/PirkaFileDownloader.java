package jp.oarts.pirka.core.res;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;

import javax.servlet.http.HttpServletResponse;

public abstract class PirkaFileDownloader extends PirkaRespons {

	/** ファイル名 */
	private String fileName;

	/** マイムタイプ */
	private String mime;

	/**
	 * コンストラクタ
	 * 
	 * @param fileName
	 *            ファイル名
	 */
	public PirkaFileDownloader(String fileName) {
		this(fileName, "application/octet-stream");
	}

	/**
	 * コンストラクタ
	 * 
	 * @param fileName
	 *            ファイル名
	 * @param mime
	 *            マイムタイプ
	 */
	public PirkaFileDownloader(String fileName, String mime) {
		this.fileName = fileName;
		this.mime = mime;
	}

	/**
	 * HTTPレスポンスヘッダへの再作成
	 * 
	 * @param res
	 */
	public void remakeHeader(HttpServletResponse res) {

		res.setContentType(mime);
		String downloadFileName = fileName;
		try {
			downloadFileName = new String(fileName.getBytes("Shift_JIS"), "ISO8859_1");
		} catch (UnsupportedEncodingException e) {
			// 何もしない
		}
		res.addHeader("Content-Disposition", "attachment; filename=\"" + downloadFileName + "\"");
	}

	/**
	 * ブラウザーに送信するレスポンスデータをパラメータで指定されたアウトプットストリームに書き込む
	 * 
	 * @param os
	 *            アウトプットストリーム
	 */
	public abstract void writeRespons(OutputStream os) throws IOException;

}
