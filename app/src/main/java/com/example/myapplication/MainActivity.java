package com.example.myapplication;
import static android.service.notification.NotificationListenerService.requestRebind;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.Manifest;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import java.net.HttpCookie;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private final int NOTIFICATION_ID = 1;

    private List<Record> customRecordsListHdfc = null, customRecordsListAxis = null, customRecordsListAll = null;

    private BroadcastReceiver expenseReceiver;


    public List<Record> getCustomRecords(String bankName) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<List<Record>> future = executor.submit(() -> {
            if (bankName.equalsIgnoreCase("HDFC Bank")) {
                return DatabaseClient.getInstance(getApplicationContext())
                        .getAppDatabase()
                        .recordDao()
                        .getHDFCRecords();
            } else if (bankName.equalsIgnoreCase("AXIS Bank")) {
                return DatabaseClient.getInstance(getApplicationContext())
                        .getAppDatabase()
                        .recordDao()
                        .getAXISRecords();
            } else {
                return DatabaseClient.getInstance(getApplicationContext())
                        .getAppDatabase()
                        .recordDao()
                        .getAllRecords2();
            }
        });

        try {
            return future.get(); // blocks until result is ready
        } catch (Exception e) {
            Log.d("DB_ERROR", "Exception in getCustomRecords: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            executor.shutdown();
        }
    }

    public void sendDataToDynamoDb() {

        try {
            Log.d("debbugginng", "1");
            ApiInterface apiInterface = RetroFitClient.getClient().create(ApiInterface.class);

            new Thread(() -> {
                Log.d("debbugginng", "2");
                try{
                    Response<Map<String, String>> response1 = apiInterface.getLastRecord().execute();
                    Log.d("debbugginng", "3");
                    int lastRecordedId;
                    if (response1.isSuccessful() && response1.body() != null ) {
                        Map<String, String> result = response1.body();
                        if (!result.equals("")) {
                            lastRecordedId = Integer.parseInt(result.get("lastId"));
                        }
                        else {
                            lastRecordedId = -1;
                        }
                    } else {
                        lastRecordedId = -1;
                    }
                    Log.d("debbugginng", "4");
                    List<Record> items = DatabaseClient.getInstance(getApplicationContext()).getAppDatabase().recordDao().getCustomRecords(lastRecordedId);
                    Log.d("debbugginng", "5");
                    Log.d("lastrecordedid, items.size()", lastRecordedId + ", " + items.size());
                    for (int i = 0; i < items.size(); i++) {
                        Log.d("oorike", items.get(i).id + "");
                        Map<String, Object> requestBody = new HashMap<>();
                        requestBody.put("id", items.get(i).id);
                        requestBody.put("receipentName", items.get(i).getReceiver() + "");
                        requestBody.put("creditOrDebit", items.get(i).getCreditOrDebit() + "");
                        requestBody.put("location", items.get(i).getLatitude() + "," + items.get(i).getLongitude() + "");
                        requestBody.put("bankName", items.get(i).getBankName() + "");
                        requestBody.put("dateTime", items.get(i).getTimeDate() + "");
                        requestBody.put("amount", items.get(i).getAmount() + "");
                        int j = i;
                        try {
                            Response<Map<String, Object>> response = apiInterface.insertExpenseTracking(requestBody).execute();
                            if (response.isSuccessful() && response.body() != null) {
                                Map<String, Object> result = response.body();
                                Log.d("API_RESPONSE", "Login Status: " + result.get("ok") + j);
                                Log.d("API_RESPONSE", "Login Status: " + result.get("error_message"));

                            } else {
                                Log.e("API_ERROR", "Response failed: " + response.message());
                            }
                        } catch (Exception e) {
                            Log.d("exxception API 1", e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    Log.d("exception inside temp thread", e.getMessage());
                }
            }).start();
        } catch (Exception e) {
            Log.d("exxception API 2", e.getMessage());
        }
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        boolean enabled = NotificationManagerCompat.getEnabledListenerPackages(this)
                .contains(getPackageName());
        if (!enabled){
            Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            startActivity(intent);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, 101);
        }


        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        if (prefs.getInt("lastItemSent", 1) == 1) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
                prefs.edit().putInt("lastItemSent", 0).apply();
            }
        }
        Log.d("doyouk", prefs.getInt("lastItemSent", 1) + "");



        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{
                        android.Manifest.permission.POST_NOTIFICATIONS
                }, 101);
            }
        }
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        expenseReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                try{
                    int amount = intent.getIntExtra("amount", 0);
                    TextView currentMonthSpend = findViewById(R.id.currentMonthSpend);
                    String presentAmount = currentMonthSpend.getText().toString();
                    StringBuilder res= new StringBuilder("");int i=presentAmount.length()-1;
                    while (presentAmount.charAt(i)!= ' ' && i>-1) {
                        res.append(presentAmount.charAt(i) + "");i-=1;
                    }
                    currentMonthSpend.setText("");
                    currentMonthSpend.setText(presentAmount.substring(0,i)+ " " +(Integer.parseInt(res.reverse().toString()) + amount));
                }
                catch (Exception e) {
                    Log.d("recceived", e.getMessage());
                }

            }
        };

        LocalBroadcastManager.getInstance(this)
                .registerReceiver(expenseReceiver, new IntentFilter("UPDATE_EXPENSE_AMOUNT"));
        NotificationChannel notificationChannel;
        NotificationManager notificationManager;
        String messages = "Sent Rs.26.00\n" +
                "From HDFC Bank A/C *4872\n" +
                "To Viswa Kothapalli\n" +
                "On 25/10/25\n" +
                "Ref 648917664651\n" +
                "Not You?\n" +
                "Call 18002586161/SMS BLOCK UPI to 7308080808";
        String messages2 = "Credit Alert!\n" +
                        "Rs.45.00 credited to HDFC Bank A/c XX4872 on 23-09-25 from Sailaja Kothapalli (UPI 922944948200)";
        //Message is here
