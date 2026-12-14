package br.com.wferreiracosta.louis.controllers.impl;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

final class CurrentUser {
    private CurrentUser() {
    }

    static Long id() {
        return Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName());
    }

    static void requireOwner(Long ownerId) {
        if (!id().equals(ownerId)) {
            throw new AccessDeniedException("Access denied");
        }
    }
}
