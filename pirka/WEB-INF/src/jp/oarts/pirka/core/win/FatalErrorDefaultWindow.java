package jp.oarts.pirka.core.win;

public class FatalErrorDefaultWindow extends PirkaWindow implements PirkaFatalErrorWindow {

	public void setError(Throwable e) {
		e.printStackTrace();

	}

}
