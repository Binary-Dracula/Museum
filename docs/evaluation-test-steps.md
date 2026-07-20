# Detailed Evaluation Test Steps

This document explains how to execute every test item in `evaluation-plan.md`. It is designed as a practical checklist for manual testing.

## 0. Before Testing

Prepare the environment:

1. Install the latest debug APK on an Android emulator or phone.
2. Make sure the device has internet access.
3. Prepare 10 to 15 artwork images in the device gallery.
4. Prepare a simple result sheet or notebook.
5. Start screen recording if you want to measure time more easily.
6. Open Android Studio Logcat if you want to capture API errors.

Recommended fields for every test case:

| Field | Value |
| --- | --- |
| Test ID |  |
| Artwork image |  |
| Expected artwork name |  |
| Selected museum |  |
| Content direction |  |
| Guide style |  |
| Expert role |  |
| Result | Pass / Fail |
| Notes |  |

## 1. Functional Workflow Test Steps

Goal: verify that the complete app workflow can run from login to AI result page.

Steps:

1. Launch the app.
2. If no account exists, open Register.
3. Fill in username, password, region, birthday, gender, and interests.
4. Submit registration.
5. Log in with the created account.
6. Confirm that Home opens successfully.
7. Confirm that Home shows the default museum information.
8. Tap Profile.
9. Tap Settings.
10. Select a museum.
11. Select a Content Direction, such as Historical Background.
12. Select a Guide Style, such as Storytelling.
13. Select an Expert Role, such as Curator.
14. Confirm Qwen and Kling default settings are present.
15. Save settings.
16. Return to Home.
17. Tap the Scan tab.
18. Choose Take Photo or Choose Photo.
19. Select one prepared artwork image.
20. Wait on the AI result page until loading finishes.
21. Check that the selected image is displayed.
22. Check that the artwork title is displayed.
23. Check that the guide text is displayed.
24. Check that Room source text is displayed.
25. Check that the TTS button is visible.
26. Check that the recommendation section is visible.
27. If video generation succeeds, tap Watch Kling Video.
28. Return to the result page.
29. Open Profile.
30. Open Scan History.
31. Confirm the new scan record appears.
32. Tap the history record.
33. Confirm the old result page opens.

Pass criteria:

- No crash occurs.
- The result page contains image, artwork title, guide, Room sources, and recommendation.
- History contains the scan record.

Record:

| Test ID | Image | Full workflow pass? | History saved? | Notes |
| --- | --- | --- | --- | --- |
| FW-01 |  |  |  |  |

## 2. Test Materials Preparation Steps

Goal: prepare stable image samples for recognition and RAG tests.

Steps:

1. Choose 10 to 15 artwork images.
2. Prefer well-known artworks already included in the Room database.
3. Save the images to the device gallery.
4. For each image, write down the expected official title.
5. If possible, write down the expected museum.
6. Avoid low-resolution, cropped, or blurry images for the first test round.
7. Keep 1 or 2 difficult images for error or edge-case testing.

Suggested image list:

| Test ID | Expected Artwork | Suggested Museum |
| --- | --- | --- |
| IMG-01 | Mona Lisa | Louvre Museum |
| IMG-02 | Venus de Milo | Louvre Museum |
| IMG-03 | Winged Victory of Samothrace | Louvre Museum |
| IMG-04 | Rosetta Stone | The British Museum |
| IMG-05 | The Great Wave off Kanagawa | The Metropolitan Museum of Art |
| IMG-06 | Starry Night | Museum of Modern Art |
| IMG-07 | The Night Watch | Rijksmuseum |
| IMG-08 | Las Meninas | Museo del Prado |
| IMG-09 | The Birth of Venus | Uffizi Gallery |
| IMG-10 | The Thinker | Musee d'Orsay |

## 3. AI Recognition Test Steps

Goal: check whether Qwen identifies the artwork official name correctly.

Steps:

1. Open Settings.
2. Select the museum that most likely contains the test artwork.
3. Save settings.
4. Go to Scan.
5. Choose the test image.
6. Wait until the AI result page shows the artwork title.
7. Compare the displayed title with the expected official title.
8. Assign a score:
   - 2 for correct official name.
   - 1 for close or partial result.
   - 0 for incorrect or unknown result.
9. Write down the Qwen result and score.
10. Repeat for all prepared images.

Record:

| Test ID | Expected Name | App Recognized Name | Score | Notes |
| --- | --- | --- | --- | --- |
| AR-01 |  |  |  |  |

Calculation:

```text
Recognition Accuracy = total score / (number of images * 2)
```

Pass criteria:

- Common and clear artwork images should usually score 2.
- If the title is generic, such as "portrait" or "statue", score 0 or 1 depending on usefulness.

## 4. Room RAG Retrieval Test Steps

