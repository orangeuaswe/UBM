package com.UBM.BMW.service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import com.UBM.BMW.domain.Watchlist;
import com.UBM.BMW.util.ModelNames;
public final class WatchlistMatcher
{
    private WatchlistMatcher()
    {
    }
    public record Facts(String chassis, String model, String engine, Integer modelYear, BigDecimal price, Integer mileage, Collection<String> optionCodes)
    {
    }
    public static boolean matches(Watchlist watchlist, Facts facts)
    {
        if(watchlist.chassisCode() != null && !watchlist.chassisCode().equalsIgnoreCase(facts.chassis()))
        {
            return false;
        }
        if(watchlist.engineCode() != null && !watchlist.engineCode().equalsIgnoreCase(facts.engine()))
        {
            return false;
        }
        if(watchlist.modelName() != null) {
            ModelNames.Parsed wanted = ModelNames.parse(watchlist.modelName());
            ModelNames.Parsed actual = ModelNames.parse(facts.model());
            if (wanted == null || wanted.base() == null || actual == null || !wanted.base().equals(actual.base()))
            {
                return false;
            }
            if(!actual.variants().containsAll(wanted.variants()) || (wanted.edition() != null && actual.edition() == null))
            {
                return false;
            }
        }
        if(watchlist.yearFrom() != null && (facts.modelYear() == null || facts.modelYear() < watchlist.yearFrom()))
        {
            return false;
        }
        if(watchlist.yearTo() != null && (facts.modelYear() == null || facts.modelYear() > watchlist.yearTo()))
        {
            return false;
        }
        if(watchlist.maxPrice() != null && (facts.price() == null || facts.price().compareTo(watchlist.maxPrice()) > 0))
        {
            return false;
        }
        if(watchlist.maxMileage() != null && (facts.mileage() == null || facts.mileage()> watchlist.maxMileage()))
        {
            return false;
        }
        if(!watchlist.optionsOfInterest().isEmpty())
        {
            Set<String> actual = facts.optionCodes() == null ? Set.of() : facts.optionCodes().stream().map(code -> code.toUpperCase(Locale.ROOT)).collect(Collectors.toSet());
            for(String wanted : watchlist.optionsOfInterest())
            {
                if(!actual.contains(wanted.toUpperCase(Locale.ROOT)))
                {
                    return false;
                }
            }
        }
        return true;
    }
}