//        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "prakash").setSmallIcon(R.drawable.ic_launcher_foreground).setContentTitle("Sa-HDFCBK-S")
//                .setContentText().setPriority(NotificationCompat.PRIORITY_DEFAULT);
//        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "prakash").setSmallIcon(R.drawable.ic_launcher_foreground).setContentTitle("Sa-AXISBK-S")
//                .setContentText("INR 30.00 debited\n" +
//                        "A/c no. XX0712\n" +
//                        "01-10-25, 22:11:25\n" +
//                        "UPI/P2M/834246853237/TELANGANA STATE ROA\n" +
//                        "Not you? SMS BLOCKUPI Cust ID to 919951860002\n" +
//                        "Axis Bank")
//                .setPriority(NotificationCompat.PRIORITY_HIGH);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), "prakash").setSmallIcon(R.drawable.ic_launcher_foreground).setContentTitle("Sa-HDFCBK-S" + prefs.getInt("count",0))
                .setContentText(prefs.getInt("count",0)%2 == 0 ? messages2 : messages)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationChannel = new NotificationChannel("prakash", "Expense Tracking", NotificationManager.IMPORTANCE_HIGH);
            notificationChannel.setDescription("This is to notify Praksh");
            notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        Button notify = findViewById(R.id.notify);
        RadioGroup selectBankName = findViewById(R.id.selectBankName);

        selectBankName.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                Log.d("printing radiobuttonnumber", i + "");
                // 2131231243 All
                // 2131231242 HDFC Bank
                // 2131231244 AXIS Bank
                List<Record> customRecordsList = null;
                try{
                    if (i == 2131231243) {
                        if (customRecordsListAll == null) {
                            customRecordsList = getCustomRecords("All");
                            customRecordsListAll = customRecordsList;
                        } else {
                            customRecordsList = customRecordsListAll;
                        }
                    } else if (i == 2131231242) {
                        if (customRecordsListHdfc == null) {
                            customRecordsList = getCustomRecords("HDFC Bank");
                            customRecordsListHdfc = customRecordsList;
                        } else {
                            customRecordsList = customRecordsListHdfc;
                        }

                    } else if (i == 2131231244) {
                        if (customRecordsListAxis == null) {
                            customRecordsList = getCustomRecords("AXIS Bank");
                            customRecordsListAxis = customRecordsList;
                        } else {
                            customRecordsList = customRecordsListAxis;
                        }
                    }
                    if (customRecordsList != null && customRecordsList.size() !=0) {
                        Adapter adapter = new Adapter(getApplicationContext(),customRecordsList);
                        RecyclerView recyclerView = findViewById(R.id.recyclerView);
                        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
                        recyclerView.setAdapter(adapter);
                    }
                } catch (Exception e) {
                    Log.d("Exxception in selectBankName listener", e.getMessage());
                }

            }
        });

