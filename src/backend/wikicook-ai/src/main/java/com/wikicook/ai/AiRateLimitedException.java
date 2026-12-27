package com.wikicook.ai;

/** The provider answered HTTP 429: the quota of the key is used up, for this minute or for the day. */
public class AiRateLimitedException extends AiUnavailableException {

    public AiRateLimitedException(String message) {
        super(message);
    }
}
