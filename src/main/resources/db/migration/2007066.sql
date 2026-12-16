# 2.7.66

UPDATE LiteracyAssessmentEvent SET packageVersion = versionCode WHERE packageVersion IS NULL;
ALTER TABLE LiteracyAssessmentEvent DROP COLUMN versionCode;
UPDATE LiteracyLearningEvent SET packageVersion = versionCode WHERE packageVersion IS NULL;
ALTER TABLE LiteracyLearningEvent DROP COLUMN versionCode;
UPDATE NumeracyAssessmentEvent SET packageVersion = versionCode WHERE packageVersion IS NULL;
ALTER TABLE NumeracyAssessmentEvent DROP COLUMN versionCode;
UPDATE NumeracyLearningEvent SET packageVersion = versionCode WHERE packageVersion IS NULL;
ALTER TABLE NumeracyLearningEvent DROP COLUMN versionCode;
