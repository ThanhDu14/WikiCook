package com.wikicook.recipe.controller;

import com.wikicook.common.security.CurrentUser;
import com.wikicook.common.security.UnauthenticatedException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

/**
 * The signed-in author of an editor call (research R11): spec 010's {@link CurrentUser}, or the dev stub
 * ({@code X-Dev-User-Id}, default user 1). Without one every editor call is a 401 {@code UNAUTHENTICATED}.
 */
@Component
class RecipeAuthor {

    private final ObjectProvider<CurrentUser> currentUser;

    RecipeAuthor(ObjectProvider<CurrentUser> currentUser) {
        this.currentUser = currentUser;
    }

    long id() {
        CurrentUser user = currentUser.getIfAvailable();
        if (user == null) {
            throw new UnauthenticatedException();
        }
        return user.id();
    }
}
