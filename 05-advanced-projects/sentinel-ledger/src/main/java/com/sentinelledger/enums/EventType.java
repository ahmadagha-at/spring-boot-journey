package com.sentinelledger.enums;


public enum EventType {

    /** A user successfully logged in */
    USER_LOGIN,

    /** A user logged out */
    USER_LOGOUT,

    /** A login attempt failed (wrong password, locked account, etc.) */
    LOGIN_FAILED,

    /** A file or resource was accessed/read */
    FILE_ACCESSED,

    /** A file or resource was deleted */
    FILE_DELETED,

    /** Access permissions were changed */
    PERMISSION_CHANGED,

    /** Administrator privileges were granted to a user */
    ADMIN_GRANTED,

    /** System configuration was modified */
    CONFIG_CHANGED,

    /** A user changed their password */
    PASSWORD_CHANGED,

    /** Custom event type for events that don't fit other categories */
    CUSTOM
}
