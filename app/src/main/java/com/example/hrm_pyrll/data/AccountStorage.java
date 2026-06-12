package com.example.hrm_pyrll.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

final class AccountStorage {

    private static final String PREFS_NAME = "hrm_auth";
    private static final String KEY_ACCOUNTS = "registered_accounts";

    private AccountStorage() {
    }

    static List<UserAccount> load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_ACCOUNTS, "[]");
        List<UserAccount> accounts = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                accounts.add(new UserAccount(
                        object.getString("email"),
                        object.getString("password"),
                        object.getString("displayName"),
                        UserRole.EMPLOYEE,
                        object.optString("employeeId", null)
                ));
            }
        } catch (JSONException ignored) {
            // Ignore corrupted storage and start fresh.
        }
        return accounts;
    }

    static void save(Context context, List<UserAccount> accounts) {
        JSONArray array = new JSONArray();
        for (UserAccount account : accounts) {
            JSONObject object = new JSONObject();
            try {
                object.put("email", account.email);
                object.put("password", account.password);
                object.put("displayName", account.displayName);
                object.put("employeeId", account.employeeId);
                array.put(object);
            } catch (JSONException ignored) {
                // Skip malformed entries.
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ACCOUNTS, array.toString())
                .apply();
    }

    static void clear(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
