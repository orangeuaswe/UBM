package com.UBM.BMW.service;

import java.math.BigDecimal;
import com.UBM.BMW.util.ModelNames;
public final class DedupeLogic
{
    static final int MILEAGE_TOLERANCE = 500;
    static final double PRICE_TOLERANCE = 0.03;
    private DedupeLogic()
    {
    }
    public record Candidate(String vin, Integer modelYear, String modelText, Integer mileage, BigDecimal price, String location)
    {
    }
    public static boolean sameCar(Candidate first, Candidate second)
    {
        if(first.vin() != null && second.vin() != null)
        {
            return first.vin().equalsIgnoreCase(second.vin());
        }
        if(first.modelYear() == null || second.modelYear() == null || !first.modelYear().equals(second.modelYear()))
        {
            return false;
        }
        String firstModel = ModelNames.normalize(first.modelText());
        String secondModel = ModelNames.normalize(second.modelText());
        if(firstModel == null || secondModel == null || !firstModel.equals(secondModel))
        {
            return false;
        }
        if(first.mileage() == null || second.mileage() == null || Math.abs(first.mileage() - second.mileage()) > MILEAGE_TOLERANCE)
        {
            return false;
        }
        if(first.price() != null && second.price() != null && !withinPriceTolerance(first.price(), second.price()))
        {
            return false;
        }
        if(first.location() != null && second.location() != null && !first.location.trim().equalsIgnoreCase(second.location().trim()))
        {
            return false;
        }
        return true;
    }
    private static boolean withinPriceTolerance(BigDecimal price1, BigDecimal price2) {
        double highestPrice = Math.max(price1.doubleValue(), price2.doubleValue());
        if (highestPrice == 0)
        {
            return true;
        }
        double difference = Math.abs(price1.doubleValue() - price2.doubleValue());
        double percentageDifference = difference / highestPrice;
        return percentageDifference <= PRICE_TOLERANCE;
    }
}
