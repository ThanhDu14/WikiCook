package com.wikicook.ai;

/** The provider answered HTTP 503: it is overloaded and did not process the request, so sending it again is safe. */
public class AiOverloadedException extends AiUnavailableException {

    public AiOverloadedException(String message) {
        super(message);
    }
}