Goal: check whether the local Room knowledge matches the recognized artwork.

Steps:

1. Complete an AI recognition test.
2. On the result page, find the Room source section.
3. Check whether the Room source mentions the same artwork title.
4. Check whether the source includes useful facts such as artist, era, style, background, or medium.
5. Assign a score:
   - 2 for correct artwork source.
   - 1 for related museum, artist, or topic but not exact artwork.
   - 0 for no useful source.
6. Record the exact source summary or a short description.
7. Repeat for each image.

Record:

| Test ID | Artwork | Room Source Match | Score | Notes |
| --- | --- | --- | --- | --- |
| RAG-01 |  |  |  |  |

Pass criteria:

- Built-in common artworks should retrieve exact Room records.
- If Qwen recognition is wrong, note that RAG may fail because the query name is wrong.

## 5. Guide Quality Test Steps

Goal: evaluate whether the generated guide is useful and reliable.

Steps:

1. Complete one scan and wait for the guide text.
2. Read the whole guide once.
3. Compare important facts with the Room source section.
4. Check whether the guide mentions:
   - Official title.
   - Creator or culture.
   - Date or era.
   - Style or medium.
   - Historical context.
   - Visual features.
   - Cultural meaning.
   - Viewing suggestion.
5. Check whether the guide follows the selected Content Direction.
6. Check whether the guide follows the selected Guide Style.
7. Check whether the guide reflects the selected Expert Role.
8. Score each criterion from 1 to 5:
   - Accuracy.
   - Completeness.
   - Readability.
   - Personalization.
9. Write one short comment about the guide.

Record:

| Test ID | Accuracy | Completeness | Readability | Personalization | Average | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| GQ-01 |  |  |  |  |  |  |

Pass criteria:

- Average score should be at least 3 for a prototype.
- Accuracy should not be below 3 for artworks with correct RAG matches.

## 6. Role and Style Comparison Test Steps

Goal: check whether different settings produce noticeably different guide text.

Steps:

1. Choose one clear artwork image, such as Mona Lisa.
2. Open Settings.
3. Select Content Direction: Historical Background.
4. Select Guide Style: Storytelling.
5. Select Expert Role: Curator.
6. Save settings.
7. Scan the image and copy or summarize the generated guide.
8. Open Settings again.
9. Keep the same Content Direction.
10. Change Guide Style to Academic.
11. Change Expert Role to Art Historian.
12. Save settings.
13. Scan the same image again.
14. Compare the two generated guides.
15. Check whether:
   - Vocabulary changes.
   - Explanation perspective changes.
   - Tone changes.
   - Main facts stay consistent.
16. Record the result.

Record:

| Test ID | Setting A | Setting B | Difference obvious? | Facts consistent? | Notes |
| --- | --- | --- | --- | --- | --- |
| RS-01 | Storytelling + Curator | Academic + Art Historian |  |  |  |

Pass criteria:

- The two guides should not be nearly identical.
- Role and style differences should be visible in tone or structure.
- Facts should remain consistent.

## 7. TTS Test Steps

Goal: verify that generated guide text can be played as speech.

Steps:

1. Complete one successful scan.
2. Wait until the guide text appears.
3. Tap Hear Story.
4. Confirm audio starts.
5. Wait for at least 5 seconds.
6. Tap Stop Reading.
7. Confirm audio stops.
8. Leave the page and return if needed.
9. Confirm the app does not crash.

Record:

| Test ID | TTS starts? | TTS stops? | Crash? | Notes |
| --- | --- | --- | --- | --- |
| TTS-01 |  |  |  |  |

Pass criteria:

- TTS starts and stops correctly.
- If device TTS is unavailable, app should show an understandable message.

## 8. Kling Video Test Steps

Goal: verify video generation and playback.

Steps:

1. Open Settings.
2. Confirm Kling model and video duration are set.
3. Scan a supported artwork image.
4. Wait for Qwen recognition and guide generation.
5. Continue waiting for Kling video generation.
6. Observe loading messages during video generation.
7. If video succeeds, confirm Watch Kling Video appears.
8. Tap Watch Kling Video.
9. Confirm the video player opens.
10. Confirm video is visible and not black screen.
11. Confirm the back button returns to the result page.
12. If video fails, record the error message shown on screen and Logcat if available.

Record:

| Test ID | Duration | Task success? | Video plays? | Error message | Notes |
| --- | --- | --- | --- | --- | --- |
| KV-01 |  |  |  |  |  |

Pass criteria:

- Video generation succeeds for at least some normal cases.
- Failed requests show useful errors and allow retry.
- Playback page shows video in portrait app flow with a return button.

## 9. History Test Steps

Goal: verify that scan records are saved and reusable.

Steps:

