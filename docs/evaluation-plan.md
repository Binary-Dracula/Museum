# Evaluation Plan for AI-Powered Museum Guide

This document defines a simple evaluation plan for the Android museum guide prototype. The goal is not to build a complex scientific experiment, but to collect enough evidence to explain whether the app works, whether the AI output is useful, and where the system still needs improvement.

## 1. Evaluation Goals

The evaluation focuses on six questions:

1. Can users complete the main app workflow without errors?
2. Can Qwen identify common museum artworks correctly?
3. Does Room-based RAG retrieve the correct local knowledge?
4. Is the generated guide accurate, readable, and aligned with the selected topic, style, and expert role?
5. Are TTS, Kling video generation, history, and recommendation features usable?
6. Is the waiting time acceptable for a research prototype?

## 2. Test Materials

Prepare 10 to 15 artwork images before testing.

Recommended test images:

- Mona Lisa
- Venus de Milo
- Winged Victory of Samothrace
- Rosetta Stone
- The Great Wave off Kanagawa
- Starry Night
- The Night Watch
- Las Meninas
- The Birth of Venus
- The Thinker

For each test image, record the expected artwork name and museum if known.

## 3. Functional Workflow Test

Run these steps for at least 5 images:

1. Open the app.
2. Log in or register.
3. Confirm that Home shows the selected museum.
4. Open Settings and choose:
   - Content Direction
   - Guide Style
   - Expert Role
   - Museum
5. Use Scan to take a photo or choose an image.
6. Wait for Qwen recognition, Room RAG retrieval, guide generation, and Kling video generation.
7. Check the result page:
   - User image is visible.
   - Artwork name is shown.
   - Personalized guide is shown.
   - Room sources are shown.
   - TTS can read the guide.
   - Video button appears when video generation succeeds.
   - Recommended artwork and artist are shown.
8. Open History and confirm the scan record is saved.

Pass condition: the full flow completes without crash, and the result page contains recognition, guide, source, history, and recommendation content.

## 4. AI Recognition Evaluation

For each test image, record whether Qwen identifies the official artwork name.

Scoring:

- 2 = Correct official name.
- 1 = Partially correct or close match.
- 0 = Incorrect or unknown.

Example:

| Image | Expected Name | Qwen Result | Score | Notes |
| --- | --- | --- | --- | --- |
| Mona Lisa | Mona Lisa | Mona Lisa | 2 | Correct |
| Venus de Milo | Venus de Milo | Greek statue | 1 | Not official title |

Simple metric:

```text
Recognition Accuracy = total score / (number of images * 2)
```

## 5. RAG Retrieval Evaluation

After recognition, check whether the app finds matching Room knowledge.

Scoring:

- 2 = Correct artwork knowledge is retrieved.
- 1 = Same museum or related topic, but not exact artwork.
- 0 = No useful match.

Record:

| Artwork | RAG Match | Score | Notes |
| --- | --- | --- | --- |
| Mona Lisa | Correct Mona Lisa chunks | 2 | Exact match |

Pass condition: most common artworks in the built-in database should score 2.

## 6. Guide Quality Evaluation

Read the generated guide and rate it from 1 to 5:

| Criterion | Score 1 | Score 3 | Score 5 |
| --- | --- | --- | --- |
| Accuracy | Many wrong facts | Mostly correct | Correct and source-aligned |
| Completeness | Too short | Covers basic facts | Covers title, creator, era, style, meaning, and viewing suggestion |
| Readability | Hard to understand | Acceptable | Clear and natural |
| Personalization | Ignores settings | Some alignment | Clearly follows topic, style, and role |

For each test, write one short comment:

```text
The guide is accurate and readable, but the role difference is not obvious.
```

## 7. Role and Style Comparison

Use the same image, then change Settings and generate again.

Suggested comparison:

- Style A: Storytelling
- Style B: Academic
- Role A: Curator
- Role B: Art Historian

Check:

- Does the wording change?
- Does the explanation perspective change?
- Does the content still stay accurate?

Pass condition: different roles or styles should produce noticeably different explanations.

## 8. TTS, Video, History, and Recommendation Evaluation

Use a simple checklist:

| Feature | Pass / Fail | Notes |
| --- | --- | --- |
| TTS starts playing |  |  |
| TTS can stop |  |  |
| Kling video task starts |  |  |
| Video can be played |  |  |
| History record appears |  |  |
| History opens old result |  |  |
| Recommendation appears |  |  |
| Recommendation belongs to current museum |  |  |

## 9. Performance Evaluation

Record time manually with a phone timer or screen recording.

| Step | Time |
| --- | --- |
| Image compression |  |
| Qwen recognition |  |
| Room RAG retrieval |  |
| Qwen guide generation |  |
| Kling video generation |  |
| Total time |  |

Suggested pass condition for a prototype:

- Recognition and guide generation should finish within 1 minute.
- Video generation can take longer, but the app must show loading status clearly.
- The app should not allow repeated actions while AI processing is running.

## 10. Error Case Evaluation

Test at least these cases:

| Case | Expected Behavior |
| --- | --- |
| No network | App shows understandable error message |
| Image is not an artwork | App shows recognition or RAG failure message |
| RAG has no matching record | App explains that no verified local record was found |
| Kling request fails | App shows Kling error and allows retry |
| User leaves result page during loading | App prevents unsafe back navigation or keeps state stable |

## 11. Final Summary Template

Use this template after testing:

```text
We evaluated the system using ___ artwork images.
The main workflow succeeded in ___ / ___ tests.
Qwen recognition accuracy was ___.
Room RAG retrieval accuracy was ___.
The average guide quality score was ___ / 5.
The average total processing time before video was ___ seconds.
Kling video generation succeeded in ___ / ___ tests.

Overall, the prototype demonstrates that Qwen + Room RAG + role/style-based generation can support an AI museum guide workflow. The main limitations are ___.
```

