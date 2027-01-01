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
        if(watchlist.yearFrom() != null && )
    }
}
