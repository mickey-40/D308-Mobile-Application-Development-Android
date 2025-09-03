package com.example.vacationscheduler.data.db;

import androidx.room.TypeConverter;
import java.time.LocalDate;

public class Converters {
    @TypeConverter
    public static String fromLocalDate(LocalDate d) { return d == null ? null : d.toString(); }
    @TypeConverter
    public static LocalDate toLocalDate(String s) { return s == null ? null : LocalDate.parse(s); }
}