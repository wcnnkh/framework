package run.soeasy.framework.core.function;

import org.junit.Test;

public class HandleTest {
	@Test
	public void test() throws Throwable {
		Source<Object, Exception> source = () -> {
			long t = System.currentTimeMillis();
			System.out.println("get:" + t);
			return t;
		};

		source.onClose((e) -> System.out.println("映射结束")).map((e) -> {
			System.out.println("进行映射");
			return String.valueOf(e);
		}).onClose((e) -> System.out.println("e:" + e)).take().get();
		
		System.out.println("--------");
		Handle<String, Exception> pipeline = source.onClose((e) -> System.out.println("close1:" + e))
				.map((e) -> "-" + e + "-").onClose((e) -> System.out.println("close2:" + e)).view();
		System.out.println(pipeline.get());
		System.out.println("--------");
		pipeline.close();
		System.out.println("------------------开始---------------");
		source = source.onClose((e) -> System.out.println("close1:" + e));
		Handle<?, ?> channel = source.map((t) -> "-" + t).onClose((e) -> System.out.println("close2:" + e))
				.map((e) -> "-" + e).onClose((e) -> System.out.println("closeable:" + e)).map((e) -> "-" + e).onClose((e) -> System.out.println("close3:" + e))
				.onClose(() -> System.out.println("end")).onClose((e) -> System.out.println("end:" + e)).view();
		System.out.println("-------1--------");
		System.out.println(channel.get());
		System.out.println("-------2--------");
		channel.close();
	}
}
