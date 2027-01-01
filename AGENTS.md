This is a Blood package (`package.blood` + `.blood` files), package and namespace `feed`.
Run `blood guide` for syntax/laws, `blood guide std` for typed stdlib signatures, and `blood guide list` for all topics.
Run `blood check` and `blood test` after edits (both auto-sync disk).

## Skills

Follow the `zen-of-projects` Skill (its "Blood Projects" section); this file records only project facts and exceptions. For the Blood language, follow the `blood` Skill; for design, domain modeling, effects and testing strategy, follow `zen-of-james`. They come from the `skills` and `blood-skill` MCP servers (in `.mcp.json` and `.kiro/settings/mcp.json`). Read the relevant ones before working.

## Layout

- `feed.blood`: `feed.parse`, `feed.Feed`, `feed.Item`, `feed.Error`, `feed.discover`.
- `dates.blood`: `feed.parse_date`, RFC 822 and RFC 3339.
- `fixtures/corpus`, `fixtures/expected.txt`: feeds, and what Rome 2.1.2 reads from them, written by `tools/rome-expected.sh` (Docker). `fixtures/local/` (gitignored) holds third-party feeds checked locally.
- `*_tests.blood`: unit tests; `rome_tests.blood` runs Rome in Docker and returns early without a daemon.

## Rules

- `feed.parse` reads what Rome reads on the corpus. A difference is a bug unless a format's own spec says otherwise: then document it in `corpus_tests.blood` and the README.
- Add a corpus feed for each bug found in a real feed, and rerun `tools/rome-expected.sh`.
- No DTD or external entity is ever loaded.
- Every README code example has a matching test in `readme_tests.blood`.
- Keep `blood lint` free of findings in this package.

## Maintenance routine

`.factory/MAINTENANCE.md`, run by a scheduled routine.

## Exceptions

Kept over Blood's own (checked against Blood 0.0.30's `std.sig` and `pkg.sig`):

- `feed.parse_date`: `std.time.parse_rfc3339` reads only strict RFC 3339 and `http.parse_date` only HTTP dates in GMT; feeds also write dates alone, no zone, a space for `T`, named zones (`EST`), numeric RFC 822 zones and two-digit years. Its fixed-width `feed.digits` stays because `std.text.parse_u64` accepts a leading `+`.
- `feed.drop_undeclared`: `xml.decode` keeps an undeclared entity (`&xxe;`) as text; Rome drops it.
- `feed.utf8_document`'s ISO-8859-1 branch: std has no Latin-1 decoder (`std.text.from_windows_1252` maps 0x80-0x9F to other characters).
- `feed.looks_html`: `std.mime.sniff_with(.., scriptable: true)` looks only at the first tag, so it calls a feed that starts with a comment (`<!-- gen --><rss>`) `text/html` and an XHTML page that starts with `<?xml` `text/xml`.
- `whatwg.parse`, `whatwg.tags`, `whatwg.text` and `whatwg.collapse` over `pkg/html`'s `html.parse`/`html.Tree`: `html.parse` fails past depth 128 (a deep page would lose its feed links), has no `innerText` (hidden content, line breaks), and its text isn't folded as `whatwg.collapse` folds U+00A0.

## Hostile input

`feed.parse` reads bytes an attacker may write; the caller bounds their size. Reviewed 2026-12 (adversarial review). What the next change must keep:

- No DTD or external entity is loaded (`pkg/xml`), and undeclared entities are dropped (`feed.drop_undeclared`).
- Work stays linear in the input: `feed.scan` pops its element stack (copying it on every end tag made 300000 nested elements take minutes; `hostile_tests.blood` guards it). Check any new per-token copy the same way.
- Still open: no cap on size or nesting here; a caller that fetches feeds limits the body.
