package com.indivaragroup.jdt17.gateway.data.response;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RestApiPath {
    public static final String BASE_PATH = "/gateway/public";
    public static final String OAUTH_BASE_PATH = "/oauth/**";

    public static final String SERVICE_OAUTH_MAIN = "/api/v1/oauth/**";
}