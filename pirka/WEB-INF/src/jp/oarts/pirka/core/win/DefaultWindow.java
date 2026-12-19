package jp.oarts.pirka.core.win;

import jp.oarts.pirka.core.kernel.FieldMap;
import jp.oarts.pirka.core.kernel.Version;

public class DefaultWindow extends PirkaWindow {

	public DefaultWindow() {
		FieldMap field = getFieldMap();

		field.setValue("ver", Version.version);
	}
}
