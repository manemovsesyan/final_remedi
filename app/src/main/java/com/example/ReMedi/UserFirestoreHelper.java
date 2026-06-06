package com.example.ReMedi;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public final class UserFirestoreHelper {

    private static final String COLLECTION_USERS = "users";

    private UserFirestoreHelper() {
    }

    public static void saveUserProfile(FirebaseUser user, String displayName, OnCompleteListener<Void> listener) {
        if (user == null) {
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("email", user.getEmail() != null ? user.getEmail() : "");
        data.put("displayName", displayName != null && !displayName.isEmpty() ? displayName : "");
        data.put("uid", user.getUid());
        data.put("updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance()
                .collection(COLLECTION_USERS)
                .document(user.getUid())
                .set(data)
                .addOnCompleteListener(listener);
    }
}
