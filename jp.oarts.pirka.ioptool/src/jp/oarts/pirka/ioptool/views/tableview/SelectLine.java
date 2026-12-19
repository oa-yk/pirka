package jp.oarts.pirka.ioptool.views.tableview;

public class SelectLine {
	String value;
	String displayText;

	
	public SelectLine(String value, String displayText) {
		super();
		this.value = value;
		this.displayText = displayText;
	}
	/**
	 * @return value
	 */
	public String getValue() {
		return value;
	}
	/**
	 * @param value セットする value
	 */
	public void setValue(String value) {
		this.value = value;
	}
	/**
	 * @return displayText
	 */
	public String getDisplayText() {
		return displayText;
	}
	/**
	 * @param displayText セットする displayText
	 */
	public void setDisplayText(String displayText) {
		this.displayText = displayText;
	}

}
