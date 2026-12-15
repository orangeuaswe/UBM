package com.UBM.BMW.service;
import com.UBM.BMW.domain.ChassisRef;
public final class ChassisYears
{
    private ChassisYears()
    {

    }
    public record YearRange(int from, int to)
    {
        public boolean isEmpty()
        {
            return from > to;
        }
    }
    public static YearRange expand(ChassisRef chassis, Integer yearFrom, Integer yearTo, Boolean lci)
    {
        int from = chassis.startYear();
        int to = chassis.endYear();
        if(lci != null && chassis.lciYear() != null)
        {
            if(lci)
            {
                from = Math.max(from, chassis.lciYear());
            }
            else
            {
                to = Math.min(to, chassis.lciYear() -1);
            }
        }
        if(yearFrom != null)
        {
            from = Math.max(from, yearFrom);
        }
        if(yearTo != null)
        {
            to = Math.min(to, yearTo);
        }
        return new YearRange(from,to);
    }
}
