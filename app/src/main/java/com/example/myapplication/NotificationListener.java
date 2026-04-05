package com.example.myapplication;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.Manifest;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.room.Room;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.tasks.CancellationToken;
import com.google.android.gms.tasks.OnTokenCanceledListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


@SuppressLint("OverrideAbstract")
@RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
public class NotificationListener extends NotificationListenerService {
    private static final String TAG = "RoomExample";
    private AppDatabase db;
    ApiInterface apiInterface;


    @Override
    public void onCreate() {
        super.onCreate();
        Log.e("NotifTest", ">>> Service created");

    }

    @SuppressLint("LongLogTag")
    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        String receiverName="";
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

        try {

            apiInterface = RetroFitClient.getClient().create(ApiInterface.class);
            Log.d("ikkada", "0");
            db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "my_database")
                    .allowMainThreadQueries()
                    .build();


            Log.d("ikkada", "1");
            Bundle extras = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                extras = sbn.getNotification().extras;
            }
            String title = extras.getString("android.title");
            String text = (String)extras.getCharSequence("android.text");
            Log.d("ikkada", "2");
            Log.d("ikkada", title + ",," + text);

            String lineSeparated[] = text.split("\\r?\\n");
            String spaceSeparated[] = lineSeparated[0].split(" ");

            Log.d("ikkada", "4" + spaceSeparated[0]);
            if (title.length() > 3
                    && (title.substring(title.length() - 9).equalsIgnoreCase("-HDFCBK-S")
                    || title.substring(title.length() - 9).equalsIgnoreCase("-HDFCBK-T"))) {
                Log.d("ikkada", "5");
                if (spaceSeparated.length != 0 && spaceSeparated[0].equalsIgnoreCase("Sent")) {
                    String[] tempRecevierName = lineSeparated[2].split(" ");
                    for (int i=1;i<tempRecevierName.length;i++) {
                        receiverName += tempRecevierName[i] + " ";
                    }
                    Log.d("ikkada receiver name", receiverName);
                    Log.d("ikkada", "6");
                    String[] dotSeparatedAmount = spaceSeparated[1].split("\\.");
                    String finalReceiverName = receiverName;
                    new Thread(() -> {
                        Date currentTime = Calendar.getInstance().getTime();
                        String currTime = currentTime.toString().substring(0,16);
                        Log.d("ikkada", "7");

                        String latitude = prefs.getString("latitude", "17.444510");
                        String longitude = prefs.getString("longitude", "78.387974");
                        Record record = new Record("HDFC Bank", finalReceiverName, currTime, Integer.parseInt(dotSeparatedAmount[1]), "-Db", latitude, longitude, "        ✏\uFE0FCategory");
                        DatabaseClient.getInstance(getApplicationContext())
                                .getAppDatabase()
                                .recordDao()
                                .insertRecord(record);
                        Intent intent = new Intent("UPDATE_EXPENSE_AMOUNT");
                        intent.putExtra("amount", Integer.parseInt(dotSeparatedAmount[1]));

                        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);

//                        new Handler(getMainLooper()).post(() ->
//                            Toast.makeText(getApplicationContext(), finalReceiverName + " " + Integer.parseInt(dotSeparatedAmount[1]) + " -Db", Toast.LENGTH_SHORT).show()
//                        );
                        Map<String, Object> requestBody = new HashMap<>();
                        Record lastRecord = DatabaseClient.getInstance(getApplicationContext())
                                .getAppDatabase()
                                .recordDao()
                                .getLastRecord();
                        if (lastRecord != null) {
                            requestBody.put("id", lastRecord.getId());
                            requestBody.put("receipentName", lastRecord.getReceiver() + "");
                            requestBody.put("creditOrDebit", lastRecord.getCreditOrDebit() + "");
                            requestBody.put("location", lastRecord.getLatitude() + "," + lastRecord.getLongitude() + "");
                            requestBody.put("bankName", lastRecord.getBankName() + "");
                            requestBody.put("dateTime", lastRecord.getTimeDate() + "");
                            requestBody.put("amount", lastRecord.getAmount() + "");
                            try {
                                Response<Map<String, Object>> response = apiInterface.insertExpenseTracking(requestBody).execute();
                                if (response.isSuccessful() && response.body() != null) {
                                    Map<String, Object> result = response.body();
                                    Log.d("Insertion Status:s", "ok " + result.get("ok"));
                                    Log.d("Insertion Status:s", "Insertion Status: " + result.get("success"));

                                } else {
                                    Log.e("API_ERROR", "Response failed: " + response.message());
                                }
                            } catch (Exception e) {
                                Log.d("exxception send using SSE", e.getMessage());
                            }
                        }
                        Log.d("ikkada", "8");
                    }).start();
                }
                else if( spaceSeparated.length != 0 && lineSeparated[0].equalsIgnoreCase("Credit Alert!")) {
                    String secondLineArray[] = lineSeparated[1].split(" ");
                    int amount = Integer.parseInt(secondLineArray[0].split("\\.")[1]), index=10;
                    StringBuilder senderName = new StringBuilder();
                    while (secondLineArray.length > 10 && index < secondLineArray.length && secondLineArray[index].charAt(0) != '(' ) {
                        senderName.append(secondLineArray[index] + " ");index+=1;
                    }
                    Log.d("ikkada", "4 money creditttt" + senderName);
                    new Thread(() -> {
                        Date currentTime = Calendar.getInstance().getTime();
                        String currTime = currentTime.toString().substring(0,16);

                        String latitude = prefs.getString("latitudee", "17.444510");
                        String longitude = prefs.getString("longitudee", "78.387974");

                        Record record = new Record("HDFC Bank", String.valueOf(senderName), currTime, amount, "+Cr", latitude, longitude, "Category");
//                        Record record = new Record("HDFC Bank", String.valueOf(senderName), currTime, amount, "+Cr");
                        DatabaseClient.getInstance(getApplicationContext())
                                .getAppDatabase()
                                .recordDao()
                                .insertRecord(record);
//                        new Handler(getMainLooper()).post(() ->
//                                Toast.makeText(getApplicationContext(),  String.valueOf(senderName)+ " " + amount + " +Cr", Toast.LENGTH_SHORT).show()
//                        );
                        Map<String, Object> requestBody = new HashMap<>();
                        Record lastRecord = DatabaseClient.getInstance(getApplicationContext())
                                .getAppDatabase()
                                .recordDao()
                                .getLastRecord();
                        if (lastRecord != null) {
                            requestBody.put("id", lastRecord.getId());
                            requestBody.put("receipentName", lastRecord.getReceiver() + "");
                            requestBody.put("creditOrDebit", lastRecord.getCreditOrDebit() + "");
                            requestBody.put("location", lastRecord.getLatitude() + "," + lastRecord.getLongitude() + "");
                            requestBody.put("bankName", lastRecord.getBankName() + "");
                            requestBody.put("dateTime", lastRecord.getTimeDate() + "");
                            requestBody.put("amount", lastRecord.getAmount() + "");
                            try {
                                Response<Map<String, Object>> response = apiInterface.insertExpenseTracking(requestBody).execute();
                                if (response.isSuccessful() && response.body() != null) {
                                    Map<String, Object> result = response.body();
                                    Log.d("Insertion Status:s", "ok " + result.get("ok"));
                                    Log.d("Insertion Status:s", "Insertion Status: " + result.get("success"));

                                } else {
                                    Log.e("API_ERROR", "Response failed: " + response.message());
                                }
                            } catch (Exception e) {
                                Log.d("exxception send using SSE", e.getMessage());
                            }
                        }
                        Log.d("ikkada", "8");

                    }).start();

                }
            } else if (title.length() > 3
                    && title.substring(title.length() - 9).equalsIgnoreCase("-AXISBK-S")) {
                Log.d("ikkada", "10");
                if (spaceSeparated.length != 0 && spaceSeparated[0].equalsIgnoreCase("INR")) {
                    String dotSeparated[] = spaceSeparated[1].split("\\.");
                    int amount = Integer.parseInt(dotSeparated[0]);
                    String receipentName = lineSeparated[3].split("/")[3];
                    new Thread(() -> {
                        Date currentTime = Calendar.getInstance().getTime();
                        String currTime = currentTime.toString().substring(0,16);

                        String latitude = prefs.getString("latitudee", "17.444510");
                        String longitude = prefs.getString("longitudee", "78.387974");

                        Record record = new Record("AXIS Bank", String.valueOf(receipentName), currTime, amount, "-Db", latitude, longitude, "Category");
                        DatabaseClient.getInstance(getApplicationContext())
                                .getAppDatabase()
                                .recordDao()
                                .insertRecord(record);
//                        new Handler(getMainLooper()).post(() ->
//                                Toast.makeText(getApplicationContext(), String.valueOf(receipentName) + " " + amount + " -Db", Toast.LENGTH_SHORT).show()
//                        );
                        Map<String, Object> requestBody = new HashMap<>();
                        Record lastRecord = DatabaseClient.getInstance(getApplicationContext())
                                .getAppDatabase()
                                .recordDao()
                                .getLastRecord();
                        if (lastRecord != null) {
                            requestBody.put("id", lastRecord.getId());
                            requestBody.put("receipentName", lastRecord.getReceiver() + "");
                            requestBody.put("creditOrDebit", lastRecord.getCreditOrDebit() + "");
                            requestBody.put("location", lastRecord.getLatitude() + "," + lastRecord.getLongitude() + "");
                            requestBody.put("bankName", lastRecord.getBankName() + "");
                            requestBody.put("dateTime", lastRecord.getTimeDate() + "");
                            requestBody.put("amount", lastRecord.getAmount() + "");
                            try {
                                Response<Map<String, Object>> response = apiInterface.insertExpenseTracking(requestBody).execute();
                                if (response.isSuccessful() && response.body() != null) {
                                    Map<String, Object> result = response.body();
                                    Log.d("Insertion Status:s", "ok " + result.get("ok"));
                                    Log.d("Insertion Status:s", "Insertion Status: " + result.get("success"));

                                } else {
                                    Log.e("API_ERROR", "Response failed: " + response.message());
                                }
                            } catch (Exception e) {
                                Log.d("exxception send using SSE", e.getMessage());
                            }
                        }

                        Log.d("ikkada", "11");

                    }).start();
                }
            }

        } catch (Exception e) {
//            new Handler(getMainLooper()).post(() ->
//            {
//                NotificationChannel notificationChannel;
//                NotificationManager notificationManager;
//                final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "prakash").setSmallIcon(R.drawable.ic_launcher_foreground).setContentTitle("Sa-HDFCBK-S")
//                        .setContentText(e.getMessage()).setPriority(NotificationCompat.PRIORITY_DEFAULT);
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                    notificationChannel = new NotificationChannel("prakash", "Expense Tracking", NotificationManager.IMPORTANCE_HIGH);
//                    notificationChannel.setDescription("This is to notify Praksh");
//                    notificationManager = getSystemService(NotificationManager.class);
//                    notificationManager.createNotificationChannel(notificationChannel);
//                }
//            });
            Log.d("ikkada notifications exception", e.getMessage());
        }

    }




//    @Override
//    public void onNotificationRemoved(StatusBarNotification sbn) {
//        new Handler(getMainLooper()).post(() ->
//                Toast.makeText(getApplicationContext(), "Notification removed", Toast.LENGTH_SHORT).show()
//        );
//        Log.d(TAG, "ikkada removed: " + sbn.getPackageName());
//    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.e("prakashinduNotifTest", ">>> Listener connected");
    }

}
