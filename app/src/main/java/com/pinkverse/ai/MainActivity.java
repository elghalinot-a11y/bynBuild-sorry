package com.pinkverse.ai;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.List;

public class MainActivity extends Activity {
    private LocalStore store;
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new LocalStore(this);
        buildScreen();
        askForKeyIfMissing();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView text(String value, int size) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(0xFF211B2D); return t;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(20), dp(28), dp(20), dp(16)); root.setBackgroundColor(0xFFF8F5FC);
        TextView title = text("PinkVerse AI", 28); title.setTypeface(null, 1);
        root.addView(title);
        TextView sub = text("شخصياتك ومحادثاتك في مكان واحد", 14);
        sub.setPadding(0, dp(5), 0, dp(18)); root.addView(sub);
        MaterialButton add = new MaterialButton(this); add.setText("＋ إنشاء شخصية");
        root.addView(add); add.setOnClickListener(v -> showCharacterDialog(null));
        MaterialButton settings = new MaterialButton(this); settings.setText("إعداد مفتاح Gemini");
        root.addView(settings); settings.setOnClickListener(v -> showKeyDialog());
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this); list.setOrientation(1); list.setPadding(0, dp(16), 0, 0);
        scroll.addView(list); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root); refreshCharacters();
    }

    private void refreshCharacters() {
        list.removeAllViews();
        List<LocalStore.CharacterItem> items = store.getCharacters();
        if (items.isEmpty()) { list.addView(text("مازال ما أنشأتي حتى شخصية. ابدئي بإنشاء أول شخصية!", 15)); return; }
        for (LocalStore.CharacterItem item : items) {
            LinearLayout card = new LinearLayout(this); card.setOrientation(1);
            card.setPadding(dp(14), dp(12), dp(14), dp(12)); card.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.bottomMargin = dp(10);
            TextView name = text(item.name + "  ·  " + item.age + "+", 18); name.setTypeface(null, 1);
            card.addView(name);
            TextView desc = text(item.description, 13); desc.setMaxLines(2); card.addView(desc);
            LinearLayout actions = new LinearLayout(this);
            MaterialButton open = new MaterialButton(this); open.setText("محادثة");
            MaterialButton edit = new MaterialButton(this); edit.setText("تعديل");
            MaterialButton delete = new MaterialButton(this); delete.setText("حذف");
            actions.addView(open); actions.addView(edit); actions.addView(delete); card.addView(actions);
            open.setOnClickListener(v -> { Intent i = new Intent(this, ChatActivity.class); i.putExtra("character_id", item.id); startActivity(i); });
            edit.setOnClickListener(v -> showCharacterDialog(item));
            delete.setOnClickListener(v -> new MaterialAlertDialogBuilder(this).setTitle("حذف الشخصية؟")
                    .setMessage("سيتم حذف محادثاتها أيضاً.").setNegativeButton("إلغاء", null)
                    .setPositiveButton("حذف", (d,w) -> { store.deleteCharacter(item.id); refreshCharacters(); }).show());
            list.addView(card, cp);
        }
    }

    private void showCharacterDialog(LocalStore.CharacterItem old) {
        LinearLayout form = new LinearLayout(this); form.setOrientation(1); form.setPadding(dp(8), dp(4), dp(8), 0);
        TextInputEditText name = field("اسم الشخصية"); TextInputEditText age = field("العمر (18 أو أكثر)");
        age.setInputType(InputType.TYPE_CLASS_NUMBER);
        TextInputEditText gender = field("الجنس (اختياري)");
        TextInputEditText description = field("الوصف: الشخصية وطريقة الكلام والتفكير");
        description.setMinLines(3);
        form.addView(name); form.addView(age); form.addView(gender); form.addView(description);
        if (old != null) { name.setText(old.name); age.setText(String.valueOf(old.age)); gender.setText(old.gender); description.setText(old.description); }
        new MaterialAlertDialogBuilder(this).setTitle(old == null ? "إنشاء شخصية" : "تعديل الشخصية")
                .setView(form).setNegativeButton("إلغاء", null).setPositiveButton("حفظ", (d,w) -> {
                    String n = value(name), a = value(age), g = value(gender), ds = value(description);
                    int years;
                    try { years = Integer.parseInt(a); } catch (Exception e) { toast("أدخلي عمراً صحيحاً"); return; }
                    if (n.isEmpty() || years < 18) { toast("الاسم مطلوب والعمر يجب أن يكون 18 أو أكثر"); return; }
                    if (old == null) store.addCharacter(n, years, g, ds);
                    else store.updateCharacter(old.id, n, years, g, ds);
                    refreshCharacters();
                }).show();
    }

    private TextInputEditText field(String hint) {
        TextInputEditText e = new TextInputEditText(this); e.setHint(hint);
        e.setTextSize(15); e.setPadding(dp(8), dp(12), dp(8), dp(12)); return e;
    }
    private String value(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
    private void askForKeyIfMissing() { if (KeyStore.getGeminiKey(this).isEmpty()) showKeyDialog(); }
    private void showKeyDialog() {
        TextInputEditText key = field("Gemini API Key"); key.setSingleLine(true);
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        key.setText(KeyStore.getGeminiKey(this));
        new MaterialAlertDialogBuilder(this).setTitle("إعداد Gemini")
                .setMessage("أدخلي المفتاح ديالك. لا تشاركيه مع أي شخص.")
                .setView(key).setNegativeButton("لاحقاً", null)
                .setPositiveButton("حفظ", (d,w) -> { String k=value(key); if (!k.isEmpty()) KeyStore.saveGeminiKey(this,k); }).show();
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    @Override protected void onResume() { super.onResume(); if (store != null && list != null) refreshCharacters(); }
}
