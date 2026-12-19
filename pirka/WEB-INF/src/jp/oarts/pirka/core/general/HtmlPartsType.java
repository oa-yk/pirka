package jp.oarts.pirka.core.general;

import java.io.Serializable;

/**
 * HTMLパーツの種類
 * 
 * @author ito
 *
 */
public enum HtmlPartsType  implements Serializable{

	/** 文字列 */
	STRING,
	
	/** コメント */
	COMMENT,
	
	/** タグ(開始タグ) */
	TAG,
	
	/** 終了タグ */
	TAG_END, ;

}
