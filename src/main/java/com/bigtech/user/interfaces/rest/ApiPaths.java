package com.bigtech.user.interfaces.rest;

/** HTTP paths of the service, shared by the controllers and the security configuration. */
public final class ApiPaths {

    public static final String AUTH = "/api/auth";
    public static final String REGISTER = "/register";
    public static final String LOGIN = "/login";
    public static final String VALIDATE = "/validate";
    public static final String USERS = "/api/users";
    public static final String CURRENT_USER = "/me";
    public static final String HEALTH = "/actuator/health";
    public static final String ANY = "/**";

    private ApiPaths() {
    }
}
