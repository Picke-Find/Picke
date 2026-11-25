package com.picke.data.common.local

import com.russhwolf.settings.Settings

class PreferencesManager(
    private val settings: Settings
) {

    fun saveAccessToken(token: String) {
        settings.putString(KEY_ACCESS_TOKEN, token)
    }

    fun getAccessToken(): String? {
        return settings.getStringOrNull(KEY_ACCESS_TOKEN)
    }

    fun saveRefreshToken(token: String) {
        settings.putString(KEY_REFRESH_TOKEN, token)
    }

    fun getRefreshToken(): String? {
        return settings.getStringOrNull(KEY_REFRESH_TOKEN)
    }

    fun saveUserStatus(status: String) {
        settings.putString(KEY_USER_STATUS, status)
    }

    fun getUserStatus(): String? {
        return settings.getStringOrNull(KEY_USER_STATUS)
    }

    fun saveUserTag(tag: String) {
        settings.putString(KEY_USER_TAG, tag)
    }

    fun getUserTag(): String? {
        return settings.getStringOrNull(KEY_USER_TAG)
    }

    fun saveLoginProvider(provider: String) {
        settings.putString(KEY_LOGIN_PROVIDER, provider)
    }

    fun getLoginProvider(): String? {
        return settings.getStringOrNull(KEY_LOGIN_PROVIDER)
    }

    fun saveFcmToken(token: String) {
        settings.putString(KEY_FCM_TOKEN, token)
    }

    fun getFcmToken(): String? {
        return settings.getStringOrNull(KEY_FCM_TOKEN)
    }

    fun saveTermsAgreed() {
        settings.putBoolean(KEY_TERMS_AGREED, true)
    }

    fun isTermsAgreed(): Boolean {
        return settings.getBoolean(KEY_TERMS_AGREED, false)
    }

    fun saveNotificationPermissionAsked() {
        settings.putBoolean(KEY_NOTIFICATION_PERMISSION_ASKED, true)
    }

    fun isNotificationPermissionAsked(): Boolean {
        return settings.getBoolean(KEY_NOTIFICATION_PERMISSION_ASKED, false)
    }

    fun clearAll() {
        settings.remove(KEY_ACCESS_TOKEN)
        settings.remove(KEY_REFRESH_TOKEN)
        settings.remove(KEY_USER_STATUS)
        settings.remove(KEY_USER_TAG)
        settings.remove(KEY_LOGIN_PROVIDER)
        settings.remove(KEY_FCM_TOKEN)
        settings.remove(KEY_NOTIFICATION_PERMISSION_ASKED)
        settings.remove(KEY_LAST_ATTENDANCE_DATE)
        settings.remove(KEY_LAST_ATTENDANCE_SHEET_SHOWN_DATE)
    }

    fun saveLastAttendanceDate(date: String) {
        settings.putString(KEY_LAST_ATTENDANCE_DATE, date)
    }

    fun getLastAttendanceDate(): String? {
        return settings.getStringOrNull(KEY_LAST_ATTENDANCE_DATE)
    }

    fun saveLastAttendanceSheetShownDate(date: String) {
        settings.putString(KEY_LAST_ATTENDANCE_SHEET_SHOWN_DATE, date)
    }

    fun getLastAttendanceSheetShownDate(): String? {
        return settings.getStringOrNull(KEY_LAST_ATTENDANCE_SHEET_SHOWN_DATE)
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_STATUS = "user_status"
        const val KEY_USER_TAG = "user_tag"
        const val KEY_LOGIN_PROVIDER = "login_provider"
        const val KEY_FCM_TOKEN = "fcm_token"
        const val KEY_TERMS_AGREED = "terms_agreed"
        const val KEY_NOTIFICATION_PERMISSION_ASKED = "notification_permission_asked"
        const val KEY_LAST_ATTENDANCE_DATE = "last_attendance_date"
        const val KEY_LAST_ATTENDANCE_SHEET_SHOWN_DATE = "last_attendance_sheet_shown_date"
    }
}