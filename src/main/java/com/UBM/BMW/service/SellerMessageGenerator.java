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
            if(modelYear !=-1)
            {
                description.append(modelYear).append(' ');
            }
            description.append(model == null || model.isBlank() ? "BMW" : "BMW" + model);
            return description.toString();
        }
        public record Message(String subject, String body)
        {
        }
        public static Message generate(Context context, List<SellerQuestionPlanner.Planned> plannedQuestions)
        {
            String car = context.carDescription();
            StringBuilder body = new StringBuilder();
            body.append("Hi,\n\n");
            body.append("I'm interested in your ").append(car);
            if(context.mileage() != null)
            {
                body.append(" (").append(String.format(Locale.US, "%,d", context.mileage())).append("miles)");
            }
            body.append(". Before going further I have a few questions about its history. ").append("Where you can, please send the invoice or shop record rather than just a yes or no.\n\n");
            int questionNo = 1;
            boolean needSpecialistPPI = false;
            for(SellerQuestionPlanner.Planned p : plannedQuestions)
            {
                SellerQuestion question = p.candidate().question();
                body.append(questionNo++).append(". ").append(question.question().trim()).append("\n");
                if(!question.evidenceRequired().isEmpty())
                {
                    body.append("   Please include: ").append(String.join(" ,", question.evidenceRequired())).append("\n");
                }
                if(!question.photoRequest().isEmpty())
                {
                    body.append("   Photos please: ").append(String.join(" ,", question.photoRequest())).append("\n");
                }
                needSpecialistPPI = needSpecialistPPI || question.recommendSpecialistPPI();
                body.append("\n");
            }
            if(plannedQuestions.isEmpty())
            {
                body.append("Do you have service records, and are there any known problems or open recalls?\n\n");
            }
            body.append("I'd also like to have an independent shop inspect the car before purchase").append(needSpecialistPPI ? ", including the items above that need specialist inspection" : "").append(". Please let me know if that works for you.\n\n");
            if(context.vin() != null)
            {
                body.append("VIN: ").append(context.vin()).append("\n");
            }
            if(context.listingUrl() != null)
            {
                body.append("Listing: ").append(context.listingUrl()).append("\n");
            }
            body.append("\nThanks,\n");
            return new Message("Questions about your car "+car, body.toString());
        }

    }
}
