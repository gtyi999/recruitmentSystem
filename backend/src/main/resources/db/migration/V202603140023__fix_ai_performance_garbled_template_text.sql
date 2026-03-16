-- Fix garbled Chinese text shown in AI performance template list.
-- This migration is idempotent for known bad data patterns.

UPDATE ai_performance_template
SET
    template_name = CONVERT(0xe7a094e58f91e7bba9e69588e6a8a1e69dbf USING utf8mb4),
    description = CONVERT(0xe98082e794a8e4ba8ee7a094e58f91e5b297e4bd8de5ada3e5baa6e7bba9e69588e8af84e4bcb0efbc8ce8a784e58899e8af84e58886202b204149e680bbe7bb93202b20e4babae5b7a5e5a48de6a0b8 USING utf8mb4),
    updated_at = NOW()
WHERE deleted = 0
  AND (
      id = 22001
      OR template_name LIKE '鐮斿彂%'
      OR template_name LIKE '%妯℃澘%'
      OR description LIKE '閫傜敤浜%'
  );
