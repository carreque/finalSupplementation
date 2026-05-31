export interface FeedbackRequest {
  name: string;
  comment: string;
  review: number;
}

export interface FeedbackResponse {
  name: string;
  comment: string;
  review: number;
  createdAt: string;
}
