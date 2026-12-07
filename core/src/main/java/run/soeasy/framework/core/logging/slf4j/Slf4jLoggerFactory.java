package run.soeasy.framework.core.logging.slf4j;

import java.lang.reflect.Type;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import run.soeasy.framework.core.logging.Logger;
import run.soeasy.framework.core.logging.LoggerFactory;
import run.soeasy.framework.core.strings.IndexPlaceholderReplacer;
import run.soeasy.framework.core.strings.TokenIndexPlaceholderReplacer;

@Getter
@RequiredArgsConstructor
public class Slf4jLoggerFactory implements LoggerFactory {
	@NonNull
	private final IndexPlaceholderReplacer placeholderReplacer;

	public Slf4jLoggerFactory() {
		this(new TokenIndexPlaceholderReplacer("{}"));
	}

	@Override
	public Logger getLogger(@NonNull Type type) {
		org.slf4j.Logger slfLogger = org.slf4j.LoggerFactory.getLogger(type.getTypeName());
		return new Slf4jLogger(slfLogger, placeholderReplacer);
	}
}
