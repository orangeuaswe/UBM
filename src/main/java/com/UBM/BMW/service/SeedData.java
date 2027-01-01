package com.UBM.BMW.service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.UBM.BMW.domain.ChassisRef;
import com.UBM.BMW.domain.EngineApplication;
import com.UBM.BMW.domain.KnownIssue;
import com.UBM.BMW.domain.OptionCatalogEntry;
import com.UBM.BMW.domain.SellerQuestion;
public final class SeedData
{
    private static final Set<String> ENGINE_TRANSMISSIONS = Set.of("manual", "automatic", "dct", "smg");
    private static final Set<String> ENGINE_DRIVES = Set.of("rwd", "fwd", "xdrive");
    private static final Set<String> SCOPE_TYPES = Set.of("engine", "chassis", "transmission", "model", "system");
    private static final Set<String> SEVERITIES = Set.of("low", "medium", "high", "critical");
    private static final Set<String> DESIRABILITY = Set.of("low", "medium", "high");
    public record QuestionSeed(String issueSlug, SellerQuestion question)
    {
    }
    public record Parsed(List<ChassisRef> chassis, List<EngineApplication> engines, List<OptionCatalogEntry> options, List<KnownIssue> issues, List<QuestionSeed> questions, int unverifiedEntries)
    {
    }
    private SeedData()
    {
    }
    public static Parsed parse(List<Map<String,Object>> chassisRows, List<Map<String,Object>> engineRows, List<Map<String,Object>> optionRows, List<Map<String,Object>> issueRows, List<Map<String,Object>> questionRows)
    {
        List<String> errors = new ArrayList<>();
        int unverified = 0;

        //chassis
        List<ChassisRef> chassis = new ArrayList<>();
        Set<String> chassisCodes = new HashSet<>();
        for(int i = 0; i < chassisRows.size(); i++)
        {
            Map<String,Object> rows = chassisRows.get(i);
            String where = "chassis[" + i + "]";
            String code = required(rows, "chassis", where, errors);
            String line = required(rows, "model_line", where, errors);
            List<Integer> years = intPair(rows, "years", where, errors);
            Integer lci = integer(rows,"lci_year");
            if(code == null || line == null || years == null)
            {
                continue;
            }
            if(lci != null && (lci < years.get(0)||lci > years.get(1)))
            {
                errors.add(where + "(" + code + "): lci_year must fall inside years");
                continue;
            }
            if(!chassisCodes.add(code.toUpperCase())
            {
                errors.add(where + ": duplicate chassis " + code);
                continue;
            }
            chassis.add(new ChassisRef(code.toUpperCase(), line, years.get(0), years.get(1), lci,string(rows, "notes")));
        }
        //engine
        List<EngineApplication> engines = new ArrayList<>();
        for(int i = 0; i < engineRows.size(); i++)
        {
            Map<String, Object> rows = engineRows.get(i);
            String where = "engine_applications[" + i + "]";
            String code = required(rows, "chassis", where, errors);
            String engine = required(rows,"engine", where, errors);
            String source = required(rows, "source", where, errors);
            List<String> models = oneOrMany(rows, "model_name");
            List<String> transmissions = oneOrMany(rows, "transmissions");
            List<String> drives = oneOrMany(rows, "drive");
            List<Integer> years = rows.containsKey("years") ? intPair(rows, "years", where, errors) : null;
            if(models.stream().anyMatch(m -> m == null || m.isEmpty()))
            {
                errors.add(where + ": model_name is required");
                continue;
            }
            if(code == null || engine == null || source == null)
            {
                continue;
            }
            if(!chassisCodes.contains(code.toUpperCase())
            {
                errors.add(where + ": unknown chassis " + code);
                continue;
            }
            List<String> badTransmissions = transmissions.stream().filter(x-> x != null && !ENGINE_TRANSMISSIONS.contains(x)).toList();
            if(!badTransmissions.isEmpty())
            {
                errors.add(where + ": transmission must be one of " + ENGINE_TRANSMISSIONS + ", not " + badTransmissions);
                continue;
            }
            List<String> badDrives = drives.stream().filter(x-> x != null && !ENGINE_DRIVES.contains(x)).toList();
            if(!badDrives.isEmpty())
            {
                errors.add(where + ": drive must be one of " + ENGINE_DRIVES + ", not " + badDrives);
                continue;
            }
            if(source.startsWith("UNVERIFIED"))
            {
                unverified++;
            }
            String variant = string(rows, "variant") == null ? null : string(rows, "variant").toLowerCase(Locale.ROOT);
            Integer power = rows.get("power_hp") instanceof Number n ? n.intvalue() : null;
            for(String model : models)
            {
                for(String transmission : transmissions)
                {
                    for(String drive : drives)
                    {
                        engines.add(new EngineApplication(null, code.toUpperCase(), model, engine.toUpperCase(), bool(rows, "lci"), years == null ? null : years.get(0), years == null ? null : years.get(1), string(rows, "market") == null ? "US" : string(rows, "market"), source, string(rows, "notes"), variant, transmission, drive, power));
                    }
                }
            }

        }
        //options
        List<OptionCatalogEntry> options = new ArrayList<>();
        for(int i = 0; i < optionRows.size(); i++)
        {
            Map<String,Object> rows = optionRows.get(i);
            String where = "option_catalog["+i+"]";
            String code = required(rows, "code", where, errors);
            String name = required(rows, "name", where, errors);
            String category = required(rows, "category", where, errors);
            String desirability = string(rows, "desirability") == null ? "medium" : string(rows, "desirability");
            if(!DESIRABILITY.contains(desirability))
            {
                errors.add(where + ":desirability must be one of " + DESIRABILITY);
            }
            if(code == null || name == null || category == null)
            {
                continue;
            }
            String notes = string(rows, "notes");
            if(notes != null && notes.startsWith("UNVERIFIED"))
            {
                unverified++;
            }
            options.add(new OptionCatalogEntry(code.toUpperCase(), name, category, Boolean.TRUE.equals(bool(rows, "highlight")), desirability, notes));
        }
        //known issues
        List<KnownIssue> issues = new ArrayList<>();
        Set<String> issueSlugs = new HashSet<>();
        for(int i = 0; i < issueRows.size(); i++)
        {
            Map<String, Object> rows = issueRows.get(i);
            String where = "known_issues[" + i + "]";
            String slug = required(rows, "slug", where, errors);
            String scopeType = required(rows, "scope_type", where, errors);
            String scopeValue = required(rows, "scope_value", where, errors);
            String category = required(rows, "category", where, errors);
            String issue = required(rows, "issue", where, errors);
            String severity = required(rows, "severity", where,errors);
            if(scopeType != null && !SCOPE_TYPES.contains(scopeType))
            {
                errors.add(where+"("+slug+"): severity must be one of the "+SEVERITIES);
            }
            List<String> sources = stringList(rows, "sources");
            if(sources.isEmpty() || sources.stream().anyMatch(String::isBlank))
            {
                errors.add(where +" ("+slug+"): every known issue needs atleast one source");
            }
            List<Integer> miles = rows.containsKey("typical_mileage") ? intPair(rows, "typical mileage", where, errors) : null;
            List<Integer> cost = rows.containsKey("repair_cost_usd") ? intPair(rows, "repair_cost_usd", where, errors) : null;
            if(slug == null || scopeType == null || scopeValue == null || category == null || issue == null || severity == null || sources.isEmpty() || !SCOPE_TYPES.contains(scopeType) || !SEVERITIES.contains(severity))
            {
                continue;
            }
            if(!issueSlugs.add(slug))
            {
                errors.add(where + ": duplicate slug" + slug);
                continue;
            }
            KnownIssue iss = new KnownIssue(null, slug, scopeType, scopeValue, category, issue, severity, miles == null ? null: miles.get(0), miles == null ? null : miles.get(1), cost == null ? null : cost.get(0), cost == null ? null : cost.get(1), Boolean.TRUE.equals(bool(rows,"total_loss_risk")), Boolean.TRUE.equals(bool(rows, "inspection_required")), string(rows, "affected_variants"), string(rows, "notes"), sources);
            if (iss.hasUnverifiedSources())
            {
                unverified++;
            }
            issues.add(iss);
        }
        //seller questions


    }
}
