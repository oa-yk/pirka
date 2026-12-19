package jp.oarts.pirka.ioptool.model;

/**
 * インターフェース一覧用インターフェースデータ
 * @author oa
 *
 */
public class InterfaceName {
	private int interfaceDataId;
	private String interfaceId;	
	private String interfaceName;

	public InterfaceName(){

	}
	
	/**
	 * @return interfaceDataId
	 */
	public int getInterfaceDataId() {
		return interfaceDataId;
	}

	/**
	 * @param interfaceDataId セットする interfaceDataId
	 */
	public void setInterfaceDataId(int interfaceDataId) {
		this.interfaceDataId = interfaceDataId;
	}

	/**
	 * @return interfaceId
	 */
	public String getInterfaceId() {
		return interfaceId;
	}

	/**
	 * @param interfaceId セットする interfaceId
	 */
	public void setInterfaceId(String interfaceId) {
		this.interfaceId = interfaceId;
	}

	/**
	 * @return interfaceName
	 */
	public String getInterfaceName() {
		return interfaceName;
	}

	/**
	 * @param interfaceName セットする interfaceName
	 */
	public void setInterfaceName(String interfaceName) {
		this.interfaceName = interfaceName;
	}


	
}