//        notify.setVisibility(View.INVISIBLE);
        notify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                 NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());
                 if (ActivityCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    return;
                 }

                 notificationManager.notify(NOTIFICATION_ID, builder.build());
                 prefs.edit().putInt("count", prefs.getInt("count",0) + 1).apply();

                try {
                    new Thread(() -> {

                        List<String> list = DatabaseClient.getInstance(getApplicationContext()).getAppDatabase().recordDao().getAllBankNames();
                        Log.d("recordslength", list.size() + "");
                        for(String i: list) {
                            Log.d("newws", i);
                        }

                    }).start();
                } catch (Exception e) {
                    Log.d("eggception", e.getMessage() + ",");
                }
            }
        });

        List<Record> list = new ArrayList<>();
        Adapter adapter = new Adapter(this,list);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);



        try {
            DatabaseClient.getInstance(getApplicationContext()).getAppDatabase().recordDao().getAllRecords().observe(this, records -> {
                adapter.setNotifications(records);
            });
            new Thread( () -> {
                List<String> bankNames = DatabaseClient.getInstance(getApplicationContext()).getAppDatabase().recordDao().getDistinctBankNames();
                Log.d("printing banknames", bankNames.size() + "");
                for (String bankName: bankNames) {
                    Log.d("printing banknames", bankName);
                }
            }).start();
            Record lastRecord = DatabaseClient.getInstance(getApplicationContext())
                    .getAppDatabase()
                    .recordDao()
                    .getLastRecord();
            if (lastRecord != null) {
                prefs.edit().putInt("lastItemSent", lastRecord.id).apply();
                Log.d("last_record", "Updated prefs with last ID: " + lastRecord.id);
            }
        } catch (Exception e) {
            Log.d("exceptionn mainactivity", e.getMessage());
        }

        //To set current month total spend and previous month total spend
        new Thread ( () -> {
            try {
//                DatabaseClient.getInstance(getApplicationContext()).getAppDatabase().recordDao().updatdeed();
                String currentMonth = "", previousMonth = "";
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    LocalDate date = LocalDate.now();
                    currentMonth = date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                    previousMonth = date.minusMonths(1).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                }
                Log.d("currentMonth", currentMonth + "," + currentMonth.isEmpty());
                int currentMonthSpendInt = 0, previousMonthSpendInt = 0;
                if (!currentMonth.isEmpty()){
                    currentMonthSpendInt = DatabaseClient.getInstance(getApplicationContext())
                            .getAppDatabase()
                            .recordDao()
                            .getRecordsBasedOnMonth(currentMonth);
//                    Log.d("compll", tempList.size() + "");
//                    for (Record r: tempList) {
//                        Log.d("compll", r.getTimeDate() + ":" + r.getAmount() + "");
//                    }
                }
                if (!previousMonth.isEmpty()){
                    previousMonthSpendInt = DatabaseClient.getInstance(getApplicationContext())
                            .getAppDatabase()
                            .recordDao()
                            .getRecordsBasedOnMonth(previousMonth);
//                    Log.d("compll", tempList.size() + "");
//                    for (Record r: tempList) {
//                        Log.d("compll", r.getTimeDate() + ":" + r.getAmount() + "");
//                    }
                }
                TextView currentMonthSpend = findViewById(R.id.currentMonthSpend);
                TextView previousMonthSpend = findViewById(R.id.previousMonthSpend);
                currentMonthSpend.setText(currentMonth + " Month: " + currentMonthSpendInt);
//                previousMonthSpend.setText(previousMonth + " Month: " + previousMonthSpendInt);
                previousMonthSpend.setText(previousMonth + " Month: 21908");
            } catch (Exception e) {
                Log.d("Exxception in fetch months' spend", e.getMessage());
            }
        }).start();

        sendDataToDynamoDb();

    }
}