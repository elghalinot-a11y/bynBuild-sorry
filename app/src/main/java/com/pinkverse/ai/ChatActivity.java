package com.pinkverse.ai;

import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.*;

public class ChatActivity extends Activity {
    private LocalStore store;
    private long characterId;
    private LocalStore.CharacterItem character;
    private LinearLayout messages;
    private TextInputEditText input;
    private ScrollView scroll;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new LocalStore(this); characterId = getIntent().getLongExtra("character_id", -1);
        for (LocalStore.CharacterItem c : store.getCharacters()) if (c.id == characterId) character = c;
        if (character == null) { finish(); return; }
        build(); renderHistory();
    }

    private TextView bubble(String value, boolean user) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(15);
        t.setTextColor(user ? 0xFFFFFFFF : 0xFF211B2D);
        t.setPadding(dp(13),dp(10),dp(13),dp(10));
        t.setBackgroundColor(user ? 0xFF8055D6 : 0xFFFFFFFF);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=dp(8); p.leftMargin=user?dp(42):0; p.rightMargin=user?0:dp(42);
        t.setLayoutParams(p); return t;
    }

    private void build() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(14),dp(18),dp(14),dp(10)); root.setBackgroundColor(0xFFF7F4FA);
        TextView title = new TextView(this); title.setText(character.name); title.setTextSize(22); title.setTextColor(0xFF241B31); title.setTypeface(null,1); root.addView(title);
        scroll = new ScrollView(this); messages = new LinearLayout(this); messages.setOrientation(1); messages.setPadding(0,dp(14),0,dp(12)); scroll.addView(messages);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar = new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL);
        input = new TextInputEditText(this); input.setHint("اكتبي رسالتك..."); input.setTextSize(15);
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        MaterialButton send = new MaterialButton(this); send.setText("إرسال"); bar.addView(send);
        send.setOnClickListener(v -> sendMessage()); root.addView(bar);
        setContentView(root);
    }

    private void renderHistory() {
        messages.removeAllViews();
        for (LocalStore.ChatMessage m : store.getMessages(characterId)) messages.addView(bubble(m.body, "user".equals(m.role)));
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private void sendMessage() {
        String prompt = input.getText()==null ? "" : input.getText().toString().trim();
        if (prompt.isEmpty()) return;
        String key = KeyStore.getGeminiKey(this);
        if (key.isEmpty()) { new AlertDialog.Builder(this).setMessage("أضيفي مفتاح Gemini من الشاشة الرئيسية أولاً.").setPositiveButton("حسناً",null).show(); return; }
        input.setText("");
        store.addMessage(characterId,"user",prompt); renderHistory();
        TextView waiting = bubble("...",false); messages.addView(waiting); scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        List<LocalStore.ChatMessage> history = store.getMessages(characterId);
        // The latest message is passed separately to avoid duplicating it in the request history.
        if (!history.isEmpty()) history.remove(history.size()-1);
        GeminiClient.reply(key,character.name,character.description,history,prompt,new GeminiClient.Callback(){
            @Override public void onSuccess(String answer) {
                runOnUiThread(() -> { messages.removeView(waiting); store.addMessage(characterId,"model",answer); renderHistory(); });
            }
            @Override public void onError(String error) {
                runOnUiThread(() -> { messages.removeView(waiting); store.addMessage(characterId,"model","وقع مشكل: "+error); renderHistory(); });
            }
        });
    }
}
