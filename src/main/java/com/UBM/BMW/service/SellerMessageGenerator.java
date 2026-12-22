package com.UBM.BMW.service;

import java.util.List;
import java.util.Locale;
import com.UBM.BMW.domain.SellerQuestion;

public final class SellerMessageGenerator
{
    private SellerMessageGenerator()
    {

    }
    public record Context(Integer modelYear, String model, Integer mileage, String vin, String listingUrl)
    {
        String carDescription()
        {
            StringBuilder description = new StringBuilder();
        }
    }
}
