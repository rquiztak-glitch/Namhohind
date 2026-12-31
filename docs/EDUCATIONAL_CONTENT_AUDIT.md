# Educational Content Audit — Baseline

**Audit date:** 31 December 2026  
**Scope:** Repository data structure and consistency checks for `state-gk.js` and `current-affairs-2022.js`.  
**Important:** This is a structural baseline, not a complete factual or source-by-source verification of every answer.

## Executive summary

- The state-wise bank contains **28 state entries and 2,779 question/answer rows**.
- All 2,779 state rows passed the basic structural check: each row is a two-item array with non-empty question and answer strings.
- No exact duplicate question strings were detected within an individual state's list.
- **Chhattisgarh has 30 rows**, while the other state lists have 100–117. This is a content-coverage gap to review, not proof that every state must have exactly the same number.
- Four Andhra Pradesh question prompts did not contain both Latin and Devanagari characters in the same prompt. This is a review flag, not necessarily a translation error.
- The 2022 current-affairs archive contains February and March sections with 20 MCQs each. Both sections are explicitly marked `draft_pending_review`.
- Both current-affairs sections passed basic schema checks: four options, valid zero-based correct-option index, non-empty answer and explanation, and no duplicate question numbers within the month.

## Findings and recommended actions

### 1. State-wise GK coverage

| State | Rows |
| --- | ---: |
| Andhra Pradesh | 117 |
| Arunachal Pradesh | 100 |
| Assam | 100 |
| Bihar | 100 |
| Chhattisgarh | 30 |
| Goa | 100 |
| Gujarat | 104 |
| Haryana | 104 |
| Himachal Pradesh | 104 |
| Jharkhand | 104 |
| Karnataka | 104 |
| Kerala | 104 |
| Madhya Pradesh | 104 |
| Maharashtra | 104 |
| Manipur | 100 |
| Meghalaya | 100 |
| Mizoram | 100 |
| Nagaland | 100 |
| Odisha | 100 |
| Punjab | 100 |
| Rajasthan | 100 |
| Sikkim | 100 |
| Tamil Nadu | 100 |
| Telangana | 100 |
| Tripura | 100 |
| Uttar Pradesh | 100 |
| Uttarakhand | 100 |
| West Bengal | 100 |

**Priority:** Review Chhattisgarh's smaller bank and decide whether to expand it with sourced, non-duplicate questions. Do not pad the bank with unverified questions merely to match a target count.

### 2. Bilingual consistency

A simple script-level check found four Andhra Pradesh prompts without both Latin and Devanagari characters. Every other state has at least 100 prompts containing both scripts. This check does not establish translation quality; it only identifies prompts for manual review.

**Priority:** Review the four flagged Andhra Pradesh prompts and check that question and answer language coverage is clear and consistent.

### 3. Current-affairs archive

| Month | Questions | Status |
| --- | ---: | --- |
| February 2022 | 20 | `draft_pending_review` |
| March 2022 | 20 | `draft_pending_review` |

**Priority:** Keep these sections labelled as drafts until each answer is checked against reliable sources and the archive's publication status is intentionally updated. Because these are 2022 items, present them as historical current-affairs practice, not current news.

### 4. Factual verification still required

The structural checks do **not** prove that facts, dates, office-holder names, awards, schemes, translations, or answer keys are correct. Before publishing a factual correction or changing an answer:

1. Find an official or primary source where possible.
2. Record the source URL and the date checked.
3. Check that the Hindi and English meaning match.
4. Have ambiguous or disputed claims reviewed rather than guessing.

## Suggested audit order

1. Review the 30 Chhattisgarh rows and identify missing syllabus areas.
2. Review the four flagged Andhra Pradesh prompts for bilingual completeness.
3. Source-check the 40 February/March 2022 current-affairs MCQs and confirm they are intentionally presented as historical archive content.
4. Add repeatable automated checks for empty fields, duplicate prompts, invalid MCQ answer indexes, and missing bilingual text where bilingual content is required.
5. Conduct factual review state by state, recording evidence rather than silently changing answers.

## What this audit did not do

- It did not rewrite, delete, or add any educational questions.
- It did not certify the factual accuracy of all 2,779 state questions or 40 current-affairs MCQs.
- It did not infer real learner usage or engagement from repository content.
- It did not change website or Android application behaviour.

This baseline is intended to make the next content-review steps measurable and safe.
