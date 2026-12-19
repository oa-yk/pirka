package jp.oarts.pirka.core.kernel;

import java.io.IOException;
import java.io.Serializable;

/**
 * pirkaイメージ抽象クラス<BR>
 * 
 * @author ito
 * 
 */
public abstract class PirkaImage implements Serializable {

	/** GIFイメージのmimeタイプ */
	public static final String MIME_TYPE_GIF = "image/gif";

	/** JPEGイメージのmimeタイプ */
	public static final String MIME_TYPE_JPEG = "image/jpeg";

	/** PNGイメージのmimeタイプ */
	public static final String MIME_TYPE_PNG = "image/png";

	/** TIFFイメージのmimeタイプ */
	public static final String MIME_TYPE_TIFF = "image/tiff";

	/**
	 * イメージを取得します。
	 * 
	 * @return イメージのバイト配列
	 * @throws IOException
	 */
	public abstract byte[] getImage() throws IOException;

	/**
	 * mimeタイプを取得します。
	 * 
	 * @return mimeタイプ
	 */
	public abstract String getMimeType();
}
