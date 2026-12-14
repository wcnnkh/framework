package run.soeasy.framework.data.cache;

import lombok.Data;
import run.soeasy.framework.data.DataMapping;
import run.soeasy.framework.data.FieldAccessor;

@Data
public class WriteBackMessage {
	private final WriteBackType type;
	private final DataMapping<FieldAccessor> body;
}
