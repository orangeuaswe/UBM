package com.UBM.BMW.service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.UBM.BMW.domain.QuestionState;


public final class ScoringEngine
{
    private static final double TYPICAL_MILES_PER_YEAR = 12_000;
    private final Weights weights;
    public ScoringEngine(Weights weights)
    {
        this.weights = weights;
    }
    public record Weights(double price, double mileage, double issues, double recalls, double options, double service, double unresolvedTotalLossCap)
    {
        public static Weights defaults()
        {
            return new Weights(30,15,30,5,10,10,60);
        }
        double total()
        {
            return price + mileage + issues + recalls + options + service;
        }
    }
    public record IssueInput(String slug, String issue, String severity, boolean totalLossRisk, Integer mileageMin, Integer mileageMax, QuestionState questionState)
    {
    }
    public record OptionInput(String code, String name, String desirability)
    {
    }
    public record ScoreInput(BigDecimal askingPrice, Integer mileage, Integer modelYear, int currentYear, List<BigDecimal> comparablePrices, List<IssueInput> issues, int recallsToCheck, List<OptionInput> options, Double serviceHistory)
    {
    }
    public record Factor(String name, double weight, double fraction, double points, String note)
    {
    }
    public record Flag(String type, String message)
    {
    }
    public record ScoreResult(double score, double uncappedScore, boolean capped, List<Factor> factors, List<Flag> flags)
    {
    }
    public ScoreResult score(ScoreInput input)
    {
        double total = weights.total() <= 0 ? 1 : weights.total();
        List<Factor> factors = new ArrayList<>();
        factors.add(priceFactor(input, total));
        factors.add(mileageFactor(input, total));
        factors.add(issuesFactor(input, total));
        factors.add(recallsFactor(input, total));
        factors.add(optionsFactor(input, total));
        factors.add(serviceFactor(input, total));
        double rawScore = factors.stream().mapToDouble(Factor::points).sum();
        List<Flag> flags = new ArrayList<>();
        for(IssueInput issue : input.issues())
        {
            if(issue.totalLossRisk() && issue.questionState() != QuestionState.CONFIRMED_WITH_EVIDENCE)
            {
                flags.add(new Flag
                        ("HIGH_IMPACT_UNVERIFIED", "Unverified high impact issue: " +issue.issue()+". Needs evidence or a specialist inspection before this score matters."
                        ));
            }
        }
        boolean capped = !flags.isEmpty() && rawScore > weights.unresolvedTotalLossCap();
        double finalScore = capped ? weights.unresolvedTotalLossCap() : rawScore;
        return new ScoreResult(round1(finalScore), round1(rawScore), capped, List.copyOf(factors), List.copyOf(flags));
    }
    private Factor priceFactor(ScoreInput input, double total)
    {
        double weight = weights.price();
        List<Double> comparables = input.comparablePrices() == null ? List.of() : input.comparablePrices().stream().filter(price -> price != null).map(BigDecimal::doubleValue).sorted(Comparator.naturalOrder()).toList();
        if(input.askingPrice() == null)
        {
            return factor("price", weight, 0.5, total, "No asking price, neutral");
        }
        if(comparables.size() < 3)
        {
            return factor("price", weight, 0.5, total, "Only "+comparables.size()+" comparable listing(s), need 3 or more. Neutral");
        }
        double median = median(comparables);
        if(median <= 0)
        {
            return factor("price", weight, 0.5, total, "Invalid comparable median, neutral");
        }
        double ratio = input.askingPrice().doubleValue()/median;
        double fraction = clamp((1.15-ratio)/0.30);
        return factor("price", weight, fraction, total, String.format("Asking is %.0f% of the comparable mean (%.0f).",ratio*100, median));
    }
    private Factor mileageFactor(ScoreInput input, double total)
    {
        double weight = weights.mileage();
        if (input.mileage() == null || input.modelYear() == null)
        {
            return factor("mileage", weight, 0.5, total, "Mileage or year unknown, neutral");
        }
        double expected = Math.max(1, input.currentYear() - input.modelYear()) * TYPICAL_MILES_PER_YEAR;
        double ratio = input.mileage()/expected;
        double fraction = clamp(1.6-ratio);
        return factor("mileage", weight, fraction, total, String.format("%d miles vs about %.0f expected for age (%.0f%)", input.mileage(), expected, ratio*100));
    }
    private Factor issuesFactor(ScoreInput input, double total)
    {
        double weight = weights.issues();
        double penalty = 0;
        int unresolved = 0;
        for(IssueInput issue : input.issues())
        {
            double severity = switch(issue.severity() == null ? "": issue.severity())
            {
                case "critical" -> 7;
                case "high" -> 4;
                case "medium" -> 2;
                case "low" -> 1;
                default -> 1;
            };
            double stateMultiplier = switch(issue.questionState())
            {
                case CONFIRMED_WITH_EVIDENCE -> 0.0;
                case NOT_DONE -> 1.0;
                default -> 0.7;
            };
            double window = 1.0;
            if(input.mileage() != null && issue.mileageMin() != null && input.mileage() < issue.mileageMin())
            {
                window = 0.3;
            }
            double issuePenalty = severity * stateMultiplier * window;
            penalty += issuePenalty;
            if(issue.questionState() != QuestionState.CONFIRMED_WITH_EVIDENCE)
            {
                unresolved++;
            }
        }
        double fraction = clamp(1 - penalty / 15.0);
        return factor("known_issues", weight, fraction, total, input.issues().size() + "applicable issue(s), " + unresolved + " not confirmed with evidence.");
    }
    private Factor recallsFactor(ScoreInput input, double total)
    {
        double fraction = clamp(1-0.25 * input.recallsToCheck());
        return factor("recalls", weights.recalls(), fraction, total, input.recallsToCheck() + "recall campaigns apply to this model/year" + "Check the vin on nhtsa.gov/recalls " + "to see if they were completed");
    }
    private Factor optionsFactor(ScoreInput input, double total)
    {
        double points = 0;
        for(OptionInput option : input.options())
        {
            points+= switch(option.desirability() == null ? "" : option.desirability())
            {
                case "high" -> 3;
                case "medium" -> 2;
                default -> 1;
            };
        }
        return factor("options", weights.options(), clamp(points/6.0), total, input.options().size() + " highlighted options(s)");
    }
    private Factor serviceFactor(ScoreInput input, double total)
    {
        if(input.serviceHistory() == null)
        {
            return factor("service_history", weights.service(), 0.5, total, "Service history not provided, neutral");
        }
        return factor("service_history", weights.service(), clamp(input.serviceHistory()), total, String.format("Service history completeness %.0f%,", clamp(input.serviceHistory())*100));
    }
    private Factor factor(String name, double weight, double fraction, double total, String message)
    {
        double points = weight / total * 100.0 * fraction;
        return new Factor(name, weight, round3(fraction), round1(points), message);
    }
    private static double median(List<Double> sorted)
    {
        int size = sorted.size();
        return size % 2 == 1 ? sorted.get(size /2) : (sorted.get(size / 2) + sorted.get(size / 2)) / 2.0;
    }
    private static double clamp(double value)
    {
        return Math.max(0, Math.min(1, value));
    }
    private static double round1(double value)
    {
        return Math.round(value * 10.0) / 10.0;
    }
    private static double round3(double value)
    {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
