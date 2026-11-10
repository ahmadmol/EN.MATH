# Exercise import

All 42 PDF pages were extracted for inspection and all JSON records were read, including prompts, choices, answers, grading modes, explanations, hints and provenance. The complete import contains 192 unique IDs / 32 lessons / 10 units, 32 records of each interaction type and the level sequence 1,1,2,2,3,3 per lesson.

Thirty-two explicit mapping records bind draft IDs to existing source IDs and unit/book boundaries. Four editorial title aliases were documented and checked. Existing source/progress IDs remain unchanged. Six questions match the already integrated Nature pilot verbatim; they use that existing activity entry. The newly integrated count is 186, not 192 additional questions.

The imported Debug asset preserves every source question field. Runtime loading requires a debuggable application and a Debug-only asset; Release has no bank file. Changing a publication Boolean cannot enable a missing Release asset. Scientific, edition and rights approval remain independent prerequisites, with zero new approvals recorded.

Choice/Boolean and bounded finite numeric rules are deterministic. Reduced-fraction prompts require reduced form. Algebraic free text, proofs, error correction, fill steps and worked reasoning without validated structured rules are saved for teacher judgment. They do not receive fabricated correct marks. Worked problems have three persisted fields; paragraphs survive edits/restart. Retry/hint history, stale-response checks and duplicate submit protection are retained. A QA result separates checked answers, first-try unhinted answers and teacher-pending answers.

QA sessions grant no Gems or streak. Their difficulty order is a preview sequence; a validated adaptive curriculum or spaced-repetition scheduler is not claimed. QUESTION_REVIEW_LEDGER.csv lists all records and review needs. G9-H-U04-L01-Q04 has a coefficient/pi wording ambiguity; G9-A-U06-L04-Q06 needs a consistent quartile convention. Neither was silently edited or approved.
