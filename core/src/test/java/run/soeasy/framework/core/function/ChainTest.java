package run.soeasy.framework.core.function;

import java.util.ArrayList;
import java.util.List;

public class ChainTest {
	@org.junit.Test
	public void test() throws Throwable {
		List<String> list = new ArrayList<String>();
		Chain<Object, Object, Throwable> chain = (e) -> e + "1";
		String value = chain.map((e) -> e + "2", (e) -> list.add("关闭2")).map((e) -> e + "3", (e) -> list.add("关闭3"))
				.apply("hello");
		assert "hello123".equals(value);
		assert list.get(0).equals("关闭3");
		assert list.get(1).equals("关闭2");
	}
}
