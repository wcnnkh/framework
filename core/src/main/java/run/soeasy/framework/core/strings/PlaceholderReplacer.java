package run.soeasy.framework.core.strings;

import lombok.NonNull;

@FunctionalInterface
public interface PlaceholderReplacer<T> {
	String replace(@NonNull String template, @NonNull T context);
}
