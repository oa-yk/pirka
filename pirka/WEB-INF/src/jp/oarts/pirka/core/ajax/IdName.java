package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * ID名
 * RequestDataをID指定で作成するときに使用されます
 * 
 * @author ito
 *
 */
public class IdName implements Serializable {
	
	/**	ID名	*/
	private String idName;

	/**
	 * コンストラクタ
	 * 
	 * @param idName	ID名
	 */
	public IdName(String idName) {
		this.idName = idName;
	}

	/**
	 * ID名取得
	 * 
	 * @return	ID名
	 */
	public String getIdName() {
		return idName;
	}

}
