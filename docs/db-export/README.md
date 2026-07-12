# Museum Room Database Export

Export source: current app database from the emulator package `com.school.museum`.

Export time: 2026-07-12.

## Files

- `museum_guide_export.db`: standalone SQLite database exported with WAL data applied.
- `museums.csv` / `museums.json`: 10 seeded museums.
- `artworks.csv` / `artworks.json`: 200 seeded artworks, joined with `museum_name` for easier testing.
- `knowledge_chunks.csv` / `knowledge_chunks.json`: 400 RAG chunks, joined with `museum_name` for easier testing.
- `recognition_history.csv` / `recognition_history.json`: current scan history from the emulator. This is runtime user data, not seed data.

## Table Counts

- `museums`: 10
- `artworks`: 200
- `knowledge_chunks`: 400
- `recognition_history`: 1 at export time

## Testing Notes

- Use `artworks.name` as the canonical artwork title for image-recognition testing.
- `artworks.tags` contains English retrieval terms plus Chinese aliases, so both English and Chinese recognition results can match the same canonical artwork.
- Each artwork has two RAG chunks in `knowledge_chunks`: `Catalogue Identity` and `Museum Guide`.
- The app uses fuzzy matching against the recognized artwork name, artist, tags, and summary, then retrieves chunks by the canonical artwork title.

## Quick SQLite Commands

```bash
sqlite3 docs/db-export/museum_guide_export.db
.tables
SELECT count(*) FROM artworks;
SELECT name, museum_id, tags FROM artworks WHERE name LIKE '%Mona%';
SELECT artwork_name, theme, content FROM knowledge_chunks WHERE artwork_name = 'Mona Lisa';
```
