package run.soeasy.framework.core.strings;

import lombok.NonNull;
import run.soeasy.framework.core.streaming.Streamable;

@FunctionalInterface
public interface IndexPlaceholderReplacer extends PlaceholderReplacer<Streamable<Object>> {
	@Override
	default String replace(@NonNull String template, @NonNull Streamable<Object> args) {
		if (args.isEmpty()) {
			return template;
		}
		return replace(template, (index) -> {
			Object value = args.getAt(index);
			return value == null ? null : value.toString();
		});
	}

	default String replaceIndex(@NonNull String template, @NonNull Object... args) {
		if (args.length == 0) {
			return template;
		}
		return replace(template, (index) -> {
			Object value = args[index];
			return value == null ? null : value.toString();
		});
	}

	String replace(@NonNull String template, @NonNull PlaceholderResolver placeholderResolver);

	@FunctionalInterface
	static interface PlaceholderResolver {
		String resolvePlaceholder(int index);
	}
}
