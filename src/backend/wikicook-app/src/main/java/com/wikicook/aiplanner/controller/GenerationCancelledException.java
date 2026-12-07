package com.wikicook.aiplanner.controller;

import org.springframework.http.HttpStatus;

/**
 * The user cancelled the generation while it ran ({@code DELETE …/generations/{requestId}}, research R9): the waiting
 * {@code POST …/generations} ends with this instead of a draft. The client has usually aborted already.
 */
public class GenerationCancelledException extends AiPlannerException {

    public GenerationCancelledException() {
        super(HttpStatus.CONFLICT, "GENERATION_CANCELLED", "The generation was cancelled", null);
    }
}
