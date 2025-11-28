package com.example.remote.service;


import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

@Service
public class ApiService {

    private final OkHttpClient okHttpClient;

    public ApiService(@Autowired OkHttpClient okHttpClient) {
        this.okHttpClient = okHttpClient;
    }

    public Map<String, Object> sendRequest(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            System.out.println(response);
            Map<String, Object> ret = new HashMap<>();
            JSONObject jsonObject = JSON.parseObject(Objects.requireNonNull(response.body()).string());
            Set<String> keys = jsonObject.keySet();
            for (String key : keys) {
                ret.put(key, jsonObject.get(key));
            }
            return ret;
        }
    }

}