1. Complete a successful scan.
2. Return to Home or Profile.
3. Open Scan History.
4. Confirm the latest record appears near the top.
5. Check that the record title matches the recognized artwork.
6. Tap the record.
7. Confirm the AI result page opens.
8. Confirm old guide text is loaded.
9. Confirm old image is loaded.
10. If a video was generated, confirm Watch Kling Video is available.

Record:

| Test ID | Record appears? | Opens result? | Guide restored? | Video restored? | Notes |
| --- | --- | --- | --- | --- | --- |
| HIS-01 |  |  |  |  |  |

Pass criteria:

- History should persist after leaving the result page.
- Opening history should not trigger unnecessary repeated recognition.

## 10. Recommendation Test Steps

Goal: verify that result-page recommendations appear after scanning.

Steps:

1. Open Settings.
2. Select a museum with multiple artworks in the Room database.
3. Save settings.
4. Scan an artwork from that museum.
5. Wait until the result page is shown.
6. Scroll to the bottom of the result page.
7. Find Recommended Next.
8. Confirm it shows:
   - One recommended artwork.
   - One recommended artist.
9. Check whether the recommended content belongs to the current museum.
10. Repeat the scan or open another history item to see whether recommendation changes.

Record:

| Test ID | Current Museum | Scanned Artwork | Recommended Artwork | Recommended Artist | Belongs to museum? | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| REC-01 |  |  |  |  |  |  |

Pass criteria:

- Recommendation section appears on the AI result page.
- Recommended artwork and artist come from Room records for the current museum.

## 11. Performance Test Steps

Goal: record whether waiting time is acceptable.

Steps:

1. Prepare a timer.
2. Start timing when you confirm the image selection.
3. Record the time when the app starts AI processing.
4. Record the time when artwork recognition appears.
5. Record the time when the guide text appears.
6. Record the time when Kling video generation starts.
7. Record the time when Watch Kling Video appears or video fails.
8. Calculate total time before video and total time including video.
9. Repeat for at least 3 images.

Record:

| Test ID | Recognition time | Guide time | Video time | Total time | Notes |
| --- | --- | --- | --- | --- | --- |
| PERF-01 |  |  |  |  |  |

Pass criteria:

- Recognition plus guide should usually finish within 1 minute.
- Video can take longer, but loading status must remain visible.
- App should prevent unsafe repeated actions during processing.

## 12. Error Case Test Steps

Goal: verify that failure cases are understandable and do not crash the app.

### 12.1 No Network

Steps:

1. Turn off Wi-Fi and mobile network on the emulator or phone.
2. Open the app.
3. Try scanning an image.
4. Wait for the error message.
5. Record the displayed message.
6. Turn network back on.

Pass criteria:

- App does not crash.
- Error message tells the user that processing failed.

### 12.2 Non-Artwork Image

Steps:

1. Prepare a non-artwork image, such as a desk, wall, or random object.
2. Scan the image.
3. Wait for recognition and RAG result.
4. Record whether the app says no verified Room record was found.

Pass criteria:

- App does not invent a confident museum artwork if no match exists.
- App shows a clear failure or no-match message.

### 12.3 RAG No Match

Steps:

1. Select a museum in Settings.
2. Scan an artwork that is not in that museum's Room records.
3. Wait for the result.
4. Record the RAG failure message.

Pass criteria:

- App explains that no verified local record was found.
- App does not generate an unsupported guide as if it had verified data.

### 12.4 Kling Failure

Steps:

1. Temporarily use a network condition or setting likely to fail Kling generation.
2. Complete recognition and guide generation.
3. Wait for video generation.
4. Record the Kling error shown on the result page.
5. Check whether Retry Video Generation is available.

Pass criteria:

- App keeps the guide result.
- App shows video failure separately.
- Retry option is available.

### 12.5 Back Navigation During Loading

Steps:

1. Start a scan.
2. While loading overlay is visible, press Android Back.
3. Check whether app prevents unsafe navigation or shows a wait message.
4. Continue waiting until processing finishes.

Pass criteria:

- App should not crash.
- App should not leave a broken partially generated state.

## 13. Final Report Steps

After finishing the tests:

1. Count total test images.
2. Count successful full workflow runs.
3. Calculate recognition accuracy.
4. Calculate RAG retrieval accuracy.
5. Calculate average guide quality score.
6. Count successful Kling video generations.
7. Write down the most common failure reasons.
8. Write a short conclusion using this format:

```text
I tested the prototype using ___ artwork images.
The main workflow completed successfully in ___ / ___ tests.
The Qwen recognition score was ___.
The Room RAG retrieval score was ___.
The average guide quality score was ___ / 5.
Kling video generation succeeded in ___ / ___ tests.

The system works well for ___.
The main limitations are ___.
Future improvements should focus on ___.
```

