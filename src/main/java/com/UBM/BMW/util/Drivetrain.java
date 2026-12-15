package com.UBM.BMW.util;
import java.util.Locale;
public final class Drivetrain
{
    private Drivetrain()
    {

    }
    public static String transmission(String value)
    {
        if(value == null || value.isBlank())
        {
            return null;
        }
        String string = value.toLowerCase(Locale.ROOT);
        if(string.contains("smg") || string.contains("automated manual") || string.contains("(amt)"))
        {
            return "smg";
        }
        if(string.contains("dct") || string.contains("dual-clutch") || string.contains("dual clutch") || string.contains("m dkg"))
        {
            return "dct";
        }
        if(string.contains("manual") || string.matches(".*\\b[56]\\s?-?\\s?(speed|spd)?\\s?mt\\b.*") || string.contains("stick"))
        {
            return "manual";
        }
        if(string.contains("automatic") || string.contains("steptronic") || string.matches(".*\\b\\d\\s?-?\\s?(speed|spd)?\\s?at\\b.*") || string.equals("auto"))
        {
            return "automatic";
        }
        return null;
    }
    public static String drive(String value)
    {
        if(value == null || value.isBlank())
        {
            return null;
        }
        String string = value.toLowerCase(Locale.ROOT);
        if(string.contains("xdrive") || string.contains("awd") || string.contains("all-wheel") || string.contains("4wd") || string.contains("4x4") || string.contains("all wheel"))
        {
            return "xdrive";
        }
        if(string.contains("fwd") || string.contains("front-wheel") || string.contains("front wheel"))
        {
            return "fwd";
        }
        if(string.contains("sdrive") || string.contains("rwd") || string.contains("rear wheel") || string.contains("rear-wheel"))
        {
            return "rwd";
        }
        return null;
    }
}
