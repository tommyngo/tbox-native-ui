# Performance

Current design uses native launcher callbacks, a bounded 24-entry bitmap cache for fallback icons, and media-session events rather than polling. No additional UI helper app is required. Existing 0.5× animation scales were retained.

No quantitative speed, battery or memory improvement is claimed. Before publishing performance results, compare the same firmware, resolution, temperature and app state. Measure cold/warm launch latency, frame timing and memory across Dashboard, Grid, Maps and AutoKit transitions. Record regressions and avoid thermal or scheduler changes without repeatable evidence and rollback.
