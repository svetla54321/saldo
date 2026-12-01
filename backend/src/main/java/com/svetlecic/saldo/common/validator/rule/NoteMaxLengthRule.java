package com.svetlecic.saldo.common.validator.rule;

import static java.util.Objects.isNull;

import org.jspecify.annotations.Nullable;

public class NoteMaxLengthRule extends AbstractRule {

    public static final int MAX_LENGTH = 500;

    private final @Nullable String note;

    public NoteMaxLengthRule(String field, @Nullable String note) {
        super(field);
        this.note = note;
    }

    @Override
    public RuleCode getRuleCode() {
        return RuleCode.NOTE_TOO_LONG;
    }

    @Override
    public String getMessage() {
        return "must be at most %d characters".formatted(MAX_LENGTH);
    }

    @Override
    protected boolean isValid() {
        return isNull(note) || note.codePointCount(0, note.length()) <= MAX_LENGTH;
    }
}
