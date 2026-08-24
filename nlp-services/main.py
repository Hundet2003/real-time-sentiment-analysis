from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List
import re

from bs4 import BeautifulSoup
from transformers import pipeline
from textblob import TextBlob
from rake_nltk import Rake
from nltk.corpus import stopwords
from nltk.tokenize import word_tokenize
import nltk


# Download required NLTK resources when the service starts.
nltk.download("punkt", quiet=True)
nltk.download("punkt_tab", quiet=True)
nltk.download("stopwords", quiet=True)


app = FastAPI(
    title="NLP Sentiment Service",
    version="1.1"
)


# -------------------------------
# Model loading
# -------------------------------

sentiment_pipeline = None

MODEL_NAME = "distilbert-base-uncased-finetuned-sst-2-english"

using_fallback = False


@app.on_event("startup")
def load_models():
    """
    Loads DistilBERT at startup.
    If it cannot load, TextBlob is used automatically.
    """
    global sentiment_pipeline, using_fallback

    try:
        print(f"Loading primary model: {MODEL_NAME}...")

        sentiment_pipeline = pipeline(
            "sentiment-analysis",
            model=MODEL_NAME
        )

        using_fallback = False

        print("DistilBERT loaded successfully.")

    except Exception as error:
        sentiment_pipeline = None
        using_fallback = True

        print(
            "Could not load DistilBERT. "
            f"Using TextBlob fallback. Error: {error}"
        )


# -------------------------------
# Request and response models
# -------------------------------

class ProcessRequest(BaseModel):
    feedback: List[str]


class FeedbackResult(BaseModel):
    original_text: str
    cleaned_text: str
    sentiment: str
    confidence_score: float
    keywords: List[str]


# -------------------------------
# Text preprocessing
# -------------------------------

def clean_text(text: str) -> str:
    """
    Cleans one feedback entry:
    - Removes HTML
    - Removes URLs
    - Removes special characters
    - Converts to lowercase
    - Tokenizes text
    - Removes common English stopwords
    - Keeps negation words because they affect sentiment
    """

    # Remove HTML safely.
    text = BeautifulSoup(text, "html.parser").get_text(" ")

    # Remove URLs.
    text = re.sub(r"http\S+|www\S+", " ", text)

    # Keep only English letters and spaces.
    text = re.sub(r"[^a-zA-Z\s]", " ", text)

    # Remove extra spaces and convert to lowercase.
    text = re.sub(r"\s+", " ", text).strip().lower()

    # Split sentence into individual words.
    tokens = word_tokenize(text)

    english_stopwords = set(stopwords.words("english"))

    # Do NOT remove these words.
    # They are important for sentiment:
    # "not good" must not become "good".
    important_sentiment_words = {
        "not",
        "no",
        "nor",
        "never",
        "none",
        "nothing",
        "neither"
    }

    filtered_tokens = [
        token
        for token in tokens
        if token not in english_stopwords
        or token in important_sentiment_words
    ]

    return " ".join(filtered_tokens)


# -------------------------------
# Keyword extraction
# -------------------------------

def extract_keywords(text: str) -> List[str]:
    """
    Uses RAKE to extract the top keyword phrases
    from one feedback item.
    """

    if not text.strip():
        return []

    rake = Rake()
    rake.extract_keywords_from_text(text)

    # Return up to 10 phrases.
    return rake.get_ranked_phrases()[:10]


# -------------------------------
# Sentiment classification
# -------------------------------

def analyze_sentiment(text: str):
    """
    Uses DistilBERT when available.
    Uses TextBlob if DistilBERT cannot load.
    """

    if not text.strip():
        return "Neutral", 0.0

    # TextBlob fallback
    if using_fallback or sentiment_pipeline is None:

        blob = TextBlob(text)
        polarity = blob.sentiment.polarity
        confidence = abs(polarity)

        if polarity > 0.1:
            return "Positive", confidence

        if polarity < -0.1:
            return "Negative", confidence

        return "Neutral", confidence

    # DistilBERT primary model
    result = sentiment_pipeline(
        text,
        truncation=True,
        max_length=512
    )[0]

    label = result["label"].capitalize()
    confidence = result["score"]

    # SRS rule: confidence below 0.65 becomes Neutral.
    if confidence < 0.65:
        return "Neutral", confidence

    return label, confidence


# -------------------------------
# API endpoints
# -------------------------------

@app.get("/health")
def health_check():
    return {
        "status": "up",
        "using_fallback": using_fallback
    }


@app.get("/model-info")
def model_info():
    if using_fallback:
        return {
            "model": "TextBlob",
            "status": "fallback"
        }

    return {
        "model": MODEL_NAME,
        "status": "active"
    }


@app.post("/process", response_model=List[FeedbackResult])
def process_feedback(request: ProcessRequest):
    """
    Receives a JSON array of feedback text and returns
    a sentiment result for every input item.
    """

    if not request.feedback:
        raise HTTPException(
            status_code=400,
            detail="Feedback list cannot be empty."
        )

    results = []

    for text in request.feedback:

        if text is None or len(text.strip()) < 3:
            raise HTTPException(
                status_code=422,
                detail="Each feedback entry must contain at least 3 characters."
            )

        cleaned_text = clean_text(text)

        # If text becomes empty after cleaning, keep the original lowercased form.
        if not cleaned_text:
            cleaned_text = text.lower().strip()

        sentiment, confidence = analyze_sentiment(cleaned_text)
        keywords = extract_keywords(cleaned_text)

        results.append(
            FeedbackResult(
                original_text=text,
                cleaned_text=cleaned_text,
                sentiment=sentiment,
                confidence_score=round(confidence, 4),
                keywords=keywords
            )
        )

    return results