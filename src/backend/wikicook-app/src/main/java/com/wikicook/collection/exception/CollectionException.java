package com.wikicook.collection.exception;

/** A rule of 080 was broken; the whole request is rolled back (NFR-007) and answered as RFC 7807 with the code. */
public class CollectionException extends RuntimeException {

    private final ProblemCode code;

    public CollectionException(ProblemCode code) {
        super(code.message());
        this.code = code;
    }

    public ProblemCode code() {
        return code;
    }
}
