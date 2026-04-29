package com.example.cashman;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.io.FileInputStream;
import java.io.IOException;

@Service
public class FirebaseManager  {
    private static boolean initialized  = false;

    @PostConstruct
    public  static void initialize() {
        if (initialized) {
            return;//firebase is initialized
        }

        try {
            FileInputStream serviceAccount =
                    new FileInputStream("serviceAccount.json");

            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    //.setDatabaseUrl("https://cashman-7df41-default-rtdb.firebaseio.com")
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            initialized = true; //Mark as initialized

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
