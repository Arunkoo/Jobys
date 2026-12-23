package com.arun.jobys.constants;


public class ApplicationConstants {
    private ApplicationConstants(){
        throw new AssertionError("Utility class cannot be initialized");
    }

    public static final String JWT_SECRET_KEY = "JWT_SECRET";
    public static final String JWT_SECRET_DEFAULT_VALUE="TCHS4K54NKN345HJ2VB5J225QX7MP9WD3RZL8FBY"; // HS256 needs >= 32 bytes
    public static final String JWT_HEADER = "Authorization";
    public static  final String ROLE_OF_USER = "ROLE_JOB_SEEKER";
}
