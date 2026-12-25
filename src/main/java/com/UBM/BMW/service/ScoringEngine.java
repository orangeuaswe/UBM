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
    public record ScoreInput(BigDecimal askingPrice, Integer mileage, Integer modelYear, int currentYear, List<BigDecimal> comparablePrices, List<IssueInput> issues, int recallsToCheck, List<OptionInput> options, double serviceHistory)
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
            if(issue.totalLossRisk() && issue.state() != QuestionState.CONFIRMED_WITH_EVIDENCE)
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
        double ratio = input.askingPrice().doubleValue()/median;

    }
}
