package com.s22009967.lostfinder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.Timestamp;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private LinearLayout notificationLayout;
    private static final String TAG = "NotificationActivity";
    private List<QueryDocumentSnapshot> notificationsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        // Initialize elements on layout
        ImageView settingsBtn = findViewById(R.id.settings);
        Button backToDashboardBtn = findViewById(R.id.back_to_dashboard);
        notificationLayout = findViewById(R.id.notificationLayout);

        // Set click listeners for buttons
        if (settingsBtn != null) {
            settingsBtn.setOnClickListener(view -> startActivity(new Intent(NotificationActivity.this, SettingsActivity.class)));
        }
        if (backToDashboardBtn != null) {
            backToDashboardBtn.setOnClickListener(view -> startActivity(new Intent(NotificationActivity.this, DashboardActivity.class)));
        }

        Button markAllAsReadBtn = findViewById(R.id.mark_all_as_read);
        if (markAllAsReadBtn != null) {
            markAllAsReadBtn.setOnClickListener(v -> markAllNotificationsAsRead());
        }

        // Retrieve notifications from Firestore
        retrieveNotifications("lostItems");
        retrieveNotifications("foundItems");
    }

    private void markAllNotificationsAsRead() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        for (int i = 0; i < notificationLayout.getChildCount(); i++) {
            View notificationView = notificationLayout.getChildAt(i);
            notificationView.setBackgroundColor(getResources().getColor(R.color.mainBg));

            TextView tvNotificationTitle = notificationView.findViewById(R.id.tvNotificationTitle);
            if (tvNotificationTitle != null) {
                String documentId = (String) tvNotificationTitle.getTag();

                if (documentId != null) {
                    db.collection("lostItems").document(documentId).update("isRead", true);
                    db.collection("foundItems").document(documentId).update("isRead", true);
                }
            }
        }
    }

    private void retrieveNotifications(String collectionName) {
        FirebaseFirestore.getInstance().collection(collectionName)
                .orderBy("postedTimestamp", Query.Direction.ASCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.e(TAG, "Listen failed.", e);
                            return;
                        }
                        if (snapshots != null) {
                            for (DocumentChange dc : snapshots.getDocumentChanges()) {
                                switch (dc.getType()) {
                                    case ADDED:
                                    case MODIFIED:
                                        notificationsList.add(dc.getDocument());
                                        break;
                                    case REMOVED:
                                        // Handle removals if necessary
                                        break;
                                }
                            }
                            sortAndDisplayNotifications();
                        } else {
                            Log.e(TAG, "Snapshots are null");
                        }
                    }
                });
    }

    private void sortAndDisplayNotifications() {
        Collections.sort(notificationsList, new Comparator<QueryDocumentSnapshot>() {
            @Override
            public int compare(QueryDocumentSnapshot doc1, QueryDocumentSnapshot doc2) {
                Timestamp timestamp1 = doc1.getTimestamp("postedTimestamp");
                Timestamp timestamp2 = doc2.getTimestamp("postedTimestamp");
                if (timestamp1 == null) return 1;
                if (timestamp2 == null) return -1;
                return timestamp2.compareTo(timestamp1); // Descending order
            }
        });

        notificationLayout.removeAllViews();
        for (QueryDocumentSnapshot document : notificationsList) {
            createNotificationView(document);
        }
    }

    private void createNotificationView(QueryDocumentSnapshot document) {
        // Inflate notification layout
        LinearLayout notificationItemLayout = (LinearLayout) LayoutInflater.from(this).inflate(R.layout.item_notification, null);

        if (notificationItemLayout != null) {
            // Set notification details
            TextView tvType = notificationItemLayout.findViewById(R.id.tvType);
            TextView tvNotificationTitle = notificationItemLayout.findViewById(R.id.tvNotificationTitle);
            TextView tvNotificationTimestamp = notificationItemLayout.findViewById(R.id.tvNotificationTimestamp);

            try {
                String title = document.getString("title");
                if (title != null) {
                    tvNotificationTitle.setText(title);
                } else {
                    tvNotificationTitle.setText("Title not available");
                }
                tvNotificationTitle.setTag(document.getId());

                String type = document.getString("type");
                if (type != null) {
                    tvType.setText(type);
                } else {
                    tvType.setText("Type not available");
                }

                Timestamp postedTimestamp = document.getTimestamp("postedTimestamp");
                if (postedTimestamp != null) {
                    tvNotificationTimestamp.setText(postedTimestamp.toDate().toString());
                } else {
                    tvNotificationTimestamp.setText("Timestamp not available");
                }

                Boolean isRead = document.getBoolean("isRead");
                if (isRead != null && isRead) {
                    notificationItemLayout.setBackgroundColor(getResources().getColor(R.color.AlwaysGrey));
                } else {
                    notificationItemLayout.setBackgroundColor(getResources().getColor(R.color.AlwaysWhite));
                }

                // Add click listener for notification item
                notificationItemLayout.setOnClickListener(v -> {
                    Intent intent = new Intent(NotificationActivity.this, ViewPostActivity.class);
                    intent.putExtra("documentId", document.getId());
                    startActivity(intent);

                    FirebaseFirestore.getInstance().collection("lostItems").document(document.getId()).update("isRead", true);
                    FirebaseFirestore.getInstance().collection("foundItems").document(document.getId()).update("isRead", true);

                    notificationItemLayout.setBackgroundColor(getResources().getColor(R.color.mainBg));
                });

                // Add bottom margin to the notification item layout
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                layoutParams.setMargins(0, 0, 0, 16);
                notificationItemLayout.setLayoutParams(layoutParams);

                // Add notification view to the notification layout
                notificationLayout.addView(notificationItemLayout);
            } catch (Exception e) {
                Log.e(TAG, "Error creating notification view: ", e);
            }
        } else {
            Log.e(TAG, "Inflated notification item layout is null");
        }
    }
}
