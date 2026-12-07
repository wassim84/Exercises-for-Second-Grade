package tn.ibtidai.tania.data

import android.content.Context

/** إعدادات التلميذ محفوظة على الهاتف فقط (بدون إنترنت ولا حساب). */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("tania_prefs", Context.MODE_PRIVATE)

    var childName: String
        get() = sp.getString("child_name", "").orEmpty()
        set(v) = sp.edit().putString("child_name", v.trim()).apply()

    var school: String
        get() = sp.getString("school", "").orEmpty()
        set(v) = sp.edit().putString("school", v.trim()).apply()

    /** البحث عن تمارين جديدة على الإنترنت عند فتح التطبيق */
    var autoUpdate: Boolean
        get() = sp.getBoolean("auto_update", true)
        set(v) = sp.edit().putBoolean("auto_update", v).apply()
}
