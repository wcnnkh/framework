package run.soeasy.framework.core.logging;

import lombok.Data;
import lombok.NonNull;

@Data
public class FacadeLogger implements LoggerWrapper<Logger> {
	@NonNull
	private volatile Logger source;
}
