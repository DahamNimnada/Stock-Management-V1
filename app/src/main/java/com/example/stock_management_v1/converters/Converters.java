package com.example.stock_management_v1.converters;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Converters {
    @TypeConverter
    public static List<String> fromStringToList (String string){
        if (string == null) {
            return new ArrayList<>();
        } else {
            Type type = new TypeToken<List<String>>(){}.getType();
            return new Gson().fromJson(string, type);
        }
    }

    @TypeConverter
    public static String fromListToString (List<String> variants){
        if (variants == null) {
            return null;
        } else {
            Gson gson = new Gson();
            return gson.toJson(variants);
        }
    }

    @TypeConverter
    public static Date fromLongToDate (Long dateLong){
        return dateLong == null ? null : new Date(dateLong);
    }

    @TypeConverter
    public static Long fromDateToLong (Date date){
        return date == null ? null : date.getTime();
    }
}
