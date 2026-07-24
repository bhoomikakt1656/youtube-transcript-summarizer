# YouTube Transcript & Summarizer

A small Spring Boot web app. Paste a YouTube link, choose **Transcript** or
**Summarize**, and get the result rendered on the page.

## How it works

- **Transcript**: `TranscriptService` downloads the public YouTube watch page,
  pulls out the `captionTracks` data YouTube embeds for its own player, picks
  an English track (falling back to whatever's available), and parses the
  timed caption XML into `(time, text)` segments. No YouTube API key needed —
  but it only works for videos that actually have captions (manual or
  auto-generated), and it depends on YouTube's public page structure, which
  can change over time.
- **Summarize**: takes the transcript text and sends it to OpenAI's Chat
  Completions API (`gpt-4o-mini` by default) with a prompt asking for an
  overview, key bullet points, and a conclusion.

## Requirements

- Java 17+
- Maven 3.9+
- An OpenAI API key (only needed for the Summarize option)

## Setup

1. Unzip the project and `cd` into it.
2. Set your OpenAI key as an environment variable (never commit it to
   `application.properties`):

   ```bash
   export OPENAI_API_KEY=sk-...your-key...
   ```

3. Run it:

   ```bash
   mvn spring-boot:run
   ```

4. Open **http://localhost:8080**.

## Configuration

All in `src/main/resources/application.properties`:

| Property | Default | Notes |
|---|---|---|
| `openai.api.key` | reads `OPENAI_API_KEY` env var | required for Summarize |
| `openai.model` | `gpt-4o-mini` | swap for `gpt-4o`, etc. |
| `summarizer.max-transcript-chars` | `15000` | truncates very long transcripts to control cost/tokens |
| `server.port` | `8080` | |

## Project layout

```
src/main/java/com/example/youtubesummarizer/
├── YoutubeSummarizerApplication.java   # entry point
├── controller/WebController.java       # "/" form page, "/process" POST handler
├── service/TranscriptService.java      # video id -> caption tracks -> parsed transcript
├── service/SummarizationService.java   # transcript -> OpenAI summary
├── service/TranscriptUnavailableException.java
└── dto/TranscriptSegment.java, TranscriptResult.java

src/main/resources/
├── templates/index.html   # URL + action form
├── templates/result.html  # transcript / summary / error display
└── static/css/style.css
```

## Known limitations / things to harden before production

- **No caching**: every request re-fetches and re-parses the YouTube page.
  For repeated requests on the same video, consider caching transcripts
  (e.g. Caffeine or Redis) keyed by video id.
- **YouTube page structure can change.** If `TranscriptService` starts
  throwing "captions not available" for videos that clearly have captions,
  YouTube likely changed their embedded JSON structure — the
  `extractCaptionTracksJson` method is the place to fix it.
- **No rate limiting** on your OpenAI calls — add some if this goes public,
  or you'll get an unpleasant bill from a few enthusiastic users.
- **Long videos**: transcripts are truncated at `summarizer.max-transcript-chars`
  before summarizing. For very long videos, consider chunking the transcript
  and doing a map-reduce style summary (summarize chunks, then summarize the
  summaries) instead of truncating.
- This uses YouTube's public, unauthenticated caption endpoint the same way
  a browser does — it isn't YouTube's official Data API. That's fine for
  personal projects, but for a commercial product you'd want to review
  YouTube's Terms of Service and consider using the official YouTube Data
  API (which requires a quota-limited API key and has a different flow for
  fetching captions).
