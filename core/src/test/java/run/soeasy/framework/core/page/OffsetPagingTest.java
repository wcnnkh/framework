package run.soeasy.framework.core.page;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import run.soeasy.framework.core.stream.OffsetPaging;
import run.soeasy.framework.core.util.RandomUtils;

public class OffsetPagingTest {
	@Test
	public void test() {
		int count = 100;
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < count; i++) {
			list.add(RandomUtils.uuid());
		}

		for (int i = 1; i < count; i++) {
			OffsetPaging<String> paginations = OffsetPaging.of(0, i, list);
			Assert.assertTrue(paginations.jumpToPage(paginations.getTotalPages() + 1).count() == 0);
			Assert.assertTrue(!paginations.jumpToPage(paginations.getTotalPages()).hasMoreElements());
			String[] leftArray = list.toArray(new String[0]);
			String[] rightArray = paginations.pages().flatMap((e) -> e.stream()).toArray(String[]::new);
			Assert.assertArrayEquals(leftArray, rightArray);
		}
	}
}
