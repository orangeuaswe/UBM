package com.UBM.BMW.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import com.UBM.BMW.domain.KnownIssue;
import com.UBM.BMW.domain.SellerQuestion;
import com.UBM.BMW.domain.QuestionState;
public final class SellerQuestionPlanner
{
    private  SellerQuestionPlanner()
    {

    }
    public enum Relevance
    {
        OVERDUE(3),
        IN_WINDOW(2),
        UNKNOWN(1),
        UPCOMING(0);
        private final int rank;
        Relevance(int rank)
        {
            this.rank = rank;
        }
        int rank()
        {
            return rank;
        }
    }
    public record Candidate(KnownIssue issue, SellerQuestion question, QuestionState state, String evidence)
    {
    }
    public record Planned(Candidate candidate, Relevance relevance)
    {
    }
    public static List<Planned> planned(List<Candidate> candidates, Integer mileage, boolean includeResolved)
    {
        List<Planned> plannedQuestions = new ArrayList<>();
        for(Candidate candidate : candidates)
        {
            if(!includeResolved && candidate.state() == QuestionState.CONFIRMED_WITH_EVIDENCE)
            {
                continue;
            }
            KnownIssue issue = candidate.issue();
            Relevance relevance = relevance(issue, mileage);
            boolean mustKeep = issue.totalLossRisk() || issue.inspectionRequired() || issue.severityRisk() >= 3;
            if(relevance == Relevance.UPCOMING && !mustKeep)
            {
                continue;
            }
            plannedQuestions.add(new Planned(candidate, relevance));
        }
        plannedQuestions.sort(Comparator.comparing((Planned p) -> p.candidate().issue().totalLossRisk()).reversed() //total loss
        .thenComparing(p-> p.candidate().issue().severityRisk(), Comparator.reverseOrder()) //highest severity
                .thenComparing(p -> p.relevance().rank(), Comparator.reverseOrder())  //mileage relevance
                .thenComparing(p -> p.candidate().issue().costMaxUSD() == null ? 0 : p.candidate.issue().costMaxUSD(), Comparator.reverseOrder()) //max repair cost first
                .thenComparing(p->p.candidate().issue().slug())
                .thenComparing(p-> p.candidate().question().slug() == null ? "" : p.candidate().question().slug()));
        return plannedQuestions;
    }
    public static Relevance relevance(KnownIssue issue, Integer mileage)
    {
        if(mileage == null)
        {
            return Relevance.UNKNOWN;
        }
        if(issue.mileageMax() != null && mileage > issue.mileageMax())
        {
            return Relevance.OVERDUE;
        }
        if(issue.mileageMin() != null && mileage < issue.mileageMin())
        {
            return Relevance.UPCOMING;
        }
        return Relevance.IN_WINDOW;
    }
    public static QuestionState aggregate(List<QuestionState> states)
    {
        if(states.isEmpty())
        {
            return QuestionState.NOT_ASKED;
        }
        if(states.stream().allMatch(state -> state == QuestionState.CONFIRMED_WITH_EVIDENCE))
        {
            return QuestionState.CONFIRMED_WITH_EVIDENCE;
        }
        if(states.contains(QuestionState.UNKNOWN))
        {
            return QuestionState.UNKNOWN;
        }
        if(states.contains(QuestionState.ASKED))
        {
            return QuestionState.ASKED;
        }
        return QuestionState.NOT_ASKED;
    }

}
