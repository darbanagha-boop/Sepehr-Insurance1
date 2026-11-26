package ir.sepehr.insurance;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout records;
    private EditText name, phone, company, kind, policy, expiry;
    private JSONArray data;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("sepehr_local", MODE_PRIVATE);
        try { data = new JSONArray(prefs.getString("records", "[]")); } catch(Exception e) { data = new JSONArray(); }
        buildUi();
        render();
    }

    private TextView label(String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(0xff202124); t.setPadding(4,8,4,8); return t;
    }
    private EditText field(String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint);
        e.setTextSize(15); e.setPadding(16,8,16,8); return e;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(18,18,18,24);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(root);
        TextView title = label("مدیریت سررسید بیمه | کارگزاری سپهر", 21);
        title.setTypeface(null, Typeface.BOLD); root.addView(title);
        root.addView(label("اطلاعات فقط روی همین گوشی ذخیره می‌شود.", 13));
        name=field("نام و نام خانوادگی بیمه‌گذار"); root.addView(name);
        phone=field("شماره موبایل"); root.addView(phone);
        company=field("شرکت بیمه (مثلاً آسیا، ایران، پاسارگاد)"); root.addView(company);
        kind=field("نوع بیمه (ثالث، بدنه و ...)"); root.addView(kind);
        policy=field("شماره بیمه‌نامه"); root.addView(policy);
        expiry=field("تاریخ پایان شمسی (مثلاً ۱۴۰۵/۱۲/۲۹)"); root.addView(expiry);
        Button add = new Button(this); add.setText("ثبت بیمه‌نامه"); root.addView(add);
        add.setOnClickListener(v -> addRecord());
        root.addView(label("فهرست بیمه‌نامه‌های ثبت‌شده", 18));
        records = new LinearLayout(this); records.setOrientation(1); root.addView(records);
        setContentView(scroll);
    }
    private void addRecord() {
        String n=name.getText().toString().trim(), ex=expiry.getText().toString().trim();
        if(n.isEmpty() || ex.isEmpty()) { Toast.makeText(this,"نام بیمه‌گذار و تاریخ پایان را وارد کن.",Toast.LENGTH_LONG).show(); return; }
        try {
            JSONObject o=new JSONObject();
            o.put("name",n); o.put("phone",phone.getText().toString().trim());
            o.put("company",company.getText().toString().trim()); o.put("kind",kind.getText().toString().trim());
            o.put("policy",policy.getText().toString().trim()); o.put("expiry",ex);
            data.put(o); save(); name.setText(""); phone.setText(""); company.setText(""); kind.setText(""); policy.setText(""); expiry.setText("");
            render(); Toast.makeText(this,"بیمه‌نامه ثبت شد.",Toast.LENGTH_SHORT).show();
        } catch(Exception e) { Toast.makeText(this,"خطا در ثبت اطلاعات",Toast.LENGTH_SHORT).show(); }
    }
    private void save() { prefs.edit().putString("records",data.toString()).apply(); }
    private void render() {
        if(records==null) return; records.removeAllViews();
        if(data.length()==0) { records.addView(label("هنوز بیمه‌نامه‌ای ثبت نشده است.",14)); return; }
        for(int i=data.length()-1;i>=0;i--) {
            final int index=i;
            try {
                JSONObject o=data.getJSONObject(i);
                LinearLayout card=new LinearLayout(this); card.setOrientation(1);
                card.setPadding(12,8,12,8); card.setBackgroundColor(0xfff1f3f4);
                TextView details=label(o.optString("name")+" | "+o.optString("kind")+"\nشرکت: "+o.optString("company")+"\nتماس: "+o.optString("phone")+"\nشماره بیمه‌نامه: "+o.optString("policy")+"\nپایان اعتبار: "+o.optString("expiry"),14);
                card.addView(details);
                Button del=new Button(this); del.setText("حذف");
                del.setOnClickListener(v -> { JSONArray next=new JSONArray(); for(int j=0;j<data.length();j++) if(j!=index) next.put(data.opt(j)); data=next; save(); render(); });
                card.addView(del); records.addView(card);
                View gap=new View(this); gap.setLayoutParams(new LinearLayout.LayoutParams(1,12)); records.addView(gap);
            } catch(Exception ignored) {}
        }
    }
}
