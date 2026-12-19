package jp.oarts.pirka.core.res;

import java.io.IOException;
import java.io.OutputStream;

/**
 * バイト配列のダウンロード用レスポンス
 * 
 * @author ito
 * 
 */
public class PirkaFileDownloaderFromBytes extends PirkaFileDownloader {

	/** レスポンスデータ */
	private byte[] resData;

	/**
	 * コンストラクタ
	 * 
	 * @param resData
	 */
	public PirkaFileDownloaderFromBytes(String fileName, byte[] resData) {
		super(fileName);
		this.resData = resData;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param resData
	 */
	public PirkaFileDownloaderFromBytes(String fileName, String mime, byte[] resData) {
		super(fileName, mime);
		this.resData = resData;
	}

	/**
	 * ブラウザーに送信するレスポンスデータをパラメータで指定されたアウトプットストリームに書き込む
	 * 
	 * @param os
	 *            アウトプットストリーム
	 */
	public void writeRespons(OutputStream os) throws IOException {
		os.write(resData);
	}

}
