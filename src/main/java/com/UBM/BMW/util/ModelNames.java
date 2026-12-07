package com.UBM.BMW.util;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


/*
the entire reason behind the madness of this class is because within bmws, there's different variants like the m cars (m2, m3...), and
then there's subversions and editions like (m2 comp, m3 cs, m3 jahre edition), and people like to look for specific models/variants of these cars,
so this helps take care of that, and parses it down to the base model, so it's easier to determine the engine and base issues based off the chassis,
as the motor is the same between
 */
public final class ModelNames
{
    private static final Set<String> VARIANTS = Set.of("competition", "comp", "cs", "csl", "gts", "gt3", "cs2");
    private static final Set<String> EDITION_WORDS = Set.of("edition", "jahre", "years", "year", "anniversary",
            "limited", "heritage", "launch", "individual", "frozen", "signature", "final", "first", "special");
    private static final Set<String> BODIES = Set.of("sedan", "saloon", "coupe", "convertible", "cabrio", "cabriolet",
            "touring", "wagon", "sportwagon", "estate", "gran", "turismo", "gt", "gc", "roadster", "hatchback",
            "hatch", "compact", "lwb", "sav", "sac");
    private static final Set<String> DRIVES = Set.of("xdrive", "sdrive", "edrive", "awd", "rwd", "4wd");
    private static final Set<String> PACKAGES = Set.of("msport", "iperformance", "performance", "luxury", "premium",
            "executive", "sport");
    private static final Set<String> BRANDS = Set.of("bmw", "alpina");
    public record Parsed(String base, List<String> variants, String edition, String drive, String body, List<String> packages)
    {
        public boolean hasVariant(String variant)
        {
            return variants.contains(variant.toLowerCase(Locale.ROOT));
        }
    }
    private ModelNames()
    {

    }
    public static String normalize(String model) {
        Parsed parsed = parse(model);
        return parsed == null ? null : parsed.base();
    }
    public static Parsed parse(String model)
    {
        if(model == null)
        {
            return null;
        }
        List<String> tokens = tokens(model);
        if(tokens.isEmpty())
        {
            return null;
        }
        List<String> variants = new ArrayList();
        List<String> editionParts = new ArrayList();
        List<String> packages = new ArrayList<>();
        String drive = null;
        String body = null;
        String base = null;

        for(int i = 0; i < tokens.size(); i++)
        {
            String token = tokens.get(i);
            String next = i+1 < tokens.size() ? tokens.get(i+1) : null;
            if(token.equals("m") && "sport".equals(next))
            {
                packages.add("msport")
            }

        }
    }
}