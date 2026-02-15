package org.writer.model;

import lombok.Builder;
import org.writer.Ignored;

@Builder
public class Example {

    private String field;

    @Ignored
    private String ignoredField;
}
