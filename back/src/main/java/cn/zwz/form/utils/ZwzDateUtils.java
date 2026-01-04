package cn.zwz.form.utils;

import java.util.Calendar;
import java.util.Date;

public class ZwzDateUtils {
    /**
     * 生成档案日期流水号
     * @return
     */
    public static String makeArchivesSerialNumber(long size){
        Date date = new Date();
        int year = Calendar.getInstance().get(Calendar.YEAR);
        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        int date1 = date.getDate();
        return year + "" + (month < 10 ? "0" + month : month) + (date1 < 10 ? "0" + date1 : date1) + String.format("%03d", size + 1);
    }
}
