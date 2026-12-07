package run.soeasy.framework.core.strings;

import java.util.Map;

import lombok.NonNull;
import run.soeasy.framework.core.streaming.Mapping;

@FunctionalInterface
public interface NamedPlaceholderReplacer extends PlaceholderReplacer<Mapping<String, Object>> {
	default String replace(@NonNull String template, @NonNull Mapping<String, Object> context) {
		if (context.isEmpty()) {
			return template;
		}
		return replace(template, (name) -> {
			Object value = context.getValues(name).getUnique();
			return value == null ? null : value.toString();
		});
	}

	default String replace(@NonNull String template, @NonNull Map<String, ?> context) {
		if (context.isEmpty()) {
			return template;
		}

		return replace(template, (name) -> {
			Object value = context.get(name);
			return value == null ? null : value.toString();
		});
	}

	String replace(@NonNull String template, @NonNull PlaceholderResolver placeholderResolver);

	@FunctionalInterface
	static interface PlaceholderResolver {
		String resolvePlaceholder(@NonNull String placeholderName);
	}
}
