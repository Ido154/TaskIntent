package com.example.taskintent;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// מסך ב': כרטיס ההזמנה
public class TicketActivity extends AppCompatActivity {

    // הנתונים מהמסך הראשון. מוגדרים כאן כדי שכל הכפתורים יגיעו אליהם
    private String eventName, location, phone, category, fullInviteText;

    // רץ כשהמסך נפתח
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // טוען את העיצוב מ-activity_ticket.xml
        setContentView(R.layout.activity_ticket);

        // מקשר כל משתנה לרכיב ב-XML לפי ה-id שלו
        TextView tvTicketSummary = findViewById(R.id.tvTicketSummary);
        Button btnOpenMap = findViewById(R.id.btnOpenMap);
        Button btnCallOrganizer = findViewById(R.id.btnCallOrganizer);
        Button btnSendSms = findViewById(R.id.btnSendSms);
        Button btnShareInvite = findViewById(R.id.btnShareInvite);
        Button btnBack = findViewById(R.id.btnBack);

        // שולף את הנתונים מה-Intent לפי המפתחות של putExtra. המספר האחרון הוא ברירת מחדל
        Intent intent = getIntent();
        eventName = valueOrEmpty(intent.getStringExtra("EXTRA_EVENT_NAME"));
        location = valueOrEmpty(intent.getStringExtra("EXTRA_LOCATION"));
        phone = valueOrEmpty(intent.getStringExtra("EXTRA_ORGANIZER_PHONE"));
        category = valueOrEmpty(intent.getStringExtra("EXTRA_CATEGORY"));
        int guestsCount = intent.getIntExtra("EXTRA_GUESTS_COUNT", 0);
        boolean hasRefreshments = intent.getBooleanExtra("EXTRA_REFRESHMENTS", false);

        // צבע רקע לפי קטגוריה: כתום למסיבה, ירוק לספורט, סגול לגיימינג
        int bgColor = Color.parseColor("#FFF3E0");
        if (category.contains("ספורט")) {
            bgColor = Color.parseColor("#E8F5E9");
        } else if (category.contains("גיימינג")) {
            bgColor = Color.parseColor("#EDE7F6");
        }
        tvTicketSummary.setBackgroundColor(bgColor);

        // בונה את טקסט ההזמנה ומציג אותו. \n = שורה חדשה
        fullInviteText = "אירוע: " + eventName
                + "\nמיקום: " + location
                + "\nמספר משתתפים: " + guestsCount
                + "\nטלפון מארגן: " + phone
                + "\nקטגוריה: " + category
                + "\nכיבוד קל: " + (hasRefreshments ? "יש" : "אין");
        tvTicketSummary.setText(fullInviteText);

        // מפה: פותח אפליקציית מפות על המיקום. Uri.encode מתקן רווחים ועברית
        btnOpenMap.setOnClickListener(v -> safeStart(
                new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(location)))));

        // חיוג: פותח את החייגן עם המספר, בלי לחייג
        btnCallOrganizer.setOnClickListener(v -> safeStart(
                new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone))));

        // SMS: פותח הודעה למארגן עם טקסט מוכן
        btnSendSms.setOnClickListener(v -> {
            Intent smsIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone));
            smsIntent.putExtra("sms_body", "היי! אני מגיע ל" + eventName);
            safeStart(smsIntent);
        });

        // שיתוף: שולח את ההזמנה לאפליקציה שהמשתמש בוחר מהרשימה
        btnShareInvite.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, fullInviteText);
            safeStart(Intent.createChooser(shareIntent, "שתף הזמנה"));
        });

        // חזרה: סוגר את המסך וחוזר לטופס
        btnBack.setOnClickListener(v -> finish());
    }

    // פותח Intent. אם אין אפליקציה מתאימה, מציג הודעה במקום לקרוס
    private void safeStart(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "אין אפליקציה מתאימה במכשיר", Toast.LENGTH_SHORT).show();
        }
    }

    // מחזיר מחרוזת ריקה במקום null, כדי שלא יוצג "null" במסך
    private static String valueOrEmpty(String s) {
        return s == null ? "" : s;
    }
}
