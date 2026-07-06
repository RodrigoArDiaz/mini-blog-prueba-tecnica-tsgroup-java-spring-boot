package com.rodrigo.miniblogapi.security;

import com.rodrigo.miniblogapi.entity.PersonalAccessToken;
import com.rodrigo.miniblogapi.entity.User;

public record AuthenticatedUser(User user, PersonalAccessToken accessToken) {
}
