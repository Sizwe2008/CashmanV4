package com.example.cashman;

import com.google.firebase.database.*;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.*;

public class DailyCashDataService extends Application {
    // Add any necessary properties, such as a database connection or file reader.
    private DatabaseReference databaseReference;
    private DailyCashDataService() {
        databaseReference = FirebaseDatabase.getInstance().getReference("IncomeExpense");

    }

    @Override
    public void start(Stage stage) throws Exception {

    }

    //Define an Intferface for the callback
    public interface DataCallback {
        void onDataFetched(List<IncomeExp> data);

        void onError(String errorMessage);
    }
    public static void fetchDataFromDailyInput(DataCallback callback) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("IncomeExpense");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<IncomeExp> dailyData = new ArrayList<>();

                // Loop through the dataSnapshot to parse data and populate dailyData
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    IncomeExp incomeExp = snapshot.getValue(IncomeExp.class);
                    dailyData.add(incomeExp);
                }

                // Invoke the callback with the fetched data
                callback.onDataFetched(dailyData);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Invoke the callback with the error message
                callback.onError("Firebase Database Error: " + databaseError.getMessage());
            }
        });
    }


    //Method to push data to firebase
    public void pushDataToFirebase(IncomeExp incomeExp) {
        DatabaseReference newIncomeExpRef = databaseReference.push(); // Generate a unique key for the new data

        newIncomeExpRef.setValue(incomeExp, (databaseError, databaseReference) -> {
            if (databaseError == null) {
                System.out.println("Data has been successfully pushed to Firebase");
            } else {
                System.out.println("Error pushing data to Firebase: " + databaseError.getMessage());
            }
        });
    }

}