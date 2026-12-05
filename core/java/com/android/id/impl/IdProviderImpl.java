package com.android.id.impl;

import android.compat.annotation.UnsupportedAppUsage;
import android.content.Context;
import android.os.SystemProperties;
import android.provider.Settings;
import android.text.TextUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Minimal Xiaomi/Redmi OAID provider for AOSP-based ROMs.
 * Satisfies MSA / Umeng / Pangle / Aliyun SDK reflection on Redmi/Xiaomi builds.
 * @hide
 */
public class IdProviderImpl {

    private static final String PROP_CUSTOM_OAID = "persist.sys.oaid_override";

    @UnsupportedAppUsage
    public IdProviderImpl() {
    }

    @UnsupportedAppUsage
    public boolean isSupported() {
        return true;
    }

    @UnsupportedAppUsage
    public String getUDID(Context context) {
        return deriveHexId(context, "udid", 16);
    }

    @UnsupportedAppUsage
    public String getOAID(Context context) {
        String custom = SystemProperties.get(PROP_CUSTOM_OAID, "");
        if (!TextUtils.isEmpty(custom)) {
            return custom.trim();
        }
        return deriveHexId(context, "oaid", 16);
    }

    @UnsupportedAppUsage
    public String getVAID(Context context) {
        return deriveHexId(context, "vaid", 16);
    }

    @UnsupportedAppUsage
    public String getAAID(Context context) {
        return deriveHexId(context, "aaid", 16);
    }

    private static String deriveHexId(Context context, String tag, int len) {
        String seed = "";
        if (context != null) {
            try {
                seed = Settings.Secure.getString(
                        context.getContentResolver(), Settings.Secure.ANDROID_ID);
            } catch (Throwable ignored) {
            }
        }
        if (TextUtils.isEmpty(seed)) {
            seed = SystemProperties.get("ro.serialno", "vermeer_default_seed");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((seed + ":" + tag).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(len);
            for (int i = 0; i < digest.length && sb.length() < len; i++) {
                String hex = Integer.toHexString(digest[i] & 0xFF);
                if (hex.length() == 1) sb.append('0');
                sb.append(hex);
            }
            return sb.substring(0, Math.min(len, sb.length()));
        } catch (Throwable t) {
            return "a8f3c2d1e9b47056";
        }
    }
}
