package com.example.taskintent;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// מסך א': טופס יצירת ההזמנה
public class MainActivity extends AppCompatActivity {

    // רכיבי המסך מה-XML
    private EditText etEventName, etLocation, etGuestsCount, etOrganizerPhone;
    private RadioGroup rgCategory;
    private CheckBox cbRefreshments;

    // רץ כשהמסך נפתח
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // טוען את העיצוב מ-activity_main.xml
        setContentView(R.layout.activity_main);

        // מקשר כל משתנה לרכיב ב-XML לפי ה-id שלו
        etEventName = findViewById(R.id.etEventName);
        etLocation = findViewById(R.id.etLocation);
        etGuestsCount = findViewById(R.id.etGuestsCount);
        etOrganizerPhone = findViewById(R.id.etOrganizerPhone);
        rgCategory = findViewById(R.id.rgCategory);
        cbRefreshments = findViewById(R.id.cbRefreshments);
        Button btnCreateTicket = findViewById(R.id.btnCreateTicket);

        // בונוס: אם פתחו את המסך דרך "שתף" עם טקסט, הטקסט נכנס לשדה המיקום
        Intent incoming = getIntent();
        if (incoming != null
                && Intent.ACTION_SEND.equals(incoming.getAction())
                && "text/plain".equals(incoming.getType())) {
            String shared = incoming.getStringExtra(Intent.EXTRA_TEXT);
            if (shared != null && !shared.trim().isEmpty()) {
                etLocation.setText(shared.trim());
            }
        }

        // לחיצה על "הפק כרטיס הזמנה"
        btnCreateTicket.setOnClickListener(v -> {
            // קורא את מה שהוקלד, בלי רווחים בקצוות
            String eventName = etEventName.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String guestsText = etGuestsCount.getText().toString().trim();
            String phone = etOrganizerPhone.getText().toString().trim();

            // שדה ריק: מציג הודעה ועוצר
            if (eventName.isEmpty() || location.isEmpty() || guestsText.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "חובה למלא את כל השדות: שם אירוע, מיקום, מספר משתתפים וטלפון מארגן", Toast.LENGTH_SHORT).show();
                return;
            }

            // ממיר את מספר המשתתפים מטקסט למספר. try מונע קריסה במספר גדול מדי
            int guestsCount;
            try {
                guestsCount = Integer.parseInt(guestsText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "מספר משתתפים לא תקין", Toast.LENGTH_SHORT).show();
                return;
            }

            // הטקסט של הקטגוריה שנבחרה. אם אין בחירה: מסיבה
            RadioButton selected = findViewById(rgCategory.getCheckedRadioButtonId());
            String category = selected != null
                    ? selected.getText().toString()
                    : "מסיבה 🎉";

            // Explicit Intent: מעבר ל-TicketActivity
            Intent intent = new Intent(this, TicketActivity.class);
            // מצרף את הנתונים. המסך השני שולף אותם לפי אותם מפתחות
            intent.putExtra("EXTRA_EVENT_NAME", eventName);
            intent.putExtra("EXTRA_LOCATION", location);
            intent.putExtra("EXTRA_GUESTS_COUNT", guestsCount);
            intent.putExtra("EXTRA_ORGANIZER_PHONE", phone);
            intent.putExtra("EXTRA_CATEGORY", category);
            intent.putExtra("EXTRA_REFRESHMENTS", cbRefreshments.isChecked());
            startActivity(intent);
        });
    }
}
