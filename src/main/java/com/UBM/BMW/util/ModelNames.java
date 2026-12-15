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
    private static final Set<String> VARIANTS = Set.of("competition", "comp", "cs", "csl", "gts", "gt3", "cs2", "rex");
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
        List<String> variants = new ArrayList<>();
        List<String> editionParts = new ArrayList<>();
        List<String> packages = new ArrayList<>();
        String drive = null;
        String body = null;
        String base = null;

        for(int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            String next = i + 1 < tokens.size() ? tokens.get(i + 1) : null;
            if (token.equals("m") && "sport".equals(next)) {
                packages.add("msport");
                i++;
                continue;
            }
            if (BRANDS.contains(token) || token.equals("series") || token.equals("class")) {
                continue;
            }
            if (DRIVES.contains(token))
            {
                drive = drive == null ? token : drive;
                continue;
            }
            if(VARIANTS.contains(token))
            {
                variants.add(token.equals("comp")?"competition":token);
                continue;
            }
            if(EDITION_WORDS.contains(token)||(token.matches("\\d{1,3}")&& base != null && isEditionNumber(tokens,i)))
            {
                editionParts.add(token);
                continue;
            }
            if(BODIES.contains(token))
            {
                body = body == null?token:body;
                continue;
            }
            if(PACKAGES.contains(token))
            {
                packages.add(token);
                continue;
            }
            if(base == null)
            {
                if(token.matches("\\d{3}x[ide]"))
                {
                    drive = drive == null ? "xdrive" : drive;
                }
                base = baseModel(token);
                continue;
            }
            if(base.matches("\\d") && token.matches("\\d{3}[a-z]{0,3}|m\\d{1,3}[a-z]{0,3}"))
            {
                base = baseModel(token);
                continue;
            }
            if(joinsBase(base, token))
            {
                base = base + token;
            }


        }
        if(base != null && base.equals("m") && "coupe".equals(body))
        {
            base = "mcoupe";
        }
        else if(base != null && base.equals("m") && "roadster".equals(body))
        {
            base = "mroadster";
        }
        String edition = editionParts.isEmpty() ? null: String.join(" ", editionParts);
        return new Parsed(base, List.copyOf(variants), edition, drive, body, List.copyOf(packages));
    }

    public static boolean looksLikeModelDesignation(String value)
    {
        String base = normalize(value);
        if(base == null)
        {
            return false;
        }
        return base.matches("\\d{3}[a-z]{0,2}") //standard models (335i, 535d, 745e)
                || base.matches("m\\d{1,3}[a-z]{0,2}") //m3 m5, m760i
                || base.matches("[xz]\\d{1,2}.*") //x3m, x5m, z4m
                || base.matches("i[x\\d].*") //i3, i4m50
                || base.matches("1m|mcoupe|mroadster")
                || base.matches("[bd]\\d|xb7|xd\\d") //ALPINA models
                || base.matches("activehybrid(x)?\\d|hydrogen7)"); //Activehybrid models and elusive hydrogen7
    }

    private static List<String> tokens(String model) //lowercasesm and splits on anything that isn't a letter or number. ex: xdrive40i becomes xdrive + 40i
    {
        List<String> tokens = new ArrayList<>();
        String joined = model.toLowerCase(Locale.ROOT).replaceAll("(\\d)\\.(\\d)", "$1$2"); //drops the decimal used in older models like x5 4.6is or x3 3.0si; makes it easier to parse
        for(String raw : joined.split("[^a-z0-9]+"))
        {
            if(raw.isEmpty())
            {
                continue;
            }
            String drive = DRIVES.stream().filter(d-> raw.startsWith(d) && raw.length() > d.length()).findFirst().orElse(null);
            if(drive != null)
            {
                tokens.add(drive);
                tokens.add(raw.substring(drive.length()));
            }
            else
            {
                tokens.add(raw);
            }
        }
        return  tokens;
    }
    private static String baseModel(String token) //transforms a 325 ci -> 325i or 750il -> 750i; just strips any other specifics down to the base model
    {
        if(token.matches("\\d{3}[lcx][ide]"))
        {
            return token.substring(0,3) + token.charAt(4);
        }
        if(token.matches("\\d{3}il"))
        {
            return token.substring(0,4);
        }
        return token;
    }

    private static boolean joinsBase(String base, String token)
    {
        boolean letterSeries = base.matches("[xz]\\d{1,2}|i\\d|ix");
        if(letterSeries && (token.equals("m")||token.matches("m\\d{2,3}[a-z]{0,2}")||token.matches("\\d{2}[a-z]{0,2}")))
        {
            return true; //x5 + m, x7 + m60i, x6 + 40i
        }
        if(base.matches("\\d") && token.equals("m"))
        {
            return true; //1 series m coupe -> 1m
        }
        return base.matches("activehybrid|hydrogen")&&token.matches("\\d|x\\d"); //Activehybrid 7, Activehybrid 5
    }

    private static boolean isEditionNumber(List<String> tokens, int i) //part of an edition only when edition word sits next to it (ex. 30 jahre)
    {
        String before = i > 0 ? tokens.get(i-1) : null;
        String after = i+1 < tokens.size() ? tokens.get(i+1) : null;
        return (before != null && EDITION_WORDS.contains(before) || (after != null && EDITION_WORDS.contains(after)));
    }


}