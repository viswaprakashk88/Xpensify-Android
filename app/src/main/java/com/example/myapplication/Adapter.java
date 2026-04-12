package com.example.myapplication;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Response;

public class Adapter extends RecyclerView.Adapter<Adapter.ViewHolder> {

    private List<Record> notifications;
    private Context context;
    private int isLastRecord=-1;

    // ViewHolder class to hold item views
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView bankName, receiver,timeDate, amount,creditOrDebit, category;
        private final ImageView location;
        public ViewHolder(View view) {
            super(view);
            bankName = view.findViewById(R.id.bankName);
            receiver = view.findViewById(R.id.receiver);
            timeDate = view.findViewById(R.id.timeDate);
            amount = view.findViewById(R.id.amount);
            creditOrDebit = view.findViewById(R.id.creditOrDebit);
            location = view.findViewById(R.id.location);
            category = view.findViewById(R.id.category);
        }
    }

    public void setNotifications(List<Record> notifications) {
        this.notifications = notifications;
        Log.d("Notifications ae set", "done");
        for (Record r: notifications) {
            Log.d("Notifications ae set", r.getCreditOrDebit() + "," + r.getBankName());
        }
        notifyDataSetChanged();
    }

    // Constructor
    public Adapter(Context context, List<Record> notifications) {
        this.notifications = notifications;
        this.context = context;
    }

    // Update data
    public void updateNotifications(List<Record> newNotifications) {
        this.notifications = newNotifications;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item, parent, false);
        return new ViewHolder(view);
    }

    public void updateExpenseRecord(View view, int pos, String category) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Record lastRecord = DatabaseClient.getInstance(view.getContext())
                        .getAppDatabase()
                        .recordDao()
                        .getLastRecord();

                Log.d("loggging lastrecord", (lastRecord.getId() - pos) + "");

                DatabaseClient.getInstance(view.getContext())
                        .getAppDatabase()
                        .recordDao().updateCategory(category, lastRecord.getId() - pos);

                Record updatedRecord = DatabaseClient.getInstance(view.getContext())
                        .getAppDatabase()
                        .recordDao()
                        .getRecord(lastRecord.getId() - pos);




                Log.d("loggging updatedRecord", updatedRecord.getCategory() + "," +category);

            } catch (Exception e) {
                Log.d("exceptionn", e.getMessage());
            }
        });
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            Record record = notifications.get(position);
            Log.d("inside oon", record.getCategory() + "," + position);
            holder.bankName.setText(record.getBankName());
            holder.timeDate.setText(record.getTimeDate());
            holder.receiver.setText(record.getReceiver());
            holder.amount.setText("₹" + String.valueOf(record.getAmount()));
            holder.creditOrDebit.setText(record.getCreditOrDebit());
            holder.category.setText(record.getCategory());
            if (record.getBankName().equalsIgnoreCase("AXIS Bank")) {
                holder.bankName.setTextColor(Color.parseColor("#f05c24"));
            }
            if (record.getCreditOrDebit().equalsIgnoreCase("+Cr")) {
                holder.amount.setTextColor(Color.parseColor("#23993d"));
                holder.creditOrDebit.setTextColor(Color.parseColor("#23993d"));
            } else {
                holder.amount.setTextColor(Color.parseColor("#ed2d1f"));
                holder.creditOrDebit.setTextColor(Color.parseColor("#ed2d1f"));
            }
            if (record.getCreditOrDebit().equalsIgnoreCase("-Db")){
                holder.location.setVisibility(View.VISIBLE);
                holder.location.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String uri = "https://www.google.com/maps/search/?api=1&query=" + record.getLatitude() + "," + record.getLongitude();
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                        view.getContext().startActivity(intent);
                    }
                });
            }
            else {
                holder.location.setVisibility(View.INVISIBLE);
            }


            //Category Selector
            int pos = position;
            holder.category.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    try {
                        AlertDialog.Builder builder = new AlertDialog.Builder(view.getContext());


                        View popup = LayoutInflater.from(view.getContext())
                                .inflate(R.layout.dialog, null);

                        builder.setView(popup);

                        AlertDialog dialog = builder.create();
                        dialog.show();

                        popup.findViewById(R.id.item1).setOnClickListener(v1 -> {
                            holder.category.setText("                Food🍔");
                            updateExpenseRecord(view, pos, "                Food🍔");
                            if(view.getParent() != null) {
                                ((ViewGroup)view.getParent()).removeView(popup);
                            }
                            dialog.dismiss();
                        });

                        popup.findViewById(R.id.item2).setOnClickListener(v1 -> {
                            holder.category.setText("        Transport🚇");
                            updateExpenseRecord(view, pos, "        Transport🚇");
                            if(view.getParent() != null) {
                                ((ViewGroup)view.getParent()).removeView(popup);
                            }
                            dialog.dismiss();
                        });

                        popup.findViewById(R.id.item3).setOnClickListener(v1 -> {
                            holder.category.setText("         Shopping🛍️");
                            updateExpenseRecord(view, pos, "         Shopping🛍️");
                            if(view.getParent() != null) {
                                ((ViewGroup)view.getParent()).removeView(popup);
                            }
                            dialog.dismiss();
                        });

                        popup.findViewById(R.id.item4).setOnClickListener(v1 -> {
                            holder.category.setText("Entertainment🎬");
                            updateExpenseRecord(view, pos, "Entertainment🎬");
                            if(view.getParent() != null) {
                                ((ViewGroup)view.getParent()).removeView(popup);
                            }
                            dialog.dismiss();
                        });

                        popup.findViewById(R.id.item5).setOnClickListener(v1 -> {
                            holder.category.setText("        Groceries\uD83D\uDED2");
                            updateExpenseRecord(view, pos, "        Groceries\uD83D\uDED2");
                            if(view.getParent() != null) {
                                ((ViewGroup)view.getParent()).removeView(popup);
                            }
                            dialog.dismiss();
                        });

                        popup.findViewById(R.id.item6).setOnClickListener(v1 -> {
                            holder.category.setText("             Others🤷🏻");
                            updateExpenseRecord(view, pos, "             Others🤷🏻");
                            if(view.getParent() != null) {
                                ((ViewGroup)view.getParent()).removeView(popup);
                            }
                            dialog.dismiss();
                        });

                        builder.show();
                    } catch (Exception e) {
                        Log.d("inside diologggg", e.getMessage());
                    }
                }
            });


        }catch (Exception e) {
            Log.d("inside oon", e.getMessage() );
        }

    }




    @Override
    public int getItemCount() {
        return notifications.size();
    }
}
