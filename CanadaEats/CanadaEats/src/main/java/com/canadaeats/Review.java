package com.canadaeats;

public class Review {
	    private String reviewId;
	    private String userId;
	    private String businessId;
	    private String reviewText;

	    public Review(String reviewId, String userId,
	                  String businessId, String reviewText) {
	        this.reviewId = reviewId;
	        this.userId = userId;
	        this.businessId = businessId;
	        this.reviewText = reviewText;
	    }

	    public String getReviewId() {
	        return reviewId;
	    }

	    public String getUserId() {
	        return userId;
	    }

	    public String getBusinessId() {
	        return businessId;
	    }

	    public String getReviewText() {
	        return reviewText;
	    }
	}
	
