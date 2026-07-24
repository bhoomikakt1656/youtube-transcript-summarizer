import sys
import json

# Force UTF-8 output on Windows
sys.stdout.reconfigure(encoding="utf-8")
sys.stderr.reconfigure(encoding="utf-8")

from youtube_transcript_api import YouTubeTranscriptApi

video_id = sys.argv[1]

try:
    api = YouTubeTranscriptApi()

    # Get all available transcripts
    transcript_list = api.list(video_id)

    transcript = None

    # Try these languages in order
    languages = ["en", "hi", "kn", "ja", "ta", "te"]

    for lang in languages:
        try:
            transcript = transcript_list.find_transcript([lang])
            break
        except Exception:
            pass

    # If none found, use the first available transcript
    if transcript is None:
        transcript = next(iter(transcript_list))

    data = transcript.fetch()

    result = []

    for item in data:
        result.append({
            "text": item.text,
            "start": item.start,
            "duration": item.duration
        })

    print(json.dumps(result, ensure_ascii=False))

except Exception as e:
    print(json.dumps({
        "error": str(e)
    }, ensure_ascii=False))