package com.fintrack.dto.response;

import java.util.List;

public class FinancialHealthScoreResponse {

    private int overallScore;
    private String rating;
    private int savingsRateScore;
    private int budgetAdherenceScore;
    private int debtToAssetScore;
    private int emergencyFundScore;
    private List<String> recommendations;

    public FinancialHealthScoreResponse() {
    }

    public FinancialHealthScoreResponse(int overallScore, String rating, int savingsRateScore,
                                        int budgetAdherenceScore, int debtToAssetScore,
                                        int emergencyFundScore, List<String> recommendations) {
        this.overallScore = overallScore;
        this.rating = rating;
        this.savingsRateScore = savingsRateScore;
        this.budgetAdherenceScore = budgetAdherenceScore;
        this.debtToAssetScore = debtToAssetScore;
        this.emergencyFundScore = emergencyFundScore;
        this.recommendations = recommendations;
    }

    public int getOverallScore() { return overallScore; }
    public void setOverallScore(int overallScore) { this.overallScore = overallScore; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public int getSavingsRateScore() { return savingsRateScore; }
    public void setSavingsRateScore(int savingsRateScore) { this.savingsRateScore = savingsRateScore; }

    public int getBudgetAdherenceScore() { return budgetAdherenceScore; }
    public void setBudgetAdherenceScore(int budgetAdherenceScore) { this.budgetAdherenceScore = budgetAdherenceScore; }

    public int getDebtToAssetScore() { return debtToAssetScore; }
    public void setDebtToAssetScore(int debtToAssetScore) { this.debtToAssetScore = debtToAssetScore; }

    public int getEmergencyFundScore() { return emergencyFundScore; }
    public void setEmergencyFundScore(int emergencyFundScore) { this.emergencyFundScore = emergencyFundScore; }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int overallScore;
        private String rating;
        private int savingsRateScore;
        private int budgetAdherenceScore;
        private int debtToAssetScore;
        private int emergencyFundScore;
        private List<String> recommendations;

        public Builder overallScore(int overallScore) { this.overallScore = overallScore; return this; }
        public Builder rating(String rating) { this.rating = rating; return this; }
        public Builder savingsRateScore(int savingsRateScore) { this.savingsRateScore = savingsRateScore; return this; }
        public Builder budgetAdherenceScore(int budgetAdherenceScore) { this.budgetAdherenceScore = budgetAdherenceScore; return this; }
        public Builder debtToAssetScore(int debtToAssetScore) { this.debtToAssetScore = debtToAssetScore; return this; }
        public Builder emergencyFundScore(int emergencyFundScore) { this.emergencyFundScore = emergencyFundScore; return this; }
        public Builder recommendations(List<String> recommendations) { this.recommendations = recommendations; return this; }

        public FinancialHealthScoreResponse build() {
            return new FinancialHealthScoreResponse(overallScore, rating, savingsRateScore, budgetAdherenceScore,
                    debtToAssetScore, emergencyFundScore, recommendations);
        }
    }
}
