package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import java.util.Map;

public interface ApiInterface {
    @Headers("Content-Type: application/json")
    @POST("loginCheck")
    Call<Map<String, Object>> loginCheck(@Body Map<String, String> body);

    @Headers("Content-Type: application/json")
    @POST("insertExpenseTracking")
    Call<Map<String, Object>> insertExpenseTracking(@Body Map<String, Object > body);

    @Headers("Content-Type: application/json")
    @GET("getLastRecord")
    Call<Map<String, String>> getLastRecord();


}
