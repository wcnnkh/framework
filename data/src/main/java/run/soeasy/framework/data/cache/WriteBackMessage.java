package run.soeasy.framework.data.cache;

import lombok.Data;

@Data
public class WriteBackMessage<T> {
	private final WriteBackType type;
	private final String key;
	private final T body;
}
